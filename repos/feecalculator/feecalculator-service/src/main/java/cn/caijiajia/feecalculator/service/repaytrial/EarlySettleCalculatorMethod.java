package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.bo.RepayTrialPlanBo;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.joda.time.DateTime;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2019-12-04 11:57
 */
public interface EarlySettleCalculatorMethod {

     void earlySettleCalculator(RepayTrialOrder originalOrder, Date repayDate, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount, boolean isBill);


    /**
     * 计算占用天数
     * @return
     */
    default int getUsedDays(Date firstInterestDate, Date repayDate, List<OrdersInfo.PlanInfo> planInfoList,  int startStage) {

        if(startStage == 1){
            //按订单起息日计算
            return DateUtil.getDaysBetween(firstInterestDate, repayDate) + 1;
        }else {
            //按上一分期还款日计算
            Map<Integer, OrdersInfo.PlanInfo> originalStagePlanMap = planInfoList.stream()
                    .collect(Collectors.toMap(OrdersInfo.PlanInfo::getStageNo, planBo -> planBo, (key1, key2) -> key2));

            OrdersInfo.PlanInfo lastPlan = originalStagePlanMap.get(startStage - 1);

            return DateUtil.getDaysBetween(lastPlan.getRepaymentDate(), repayDate);
        }
    }

    /**
     * 获取提前结清开始的期数
     * 【若最后一期还款日之后还款，结清期数会返回 总期数+1】
     * 即若总期数12期，会返回提前结清当期为第13期
     *
     * @param planInfoList
     * @return
     */
    default int getEarlySettleStageNo(List<OrdersInfo.PlanInfo> planInfoList, Date repayDate){
        Date repayDay = new DateTime(repayDate).withTimeAtStartOfDay().toDate();
        List<OrdersInfo.PlanInfo> planInfos = planInfoList.stream()
                .filter(planInfo -> !planInfo.getRepaymentDate().before(repayDay))
                .sorted(Comparator.comparing(OrdersInfo.PlanInfo::getStageNo)).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(planInfos)){
            //最后一期还款日之后还款
            return planInfoList.get(planInfoList.size() - 1).getStageNo() + 1;
        }

        return planInfos.get(0).getStageNo();
    }

    /**
     * 分配息费至利息和保费
     * @param earlySettleFee 提前结清手续费
     * @param amount    息费（利息+保费）
     * @param repayTrialPlanBoList  分期信息
     */
    default void distributeFee(int earlySettleFee, int amount, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount){

        if(earlySettleFee > 0){
            //提前结清手续费记在第一个待还分期上,已经在amount里包含了，就不需要再加leftAmout了
            RepayTrialPlanBo firstPlanBo = repayTrialPlanBoList.get(0);
            firstPlanBo.setLeftEarlySettleFee(firstPlanBo.getLeftEarlySettleFee() + earlySettleFee);
            firstPlanBo.setLeftAmount(firstPlanBo.getLeftAmount() + earlySettleFee);
            if(changeRepayAmount){
                firstPlanBo.setRepayAmount(firstPlanBo.getRepayAmount() + earlySettleFee);
            }

            RepayTrialService.adjustAmountInfo(firstPlanBo, ComponentsEnum.EARLY_SETTLE_FEE, 0, -earlySettleFee, 0);
            firstPlanBo.setLeftAmountChanged(true);
        }

        for (RepayTrialPlanBo planBo : repayTrialPlanBoList){

            int fee = Math.min(planBo.getLeftFee(), amount);
            amount -= fee;
            //调整的利息
            int adjustFee = planBo.getLeftFee() - fee;
            if(adjustFee > 0){
                RepayTrialService.adjustAmountInfo(planBo, ComponentsEnum.FEE, 0, adjustFee, 0);
                planBo.setLeftFee(fee);
                planBo.setLeftAmount(planBo.getLeftAmount() - adjustFee);
                if(changeRepayAmount){
                    planBo.setRepayAmount(planBo.getRepayAmount() - adjustFee);
                }
                planBo.setLeftAmountChanged(true);
            }

            int warrantyFee = Math.min(planBo.getLeftWarrantyFee(), amount);
            amount -= warrantyFee;
            int adjustWarrantyFee = planBo.getLeftWarrantyFee() - warrantyFee;
            if(adjustWarrantyFee > 0){
                RepayTrialService.adjustAmountInfo(planBo, ComponentsEnum.WARRANTY_FEE, 0, adjustWarrantyFee, 0);
                planBo.setLeftWarrantyFee(warrantyFee);
                planBo.setLeftAmount(planBo.getLeftAmount() - adjustWarrantyFee);
                if(changeRepayAmount){
                    planBo.setRepayAmount(planBo.getRepayAmount() - adjustWarrantyFee);
                }
                planBo.setLeftAmountChanged(true);
            }
        }
    }


    /**
     * 分配息费至利息和保费,对客不减免,利息分配的需要和传入的fee一样
     * @param earlySettleFee
     * @param fee
     * @param repayTrialPlanBoList
     */
    default void distributeFeeNotReduce(int earlySettleFee, int fee, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount) {
        //先调整利息
        int index = 1;
        //需要调减的总保费
        int adjustDownWarrantyFee = earlySettleFee;
        //需要分配的总利息
        int needDistributeFee = fee;

        for (RepayTrialPlanBo planBo : repayTrialPlanBoList) {

            if (index++ == 1) {
                //提前结清手续费记在第一个待还分期上
                RepayTrialService.adjustAmountInfo(planBo, ComponentsEnum.EARLY_SETTLE_FEE, 0, -earlySettleFee, 0);
                planBo.setLeftEarlySettleFee(planBo.getLeftEarlySettleFee() + earlySettleFee);
                planBo.setLeftAmount(planBo.getLeftAmount() + earlySettleFee);
                if(changeRepayAmount){
                    planBo.setRepayAmount(planBo.getRepayAmount() + earlySettleFee);
                }
                planBo.setLeftAmountChanged(true);
            }

            //本次调减的利息，需要调增相应的保费
            int adjustUpWarrantyFee = 0;

            if (needDistributeFee > 0) {
                int leftFee = Math.min(needDistributeFee, planBo.getLeftFee() + planBo.getLeftWarrantyFee());
                needDistributeFee -= leftFee;

                //调整的利息
                int adjustDownFee = planBo.getLeftFee() - leftFee;

                if (adjustDownFee != 0) {
                    planBo.setLeftFee(leftFee);
                    planBo.setLeftAmount(planBo.getLeftAmount() - adjustDownFee);
                    if(changeRepayAmount){
                        planBo.setRepayAmount(planBo.getRepayAmount() - adjustDownFee);
                    }
                    RepayTrialService.adjustAmountInfo(planBo, ComponentsEnum.FEE, 0, adjustDownFee, 0);
                    adjustUpWarrantyFee = adjustDownFee;
                    planBo.setLeftAmountChanged(true);
                }
            } else {
                //调整的利息
                int adjustDownFee = planBo.getLeftFee();
                planBo.setLeftFee(0);
                planBo.setLeftAmount(planBo.getLeftAmount() - adjustDownFee);
                if(changeRepayAmount){
                    planBo.setRepayAmount(planBo.getRepayAmount() - adjustDownFee);
                }
                RepayTrialService.adjustAmountInfo(planBo, ComponentsEnum.FEE, 0, adjustDownFee, 0);
                planBo.setLeftAmountChanged(true);
                adjustUpWarrantyFee = adjustDownFee;
            }

            //本次需要调整的保费，正数调减，负数调增
            int adjustWarrantyFee = 0;

            if(planBo.getLeftWarrantyFee() + adjustUpWarrantyFee >= adjustDownWarrantyFee){
                //本次可以把提前结清手续费调整完
                adjustWarrantyFee =  adjustDownWarrantyFee - adjustUpWarrantyFee;
                adjustDownWarrantyFee =  0;
            }else {
                adjustWarrantyFee =  planBo.getLeftWarrantyFee();
                adjustDownWarrantyFee =  adjustDownWarrantyFee - planBo.getLeftWarrantyFee() - adjustUpWarrantyFee;
            }

            //调整的保费不为0
            if(adjustWarrantyFee != 0){
                planBo.setLeftAmount(planBo.getLeftAmount() - adjustWarrantyFee);
                if(changeRepayAmount){
                    planBo.setRepayAmount(planBo.getRepayAmount() - adjustWarrantyFee);
                }
                planBo.setLeftWarrantyFee(planBo.getLeftWarrantyFee() - adjustWarrantyFee);
                RepayTrialService.adjustAmountInfo(planBo, ComponentsEnum.WARRANTY_FEE, 0, adjustWarrantyFee, 0);
                planBo.setLeftAmountChanged(true);
            }

        }
    }

    default void distributeBankFee(RepayTrialOrder originalOrder, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount) {
        RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = originalOrder.getBankEarlySettleInfo();

        if (bankEarlySettleInfo == null || !ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankEarlySettle(), false)) {
            return;
        }
        //资方收取的利息
        int bankChargeFee = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.FEE), 0);
        //提前结清手续费
        int earlySettleFee = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.EARLY_SETTLE_FEE), 0);

        distributeFeeNotReduce(earlySettleFee, bankChargeFee, repayTrialPlanBoList, changeRepayAmount);
    }

    /**
     * 按日计息金额和资方收取利息取大
     * @param originalOrder
     * @param amount
     * @return
     */
    default Integer getRepayAmount(RepayTrialOrder originalOrder, Integer amount) {
        RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = originalOrder.getBankEarlySettleInfo();

        if (bankEarlySettleInfo != null && ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankEarlySettle(), false)) {
            //资方收取的利息
            int bankChargeFee = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.FEE), 0);
            //资方收的利息大于按日计息利息，按资方的收取
            amount = Math.max(amount, bankChargeFee);
        }

        return amount;
    }

    default int getFeeByCapitalIrr(RepayTrialOrder originalOrder, int usedDays, int totalPrincipal) {
        int feeByDay = FunctionTools.calcFeeByDay(totalPrincipal, originalOrder.getCapitalIrr(), usedDays);

        RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = originalOrder.getBankEarlySettleInfo();

        if (bankEarlySettleInfo != null && ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankEarlySettle(), false)) {
            //资方收取的利息
            feeByDay = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.FEE), 0);

            if(feeByDay < 0) {
                //监控告警日志
                LogMonitorUtils.logMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BANK_TRIAL_AMOUNT_ERROR);
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "资方试算利息为负");
            }
        }
        return feeByDay;
    }

}
