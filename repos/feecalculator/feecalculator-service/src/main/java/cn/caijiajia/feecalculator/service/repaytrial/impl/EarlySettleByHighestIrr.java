package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.RepayTrialPlanBo;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeByDayService;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeService;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethod;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 提前结清按IRR36计算应收息费，差值调为保费
 * @author zhangxin
 * @date 2019-12-04 14:25
 */
@Service
public class EarlySettleByHighestIrr implements EarlySettleCalculatorMethod {

    @Autowired
    private EqualPrincipalAndFeeService equalPrincipalAndFeeService;

    @Autowired
    private EqualPrincipalAndFeeByDayService equalPrincipalAndFeeByDayService;

    @Override
    public void earlySettleCalculator(RepayTrialOrder originalOrder, Date repayDate, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount, boolean isBill) {
        //提前结清的分期
        int startStage = getEarlySettleStageNo(originalOrder.getOriginalStagePlans(), repayDate);

        if (originalOrder.getFirstInterestDate() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "firstInterestDate不能为空");
        }

        //计算占用天数
        int usedDays = getUsedDays(originalOrder.getFirstInterestDate(), repayDate, originalOrder.getOriginalStagePlans(), startStage);

        //挡板上限费率
        BigDecimal highestIrr = originalOrder.getHighestIrr() == null ? Constants.HIGHEST_IRR : originalOrder.getHighestIrr();

        //先根据本金生产标准等额本息的订单，已按分期从小到大排序
        List<LendTrialResp> standardPlanList = getStandardPlanList(originalOrder.getPrincipal(), originalOrder.getTotalStage(), highestIrr);

        if(isBill){
            //账期制重新计算第一期的分期计划
            OrdersInfo.PlanInfo firstPlan = originalOrder.getOriginalStagePlans().stream()
                    .filter(planInfo -> planInfo.getStageNo() == 1)
                    .collect(Collectors.toList())
                    .get(0);

            standardPlanList = reTrialFirstPlan(originalOrder.getFirstInterestDate(), originalOrder.getPrincipal(), highestIrr, standardPlanList, firstPlan);

        }

        //占用本金
        int totalPrincipal = standardPlanList.stream().filter(plan -> plan.getStage() >= startStage)
                .mapToInt(LendTrialResp::getPrincipal).sum();
        //提前结清分期之前的分期息费金额
        int beforeStandardAmount = standardPlanList.stream()
                .filter(planInfo -> planInfo.getStage() < startStage)
                .mapToInt(planInfo -> planInfo.getFee() + planInfo.getWarrantyFee()).sum();
        //按irr 36计算上限金额
        Integer standardAmount = beforeStandardAmount + FunctionTools.calcFeeByDay(totalPrincipal, highestIrr, usedDays);

        //订单实际分期计算占用本金
        int totalOriginalPrincipal = originalOrder.getOriginalStagePlans().stream()
                .filter(planInfo -> planInfo.getStageNo() >= startStage)
                .mapToInt(OrdersInfo.PlanInfo::getPrincipal).sum();

        //提前结清分期之前的分期息费金额
        int beforeOriginalAmount = originalOrder.getOriginalStagePlans().stream()
                .filter(planInfo -> planInfo.getStageNo() < startStage)
                .mapToInt(planInfo -> planInfo.getFee() + ObjectUtils.defaultIfNull(planInfo.getWarrantyFee(), 0)).sum();

        if (originalOrder.getAnnualFeeRate() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "annualFeeRate不能为空");
        }

        //订单按日计息应收息费
        int amountByDay = FunctionTools.calcFeeByDay(totalOriginalPrincipal, originalOrder.getAnnualFeeRate(), usedDays);
        //订单年化按日计息挡板金额
        int originalAmount = beforeOriginalAmount + amountByDay;

        //订单剩余息费
        int totalLeftAmount = originalOrder.getOriginalStagePlans().stream()
                .mapToInt(planInfo -> planInfo.getLeftFee() + ObjectUtils.defaultIfNull(planInfo.getLeftWarrantyFee(), 0)).sum();

        if (originalOrder.getCapitalIrr() == null) {
//            noCapitalIrrCalculator(originalOrder, repayTrialPlanBoList, standardAmount, amountByDay, originalAmount, totalLeftAmount);
            originalOrder.setCapitalIrr(originalOrder.getAnnualFeeRate());
        }
        //提前结清应收
        int needRepayMount = Math.min(standardAmount - originalAmount + amountByDay, totalLeftAmount);
        //按资金成本计算应收利息
        int feeByDay = getFeeByCapitalIrr(originalOrder, usedDays, totalOriginalPrincipal);

        //当前提前结清的分期
        List<OrdersInfo.PlanInfo> planInfos = originalOrder.getOriginalStagePlans().stream()
                .filter(planInfo -> planInfo.getStageNo() == startStage).collect(Collectors.toList());
        OrdersInfo.PlanInfo currentPlan = planInfos.get(0);
        //利息
        int fee = Math.min(currentPlan.getLeftFee(), feeByDay);
        //保费
        int warrantyFee = Math.min(ObjectUtils.defaultIfNull(currentPlan.getLeftWarrantyFee(), 0), amountByDay - feeByDay);
        if(warrantyFee < 0){
            warrantyFee = 0;
        }
        //提前结清手续费
        int earlySettleFee = needRepayMount - fee - warrantyFee;
        if(ObjectUtils.defaultIfNull(currentPlan.getLeftPrepaymentFee(), 0) > 0){
            earlySettleFee = 0;
        }
        //分配金额
        distributeFee(earlySettleFee, fee + warrantyFee, repayTrialPlanBoList, changeRepayAmount);
        distributeFeeNotReduce(0, fee, repayTrialPlanBoList, changeRepayAmount);
    }



    private void noCapitalIrrCalculator(RepayTrialOrder originalOrder, List<RepayTrialPlanBo> repayTrialPlanBoList, Integer standardAmount, int amountByDay, int originalAmount, int totalLeftAmount, boolean changeRepayAmount) {
        //资方收的利息如果大于按日计息利息，按资方的收取
        int amount = getRepayAmount(originalOrder, amountByDay);

        //提前结清手续费
        int earlySettleFee = standardAmount - originalAmount;

        if(amount > amountByDay){
            //资方收取的利息大于按日计息利息,此时应减少提前结清手续费
            int temp = amount - amountByDay;
            earlySettleFee = Math.max(earlySettleFee - temp, 0);
        }

        //应收息费
        int needRepayAmount = Math.min(amount + earlySettleFee, totalLeftAmount);

        if(needRepayAmount < totalLeftAmount){
            //分配息费
            distributeFee(earlySettleFee, amount, repayTrialPlanBoList, false);
        }

        //分配资方收取金额
        distributeBankFee(originalOrder, repayTrialPlanBoList, false);
    }


    /**
     * 根据费率计算标准的等额本息
     * @param principal
     * @param totalStage
     * @param yearRate
     * @return
     */
    public List<LendTrialResp> getStandardPlanList(int principal, int totalStage, BigDecimal yearRate) {
        //月费率
        BigDecimal monthRate = RateType.YearRate.toMonthRate(yearRate);
        Map<RateType, BigDecimal> rate = Maps.newHashMap();
        rate.put(RateType.MonthRate, monthRate);

        LendTrialReq req = LendTrialReq.builder().principal(principal)
                .totalStage(totalStage)
                .types(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE.toString())
                .rate(rate)
                .build();

        return equalPrincipalAndFeeService.getLendTrialList(req);
    }

    public List<LendTrialResp> reTrialFirstPlan(Date firstInterestDate, int principal, BigDecimal highestIrr, List<LendTrialResp> standardPlanList, OrdersInfo.PlanInfo firstPlan) {
        LendTrialResp firstStandPlan = standardPlanList.stream()
                .filter(plan -> plan.getStage() == 1)
                .collect(Collectors.toList())
                .get(0);

        LendTrialResp lendTrialResp = getByDayPlan(firstInterestDate, firstPlan.getRepaymentDate(), principal, highestIrr);

        lendTrialResp.setPrincipal(firstStandPlan.getPrincipal());
        lendTrialResp.setOriginalPrincipal(firstStandPlan.getPrincipal());

        standardPlanList = standardPlanList.stream()
                .filter(plan -> plan.getStage() != 1)
                .collect(Collectors.toList());

        standardPlanList.add(lendTrialResp);

        standardPlanList = standardPlanList.stream()
                .sorted(Comparator.comparing(LendTrialResp::getStage))
                .collect(Collectors.toList());
        return standardPlanList;
    }


    private LendTrialResp getByDayPlan(Date firstInterestDate, Date repaymentDate, int principal, BigDecimal annualFeeRate){

        int interestDays = DateUtil.getDaysBetween(firstInterestDate, repaymentDate);

        Map<RateType, BigDecimal> rate = Maps.newHashMap();
        rate.put(RateType.DayRate, annualFeeRate.divide(new BigDecimal(FunctionTools.YEAR_OF_DAY), 8, RoundingMode.HALF_UP));

        LendTrialReq req = LendTrialReq.builder().principal(principal)
                .totalStage(1)
                .types(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_BY_DAY.toString())
                .initInterestDate(firstInterestDate)
                .interestDays(interestDays)
                .rate(rate)
                .build();

        List<LendTrialResp> respList = equalPrincipalAndFeeByDayService.getLendTrialList(req);

        return respList.get(0);
    }
}
