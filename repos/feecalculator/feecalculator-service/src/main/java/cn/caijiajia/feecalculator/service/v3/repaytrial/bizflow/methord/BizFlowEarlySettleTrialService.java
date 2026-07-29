package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord;

import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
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
public interface BizFlowEarlySettleTrialService {

    void earlySettleTrial(boolean isBill, Date repayDate, OrderInfoBo orderBo);


    default int getEarlySettleStageNo(OrderInfoBo orderBo, Date repayDate) {
        Date repayDay = new DateTime(repayDate).withTimeAtStartOfDay().toDate();

        List<StagePlanInfoBo> stagePlanBoList = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> !stagePlanBo.getRepaymentDate().before(repayDay))
                .sorted(Comparator.comparing(StagePlanInfoBo::getStageNo))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(stagePlanBoList)) {
            //最后一期还款日之后还款
            return orderBo.getTotalStage() + 1;
        }

        return stagePlanBoList.get(0).getStageNo();
    }


    default int getUseDay(OrderInfoBo orderBo, Date repayDate, int earlySettleStage) {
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
            StagePlanInfoBo beforePlan = orderBo.getOriginalStagePlanList()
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
    default int getFeeByCapitalIrr(OrderInfoBo orderBo, int usedDays, int totalPrincipal) {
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

    default void distribute(List<StagePlanInfoBo> stagePlanInfoBoList, int fee, int warrantyFee, int earlySettleFee) {
        StagePlanInfoBo firstPlan = stagePlanInfoBoList.get(0);

        //调整第一期金额
        adjustPlan(fee, warrantyFee, earlySettleFee, firstPlan);

        for (int i = 1; i < stagePlanInfoBoList.size(); i ++) {
            adjustPlan(0, 0, 0, stagePlanInfoBoList.get(i));
        }

    }

     default void adjustPlan(int fee, int warrantyFee, int earlySettleFee, StagePlanInfoBo planInfoBo) {
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = planInfoBo.getAdjustAmountInfoBo();

        int reduceFee = adjustAmountInfoBo.get(ComponentsEnum.FEE).getPostLeftValue() - fee;
        int reduceWarrantyFee = adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue() - warrantyFee;
        int reduceEarlySettleFee = adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE).getPostLeftValue() - earlySettleFee;

        AdjustAmountInfoBo feeAmountInfoBo = OrderService.buildAdjustAmountInfo(adjustAmountInfoBo.get(ComponentsEnum.FEE)
                , 0, reduceFee, 0);
        adjustAmountInfoBo.put(ComponentsEnum.FEE, feeAmountInfoBo);

        AdjustAmountInfoBo warrantyFeeAmountInfoBo = OrderService.buildAdjustAmountInfo(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE)
                , 0, reduceWarrantyFee, 0);
        adjustAmountInfoBo.put(ComponentsEnum.WARRANTY_FEE, warrantyFeeAmountInfoBo);

        AdjustAmountInfoBo earlySettleAmountInfoBo = OrderService.buildAdjustAmountInfo(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE)
                , 0, reduceEarlySettleFee, 0);
        adjustAmountInfoBo.put(ComponentsEnum.EARLY_SETTLE_FEE, earlySettleAmountInfoBo);
    }



    /**
     * 分配息费至利息和保费,对客不减免,利息分配的需要和传入的fee一样
     *
     * @param fee                  利息
     * @param repayStagePlanBoList
     */
    default void distributeFeeNotReduce(int fee, List<StagePlanInfoBo> repayStagePlanBoList) {
        //需要分配的总利息
        int needDistributeFee = fee;

        for (StagePlanInfoBo planBo : repayStagePlanBoList) {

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
