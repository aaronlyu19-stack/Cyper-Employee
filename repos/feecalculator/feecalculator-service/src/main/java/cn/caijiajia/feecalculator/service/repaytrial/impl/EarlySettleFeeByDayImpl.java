package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.RepayTrialPlanBo;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethod;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 提前结清a算法，按订单年化收息费至当天
 * @author zhangxin
 * @date 2019-12-04 14:05
 */
@Service
public class EarlySettleFeeByDayImpl implements EarlySettleCalculatorMethod {



    @Override
    public void earlySettleCalculator(RepayTrialOrder originalOrder, Date repayDate, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount, boolean isBill) {


        int startStage = getEarlySettleStageNo(originalOrder.getOriginalStagePlans(), repayDate);

        int usedDays = getUsedDays(originalOrder.getFirstInterestDate(), repayDate, originalOrder.getOriginalStagePlans(), startStage);

        int totalPrincipal = originalOrder.getOriginalStagePlans().stream()
                .filter(planInfo -> planInfo.getStageNo() >= startStage)
                .mapToInt(OrdersInfo.PlanInfo::getPrincipal).sum();

        //提前结清手续费
        int earlySettleFee = 0;

        if (originalOrder.getCapitalIrr() == null) {
            originalOrder.setCapitalIrr(originalOrder.getAnnualFeeRate());
        }

        //对客定价按日计息应收息费
        Integer amountByDay = FunctionTools.calcFeeByDay(totalPrincipal, originalOrder.getAnnualFeeRate(), usedDays);

        //当前提前结清的分期
        List<OrdersInfo.PlanInfo> planInfos = originalOrder.getOriginalStagePlans().stream()
                .filter(planInfo -> planInfo.getStageNo() == startStage).collect(Collectors.toList());
        OrdersInfo.PlanInfo currentPlan = planInfos.get(0);

        //按资金成本计算应收利息
        int feeByDay = getFeeByCapitalIrr(originalOrder, usedDays, totalPrincipal);
        //利息
        int fee = Math.min(feeByDay, currentPlan.getLeftFee());
        //保费
        int warrantyFee = Math.min(ObjectUtils.defaultIfNull(currentPlan.getLeftWarrantyFee(), 0), amountByDay - feeByDay);

        if(warrantyFee < 0){
            warrantyFee = 0;
        }

        //分配金额
        distributeFee(earlySettleFee, fee + warrantyFee, repayTrialPlanBoList, changeRepayAmount);
        distributeFeeNotReduce(0, fee, repayTrialPlanBoList, changeRepayAmount);

//        amount = getRepayAmount(originalOrder, amount);
//
//        //订单剩余息费
//        int totalLeftAmount = originalOrder.getOriginalStagePlans().stream()
//                .mapToInt(planInfo -> planInfo.getLeftFee() + ObjectUtils.defaultIfNull(planInfo.getLeftWarrantyFee(), 0)).sum();
//        //提前结清收取利息和订单剩余息费取小
//        amount = Math.min(amount, totalLeftAmount);
//
//        //分配息费
//        distributeFee(earlySettleFee, ObjectUtils.defaultIfNull(amount, 0), repayTrialPlanBoList);
//
//        //分配资方收取金额
//        distributeBankFee(originalOrder, repayTrialPlanBoList);

    }

}
