package cn.caijiajia.feecalculator.service.v3.methord;

import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-07 10:05
 */
@Service
@Deprecated
public interface EarlySettleTrialService {

    void earlySettleTrial(boolean isBill, Date repayDate, OrderBo orderBo);


    default int getEarlySettleStageNo(OrderBo orderBo, Date repayDate) {
        Date repayDay = new DateTime(repayDate).withTimeAtStartOfDay().toDate();

        List<StagePlanBo> stagePlanBoList = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> !stagePlanBo.getRepaymentDate().before(repayDay))
                .sorted(Comparator.comparing(StagePlanBo::getStageNo))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(stagePlanBoList)) {
            //最后一期还款日之后还款
            return orderBo.getTotalStage() + 1;
        }

        return stagePlanBoList.get(0).getStageNo();
    }


    default int getUseDay(OrderBo orderBo, Date repayDate, int earlySettleStage) {
        if (earlySettleStage == 1) {
            //按订单起息日计算
            int usedDays = DateUtil.getDaysBetween(orderBo.getFirstInterestDate(), repayDate) + 1;
            AmountItemChangeBo configsBo = orderBo.getRepayTrialOrderConfigs().getAmountItemChangeBo();
            if (configsBo != null) {
                int freeDays = configsBo.getVal();
                List<ComponentsEnum> componentsEnums = configsBo.getComponentsEnumList();
                if (CollectionUtils.isNotEmpty(componentsEnums)){
                    return usedDays > freeDays ? usedDays - freeDays : 0;
                }
            }
            return usedDays;
        } else {
            //按上一分期还款日计算
            StagePlanBo beforePlan = orderBo.getOriginalStagePlanList()
                    .stream()
                    .filter(stagePlanBo -> stagePlanBo.getStageNo() == earlySettleStage - 1)
                    .collect(Collectors.toList())
                    .get(0);
            return DateUtil.getDaysBetween(beforePlan.getRepaymentDate(), repayDate);
        }
    }

    /**
     * 资金成本按日计息
     */
    default int getFeeByCapitalIrr(OrderBo orderBo, int usedDays, int totalPrincipal) {
        int feeByDay = FunctionTools.calcFeeByDay(totalPrincipal, orderBo.getRepayTrialOrderConfigs().getCapitalIrr(), usedDays);

        BankEarlySettleInfo bankEarlySettleInfo = orderBo.getRepayTrialOrderConfigs().getBankEarlySettleInfo();

        if (bankEarlySettleInfo != null && ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankEarlySettle(), false)) {
            //资方收取的利息
            feeByDay = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.FEE), 0);

            if (feeByDay < 0) {
                //监控告警日志
                LogMonitorUtils.logMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BANK_TRIAL_AMOUNT_ERROR);
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "资方试算利息为负");
            }
        }
        return feeByDay;
    }

    /**
     * 分配息费至利息和保费,分期总金额会变动
     *
     * @param earlySettleFee       提前结清手续费
     * @param amount               息费（利息+保费）
     * @param repayStagePlanBoList 分期信息
     */
    default void distributeFee(int earlySettleFee, int amount, List<StagePlanBo> repayStagePlanBoList) {

        if (earlySettleFee > 0) {
            //提前结清手续费记在第一个待还分期上,已经在amount里包含了，就不需要再加leftAmout了
            StagePlanBo firstPlanBo = repayStagePlanBoList.get(0);
            AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(firstPlanBo.getAdjustAmountInfoBo().get(ComponentsEnum.EARLY_SETTLE_FEE)
                    , 0, -earlySettleFee, 0);
            firstPlanBo.getAdjustAmountInfoBo().put(ComponentsEnum.EARLY_SETTLE_FEE, amountInfoBo);
        }

        for (StagePlanBo planBo : repayStagePlanBoList) {
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = planBo.getAdjustAmountInfoBo();
            int leftFee = adjustAmountInfoBo.containsKey(ComponentsEnum.FEE) ?
                    ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0;
            int leftWarrantyFee = adjustAmountInfoBo.containsKey(ComponentsEnum.WARRANTY_FEE) ?
                    ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0;

            int fee = Math.min(leftFee, amount);
            amount -= fee;
            //调整的利息
            int adjustFee = leftFee - fee;
            if (adjustFee > 0) {
                AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(planBo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE)
                        , 0, adjustFee, 0);
                planBo.getAdjustAmountInfoBo().put(ComponentsEnum.FEE, amountInfoBo);
            }

            int warrantyFee = Math.min(leftWarrantyFee, amount);
            amount -= warrantyFee;
            int adjustWarrantyFee = leftWarrantyFee - warrantyFee;
            if (adjustWarrantyFee > 0) {
                AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(planBo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE)
                        , 0, adjustWarrantyFee, 0);
                planBo.getAdjustAmountInfoBo().put(ComponentsEnum.WARRANTY_FEE, amountInfoBo);
            }
        }
    }


    /**
     * 分配息费至利息和保费,对客不减免,利息分配的需要和传入的fee一样
     *
     * @param fee                  利息
     * @param repayStagePlanBoList
     */
    default void distributeFeeNotReduce(int fee, List<StagePlanBo> repayStagePlanBoList) {
        //需要分配的总利息
        int needDistributeFee = fee;

        for (StagePlanBo planBo : repayStagePlanBoList) {

            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = planBo.getAdjustAmountInfoBo();
            int originalLeftFee = adjustAmountInfoBo.containsKey(ComponentsEnum.FEE) ?
                    ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0;
            int originalLeftWarrantyFee = adjustAmountInfoBo.containsKey(ComponentsEnum.WARRANTY_FEE) ?
                    ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0;


            //本次调减的利息，需要调增相应的保费
            int adjustUpWarrantyFee = 0;

            if (needDistributeFee > 0) {
                int postLeftFee = Math.min(needDistributeFee, originalLeftFee + originalLeftWarrantyFee);
                needDistributeFee -= postLeftFee;

                //调整的利息
                int adjustDownFee = originalLeftFee - postLeftFee;

                if (adjustDownFee != 0) {
                    AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(adjustAmountInfoBo.get(ComponentsEnum.FEE)
                            , 0, adjustDownFee, 0);
                    planBo.getAdjustAmountInfoBo().put(ComponentsEnum.FEE, amountInfoBo);
                    adjustUpWarrantyFee = -adjustDownFee;
                }
            } else {
                //调整的利息
                AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(adjustAmountInfoBo.get(ComponentsEnum.FEE)
                        , 0, originalLeftFee, 0);
                planBo.getAdjustAmountInfoBo().put(ComponentsEnum.FEE, amountInfoBo);
                adjustUpWarrantyFee = -originalLeftFee;
            }

            //本次需要调整的保费，正数调减，负数调增
            if (adjustUpWarrantyFee != 0) {
                AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(planBo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE)
                        , 0, adjustUpWarrantyFee, 0);
                planBo.getAdjustAmountInfoBo().put(ComponentsEnum.WARRANTY_FEE, amountInfoBo);
            }

        }
    }

}
