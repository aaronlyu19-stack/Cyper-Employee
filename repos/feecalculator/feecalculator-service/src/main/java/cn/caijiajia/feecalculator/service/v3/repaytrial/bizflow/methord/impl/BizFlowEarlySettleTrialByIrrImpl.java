package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.impl;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeByDayService;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleTrialService;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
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
 * @author zhangxin
 * @date 2020-12-07 16:50
 */
@Service
public class BizFlowEarlySettleTrialByIrrImpl implements BizFlowEarlySettleTrialService {

    @Autowired
    private EqualPrincipalAndFeeService equalPrincipalAndFeeService;

    @Autowired
    private EqualPrincipalAndFeeByDayService equalPrincipalAndFeeByDayService;

    @Override
    public void earlySettleTrial(boolean isBill, Date repayDate, OrderInfoBo orderBo) {
        int earlySettleStage = getEarlySettleStageNo(orderBo, repayDate);
        //占用天数
        int usedDays = getUseDay(orderBo, repayDate, earlySettleStage);

        //挡板上限费率
        BigDecimal highestIrr = orderBo.getRepayTrialOrderConfigs().getHighestIrr();
        //先根据本金生产标准等额本息的订单，已按分期从小到大排序
        List<LendTrialResp> standardPlanList = getStandardPlanList(orderBo.getPrincipal(), orderBo.getTotalStage(), highestIrr);

        if (isBill) {
            StagePlanInfoBo firstPlan = orderBo.getOriginalStagePlanList()
                    .stream()
                    .filter(stagePlanBo -> stagePlanBo.getStageNo() == 1)
                    .collect(Collectors.toList())
                    .get(0);

            standardPlanList = reTrialFirstPlan(orderBo.getFirstInterestDate(), orderBo.getPrincipal(), highestIrr
                    , standardPlanList, firstPlan.getRepaymentDate());
        }

        //提前结清分期之前的分期息费金额
        int beforeStandardAmount = standardPlanList.stream()
                .filter(planInfo -> planInfo.getStage() < earlySettleStage)
                .mapToInt(planInfo -> planInfo.getFee() + planInfo.getWarrantyFee()).sum();
        //占用本金
        int totalPrincipal = standardPlanList.stream().filter(plan -> plan.getStage() >= earlySettleStage)
                .mapToInt(LendTrialResp::getPrincipal).sum();
        //按irr 36计算上限金额
        Integer standardAmount = beforeStandardAmount + FunctionTools.calcFeeByDay(totalPrincipal, highestIrr, usedDays);

        //订单实际分期计算占用本金
        int totalOriginalPrincipal = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() >= earlySettleStage)
                .mapToInt(plan -> plan.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL).getPostValue())
                .sum();

        //提前结清分期之前的分期息费金额
        int beforeOriginalAmount = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() < earlySettleStage)
                .mapToInt(planInfo -> {
                    int fee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostValue(), 0) : 0;
                    int warrantyFee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.WARRANTY_FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE).getPostValue(), 0) : 0;
                    return fee + warrantyFee;
                })
                .sum();


        //订单按日计息应收息费
        int amountByDay = FunctionTools.calcFeeByDay(totalOriginalPrincipal, orderBo.getAnnualFeeRate(), usedDays);
        //订单年化按日计息挡板金额
        int originalAmount = beforeOriginalAmount + amountByDay;

        //订单剩余息费
        int totalLeftAmount = orderBo.getOriginalStagePlanList()
                .stream()
                .mapToInt(planInfo -> {
                    int fee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0;
                    int warrantyFee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.WARRANTY_FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0;
                    return fee + warrantyFee;
                })
                .sum();


        //提前结清应收
        int needRepayMount = Math.min(standardAmount - originalAmount + amountByDay, totalLeftAmount);
        //按资金成本计算应收利息
        int feeByDay = getFeeByCapitalIrr(orderBo, usedDays, totalOriginalPrincipal);

        //当前提前结清的分期
        StagePlanInfoBo earlySettlePlan = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> stagePlanBo.getStageNo() == earlySettleStage)
                .collect(Collectors.toList())
                .get(0);

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = earlySettlePlan.getAdjustAmountInfoBo();
        //利息
        int fee = Math.min(feeByDay, adjustAmountInfoBo.containsKey(ComponentsEnum.FEE) ? ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0);
        //保费
        int warrantyFee = Math.min(amountByDay - feeByDay, adjustAmountInfoBo.containsKey(ComponentsEnum.WARRANTY_FEE) ? ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0);

        warrantyFee = Math.max(0, warrantyFee);

        //提前结清手续费
        int earlySettleFee = needRepayMount - fee - warrantyFee;

        int originalEarlySettleFee = Math.min(feeByDay, adjustAmountInfoBo.containsKey(ComponentsEnum.EARLY_SETTLE_FEE) ?
                ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE).getPostLeftValue(), 0) : 0);
        if (originalEarlySettleFee > 0) {
            earlySettleFee = 0;
        }

        //分配金额
        distribute(orderBo.getRepayStagePlanList(), fee, warrantyFee, earlySettleFee);
    }

    /**
     * 根据费率计算标准的等额本息
     *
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
                .rate(rate)
                .totalStage(totalStage)
                .types(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE.toString())
                .build();

        return equalPrincipalAndFeeService.getLendTrialList(req);
    }

    public List<LendTrialResp> reTrialFirstPlan(Date firstInterestDate, int principal, BigDecimal highestIrr
            , List<LendTrialResp> standardPlanList, Date repaymentDate) {
        LendTrialResp firstStandPlan = standardPlanList.stream()
                .filter(plan -> plan.getStage() == 1)
                .collect(Collectors.toList())
                .get(0);

        LendTrialResp lendTrialResp = getByDayPlan(firstInterestDate, repaymentDate, principal, highestIrr);
        lendTrialResp.setPrincipal(firstStandPlan.getPrincipal());
        lendTrialResp.setOriginalPrincipal(firstStandPlan.getPrincipal());

        standardPlanList.remove(firstStandPlan);

        standardPlanList.add(lendTrialResp);

        return standardPlanList.stream()
                .sorted(Comparator.comparing(LendTrialResp::getStage))
                .collect(Collectors.toList());
    }

    private LendTrialResp getByDayPlan(Date firstInterestDate, Date repaymentDate, int principal, BigDecimal annualFeeRate) {

        int interestDays = DateUtil.getDaysBetween(firstInterestDate, repaymentDate);

        Map<RateType, BigDecimal> rate = Maps.newHashMap();
        rate.put(RateType.DayRate, annualFeeRate.divide(new BigDecimal(FunctionTools.YEAR_OF_DAY), 8, RoundingMode.HALF_UP));

        LendTrialReq req = LendTrialReq.builder()
                .principal(principal)
                .rate(rate)
                .totalStage(1)
                .initInterestDate(firstInterestDate)
                .interestDays(interestDays)
                .types(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_BY_DAY.toString())
                .build();

        List<LendTrialResp> respList = equalPrincipalAndFeeByDayService.getLendTrialList(req);

        return respList.get(0);
    }
}
