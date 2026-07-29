package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.RepayTrialPlanBo;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethod;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-09-08 11:34
 */
@Service
public class EarlySettleByAprImpl implements EarlySettleCalculatorMethod {

    @Override
    public void earlySettleCalculator(RepayTrialOrder originalOrder, Date repayDate, List<RepayTrialPlanBo> repayTrialPlanBoList,
                                      boolean changeRepayAmount, boolean isBill) {
        BigDecimal monthFeeRate = originalOrder.getHighestIrr().divide(new BigDecimal(12), 15, RoundingMode.HALF_UP);
        //提前结清的分期
        int earlySettleStage = getEarlySettleStageNo(originalOrder.getOriginalStagePlans(), repayDate);
        //apr挡板金额
        int maxAmount = new BigDecimal(originalOrder.getPrincipal()).multiply(monthFeeRate).multiply(new BigDecimal(earlySettleStage)).setScale(0, RoundingMode.HALF_UP).intValue();
        //已到期息费
        int repayAmount = originalOrder.getOriginalStagePlans()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() < earlySettleStage)
                .mapToInt(planInfo -> ObjectUtils.defaultIfNull(planInfo.getFee(), 0) + ObjectUtils.defaultIfNull(planInfo.getWarrantyFee(), 0))
                .sum();
        //提前结清未还本金
        int notRepayPrincipal = originalOrder.getOriginalStagePlans()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() >= earlySettleStage)
                .mapToInt(OrdersInfo.PlanInfo::getPrincipal)
                .sum();
        //计算占用天数
        int usedDays = getUsedDays(originalOrder.getFirstInterestDate(), repayDate, originalOrder.getOriginalStagePlans(), earlySettleStage);
        //结清当期资方利息
        int feeByDay = getFeeByCapitalIrr(originalOrder, usedDays, notRepayPrincipal);

        //订单剩余息费
        int totalLeftAmount = originalOrder.getOriginalStagePlans()
                .stream()
                .mapToInt(planInfo -> ObjectUtils.defaultIfNull(planInfo.getLeftFee(), 0) + ObjectUtils.defaultIfNull(planInfo.getLeftWarrantyFee(), 0))
                .sum();
        //挡板-已到期与未到期息费取小
        int amount = Math.min(maxAmount - repayAmount, totalLeftAmount);
        //结清应收
        int needRepayAmount = Math.max(amount, feeByDay);
        //提前结清分期
        OrdersInfo.PlanInfo earlySettlePlan = originalOrder.getOriginalStagePlans()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() == earlySettleStage)
                .collect(Collectors.toList())
                .get(0);
        //提前结清当期剩余利息
        int earlySettlePlanLeftFee = earlySettlePlan.getLeftFee();
        int earlySettlePlanLeftWarrantyFee = earlySettlePlan.getLeftWarrantyFee();
        //利息
        int fee = Math.min(feeByDay, earlySettlePlanLeftFee);
        if(fee < 0){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "提前结清就算利息为负");
        }
        //保费
        int warrantyFee = Math.min(needRepayAmount - fee, earlySettlePlanLeftWarrantyFee) < 0 ? 0 : Math.min(needRepayAmount - fee, earlySettlePlanLeftWarrantyFee);

        //提前结清手续费
        int earlySettleFee = needRepayAmount - fee - warrantyFee;

        if(ObjectUtils.defaultIfNull(earlySettlePlan.getLeftPrepaymentFee(), 0) > 0){
            earlySettleFee = 0;
        }
        //分配金额
        distributeFee(earlySettleFee, fee + warrantyFee, repayTrialPlanBoList, changeRepayAmount);
        distributeFeeNotReduce(0, fee, repayTrialPlanBoList, changeRepayAmount);

    }
}
