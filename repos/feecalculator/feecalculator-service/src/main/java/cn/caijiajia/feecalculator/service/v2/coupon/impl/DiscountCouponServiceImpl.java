package cn.caijiajia.feecalculator.service.v2.coupon.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanConfigsService;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService.isAllRecharge;

@Service
@Slf4j
public class DiscountCouponServiceImpl implements LendCouponService {

    @Autowired
    private CalcPlanService calcPlanService;

    @Override
    public List<TrialStagePlan> trialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        List<TrialStagePlan> originalTrialPlans;
        List<TrialStagePlan> couponStagePlans;
            /*
            当前使用利率折扣券且全回灌类型资方
            (全回灌类型资方指:回灌且无保费/本、息、保全部回灌)
            1. YUECAI(粤财)
                数禾自己计算
            2. CCICBANK(大地)
                完全调用资方试算接口进行试算
             */
        // 区分使用折扣券时的试算场景和放款入账场景
        if (isAllRecharge(loanTrialBo.getLendRule()) && CollectionUtils.isNotEmpty(loanTrialBo.getBankStagePlans())) {
            // 全回灌资方在使用利率折扣券时，按约定docking直接按券后利率回灌计划，只需根据用户定价得出原始计划，算出减免金额即可。本场景下减免金额全折算在手续费中
            // 反推IRR
            BigDecimal actualIRR = getActualIRR(trialStagePlans);
            LoanTrialBo reCalcTrialBo = new LoanTrialBo();
            BeanCopyUtil.copy(loanTrialBo, reCalcTrialBo);
            reCalcTrialBo.setCalcAnnualFeeRate(reCalcTrialBo.getAnnualFeeRate());
            reCalcTrialBo.setBankStagePlans(null);
            // 模拟券前分期计划
            originalTrialPlans = calcPlanService.getTrialStagePlans(reCalcTrialBo);
            couponStagePlans = trialStagePlans;
            loanTrialBo.setCalcAnnualFeeRate(actualIRR);
        } else {
            // 计算折后费率 -> 重算计划 -> 处理尾差
            originalTrialPlans = trialStagePlans;
            couponStagePlans = rateCoupon(loanTrialBo,trialStagePlans);
        }
        return mergeTrialPlans(originalTrialPlans, couponStagePlans, loanTrialBo);
    }

    private List<TrialStagePlan> mergeTrialPlans(List<TrialStagePlan> trialStagePlans, List<TrialStagePlan> couponStagePlans, LoanTrialBo loanTrialBo) {
        Map<Integer, TrialStagePlan> trialRespMap = transformMap(trialStagePlans);
        List<BalanceComponentEnum> balanceComponentEnums = LendCouponService.getBalanceComponentEnums(loanTrialBo.getCoupon(), loanTrialBo.getLendRule());

        return couponStagePlans.stream().map(couponStagePlan -> {
            TrialStagePlan trialStagePlan = trialRespMap.get(couponStagePlan.getStageNo());
            TrialStagePlan newPlans = new TrialStagePlan();
            BeanCopyUtil.copy(couponStagePlan, newPlans);
            int discountValue = Math.max(trialStagePlan.getTotalAmount() - couponStagePlan.getTotalAmount(), 0);
            // 模拟原始计划，优惠券不会减免本金，所有这里直接用券后本金覆盖券前本金，差额放在其他成分中
            newPlans.setOriginalPrincipal(couponStagePlan.getPrincipal());
            if (CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule()) && balanceComponentEnums.contains(BalanceComponentEnum.WARRANTY_FEE)) {
                newPlans.setOriginalWarrantyFee(IntegerUtil.plus(couponStagePlan.getWarrantyFee(), discountValue));
                newPlans.setCouponWarrantyFee(discountValue);
            } else {
                newPlans.setOriginalInterest(IntegerUtil.plus(couponStagePlan.getInterest(), discountValue));
                newPlans.setCouponInterest(discountValue);
            }
            return newPlans;
        }).collect(Collectors.toList());
    }
    private List<TrialStagePlan> rateCoupon(LoanTrialBo loanTrialBo, List<TrialStagePlan> trialStagePlans) {
        Coupon coupon = loanTrialBo.getCoupon();
        List<TrialStagePlan> couponStagePlans = trialStagePlans;
        switch (coupon.getCouponTypeEnum()) {
            case FIXED_RATE_COUPON:
                couponStagePlans = fixRateCoupon(loanTrialBo);
                break;
            case INTEREST_DISCOUNT_COUPON:
                couponStagePlans = interestDistinctCoupon(trialStagePlans, loanTrialBo);
                break;
            case INTEREST_RATE_DISCOUNT: // 利率折扣券(新：无上限)
                couponStagePlans = interestDistinctCouponNoLimit(loanTrialBo);
                break;
            default:
                log.warn("错误的优惠券类型:{}", coupon);
                break;
        }
        return couponStagePlans;
    }

    private BigDecimal getActualIRR(List<TrialStagePlan> trialStagePlans) {
        Integer totalPrincipal = trialStagePlans.stream().mapToInt(TrialStagePlan :: getPrincipal).sum();
        List<Integer> stagePlanAmountList = trialStagePlans.stream().map(TrialStagePlan::getTotalAmount).collect(Collectors.toList());
        return FunctionTools.calcIRR(totalPrincipal, stagePlanAmountList);
    }

    private List<TrialStagePlan> interestDistinctCouponNoLimit(LoanTrialBo loanTrialBo) {
        CjjClientPreconditions.checkArgument(StringUtils.isNotBlank(loanTrialBo.getCoupon().getUseConditions()));
        CouponUseConditions couponUseCondition = LendCouponService.transferUserConditions(loanTrialBo.getCoupon().getUseConditions());

        CjjClientPreconditions.checkNotNull(couponUseCondition.getDiscountRatioValue());
        CjjClientPreconditions.checkNotNull(couponUseCondition.getDiscountRatio());
        CjjClientPreconditions.checkNotNull(couponUseCondition.getDiscountRatioLimitValue());

        BigDecimal newAnnualFeeRate = calcAnnualFeeRateByCoupon(loanTrialBo.getCalcAnnualFeeRate(), couponUseCondition);
        return reCalcTrialPlansByDiscountRate(loanTrialBo, newAnnualFeeRate);
    }

    private BigDecimal calcAnnualFeeRateByCoupon(BigDecimal annualFeeRate, CouponUseConditions couponUseCondition) {
        // 折扣后定价
        BigDecimal discountRatio = getNewAnnualFeeRate(annualFeeRate, couponUseCondition);
        // 折扣比例下限
        BigDecimal discountRatioLimitValue = FunctionTools.divide100(couponUseCondition.getDiscountRatioLimitValue());
        // 最终定价：用户定价 * (1 - 折扣比例),且 【用户定价 >= 最终定价 >= 券利率下限/资方利率】
        return discountRatio.max(discountRatioLimitValue).min(annualFeeRate);
    }

    private List<TrialStagePlan> interestDistinctCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        List<BalanceComponentEnum> couponEffectiveBalance = LendCouponService.getBalanceComponentEnums(loanTrialBo.getCoupon(), loanTrialBo.getLendRule());
        CjjClientPreconditions.checkArgument(StringUtils.isNotBlank(loanTrialBo.getCoupon().getUseConditions()));
        CouponUseConditions couponUseCondition = getCouponUseConditions(loanTrialBo.getCoupon().getUseConditions());
        BigDecimal newAnnualFeeRate = getNewAnnualFeeRate(loanTrialBo.getCalcAnnualFeeRate(), couponUseCondition);
        List<TrialStagePlan> couponStagePlans = reCalcTrialPlansByDiscountRate(loanTrialBo, newAnnualFeeRate);
        // 处理优惠 > 券面额场景
        couponStagePlans = dealCouponValue(trialStagePlans, loanTrialBo, couponEffectiveBalance, couponUseCondition, couponStagePlans);
        return couponStagePlans;
    }

    private CouponUseConditions getCouponUseConditions(String useConditions) {
        List<CouponUseConditions> couponUseConditions = JSON.parseArray(useConditions, CouponUseConditions.class);
        if(CollectionUtils.isEmpty(couponUseConditions) || couponUseConditions.get(0) == null){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "优惠券信息错误!");
        }
        return couponUseConditions.get(0);
    }

    private BigDecimal getNewAnnualFeeRate(BigDecimal annualFeeRate, CouponUseConditions couponUseCondition) {
        BigDecimal discount = getDiscount(couponUseCondition);
        BigDecimalBuilder originFeeRate = new BigDecimalBuilder(annualFeeRate);
        return originFeeRate.multiply(discount).valueof();
    }

    private List<TrialStagePlan> reCalcTrialPlansByDiscountRate(LoanTrialBo loanTrialBo, BigDecimal newAnnualFeeRate) {
        BigDecimal realRate = LoanConfigsService.getNearGearsAnnualFeeRate(newAnnualFeeRate, loanTrialBo.getLendRule(), loanTrialBo.getCapitalIRR());
        loanTrialBo.setCalcAnnualFeeRate(realRate);
        return calcPlanService.getTrialStagePlans(loanTrialBo);
    }

    /**
     * 处理折扣后优惠金额的尾差问题
     * @param trialStagePlans
     * @param loanTrialBo
     * @param couponEffectiveBalance
     * @param couponUseCondition
     * @param couponStagePlans
     * @return
     */
    private List<TrialStagePlan> dealCouponValue(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo, List<BalanceComponentEnum> couponEffectiveBalance, CouponUseConditions couponUseCondition, List<TrialStagePlan> couponStagePlans) {
        int maxDeductAmount = getDeductMaxAmount(couponUseCondition);
        int deductAmount = getDeductAmount(trialStagePlans, couponStagePlans);
        // 获取减免总额 > 优惠券最大优惠金额,重算分期计划
        if (deductAmount > maxDeductAmount) {
            // 获取IRR，获取分期计划，重算减免金额
            BigDecimal newIrr = getNewIrr(trialStagePlans, maxDeductAmount);
            couponStagePlans = reCalcTrialPlansByDiscountRate(loanTrialBo, newIrr);
            // 资方试算时不处理尾差
            if (handleDiffValue(loanTrialBo.getLendRule() )) {
                // 再次对最后一期重新赋值，防止出现尾差
                handleForMoreThanCouponAmount(trialStagePlans, couponEffectiveBalance, couponStagePlans, maxDeductAmount);
            }
        }
        return couponStagePlans;
    }

    private static BigDecimal getDiscount(CouponUseConditions couponUseCondition) {
        String discountStr = couponUseCondition.getDiscountRatio();
        BigDecimalBuilder discountBuilder = new BigDecimalBuilder(new BigDecimal(discountStr.substring(0, discountStr.length() - 1)));
        BigDecimal discount =  discountBuilder.divide(FunctionTools.ONE_HUNDRED.intValue()).valueof();
        BigDecimalBuilder one = new BigDecimalBuilder(new BigDecimal("1"));
        return one.subtract(discount).valueof();
    }


    private static int getDeductMaxAmount(CouponUseConditions couponUseCondition) {
        String deductMaxAmountStr = couponUseCondition.getRedeemAmtMaxLimit();
        BigDecimalBuilder deductMaxAmountBuilder = new BigDecimalBuilder(new BigDecimal(deductMaxAmountStr));
        return deductMaxAmountBuilder.multiply(FunctionTools.ONE_HUNDRED.intValue()).intValue();
    }

    private int getDeductAmount(List<TrialStagePlan> originalLendTrialResp, List<TrialStagePlan> interestDeductTrialResp) {
        int originTotalAmount = originalLendTrialResp.stream().mapToInt(TrialStagePlan::getTotalAmount).sum();
        int currentTotalAmount = interestDeductTrialResp.stream().mapToInt(TrialStagePlan::getTotalAmount).sum();
        // 减免金额
        return originTotalAmount - currentTotalAmount;
    }

    private BigDecimal getNewIrr(List<TrialStagePlan> trialStagePlans, int maxDeductAmount) {
        int totalPrincipal = trialStagePlans.stream().mapToInt(TrialStagePlan::getPrincipal).sum();
        List<Integer> calcIRRIncome = buildCalcIRRParam(trialStagePlans, maxDeductAmount);
        // 计算IRR
        return FunctionTools.calcIRR(totalPrincipal, calcIRRIncome);
    }

    /**
     * 若减免金额大于优惠券最大金额，则给新生成分期最后一期重新赋值
     */
    private void handleForMoreThanCouponAmount(List<TrialStagePlan> originalTrialList, List<BalanceComponentEnum> couponCompositions,
                                               List<TrialStagePlan> couponTrialPlans, int maxDeductAmount) {
        int finalDeductAmount = getDeductAmount(originalTrialList, couponTrialPlans);
        Map<Integer, TrialStagePlan> originalTrialPlansMap = transformMap(originalTrialList);
        //  折扣金额 != 卷面额，此时应用券面额做完减免金额，此处逻辑为解决尾差
        if (finalDeductAmount == maxDeductAmount) {
            return;
        }
        int lastStageNo = couponTrialPlans.size();

        int leftCouponAmount = maxDeductAmount;
        for (TrialStagePlan couponTrial : couponTrialPlans) {
            TrialStagePlan originalTrial = originalTrialPlansMap.get(couponTrial.getStageNo());
            if (couponTrial.getStageNo() != lastStageNo) {
                leftCouponAmount -= IntegerUtil.subtract(couponTrial.getInterest(), originalTrial.getInterest())
                        + IntegerUtil.subtract(couponTrial.getWarrantyFee(), originalTrial.getWarrantyFee());
                continue;
            }
            // 处理最后一期逻辑
            if (couponCompositions.size() == 1 && couponCompositions.contains(BalanceComponentEnum.WARRANTY_FEE)) {
                CjjClientPreconditions.checkNotNull(originalTrial.getOriginalWarrantyFee(), "配置异常");
                couponTrial.setWarrantyFee(IntegerUtil.subtract(leftCouponAmount, originalTrial.getWarrantyFee()));
            } else {
                if (couponTrial.getWarrantyFee() != null) {
                    int couponWarrantyFee = Integer.min(originalTrial.getWarrantyFee(), leftCouponAmount);
                    couponTrial.setWarrantyFee(IntegerUtil.subtract(couponWarrantyFee, originalTrial.getWarrantyFee()));
                    leftCouponAmount -= couponWarrantyFee;
                }
                int couponInterest = Integer.min(couponTrial.getInterest(), leftCouponAmount);
                couponTrial.setInterest(IntegerUtil.subtract(couponInterest, originalTrial.getInterest()));
            }
        }
    }


    private List<Integer> buildCalcIRRParam(List<TrialStagePlan> trialStagePlans, int diffAmount) {
        // 获取期数
        int totalStage = trialStagePlans.size();
        List<Integer> valuesList = Lists.newArrayList();
        // 获取临时分期计划，用户计算新的IRR
        Integer addAmount = diffAmount / totalStage;
        Integer lastAddAmount = diffAmount - (addAmount * (totalStage - 1));
        List<TrialStagePlan> soredResp = trialStagePlans.stream().sorted(Comparator.comparing(TrialStagePlan::getStageNo)).collect(Collectors.toList());
        soredResp.forEach(item -> {
            if(item.getStageNo() == trialStagePlans.size()){
                valuesList.add(item.getTotalAmount() - lastAddAmount);
            }else {
                valuesList.add(item.getTotalAmount() - addAmount);
            }
        });
        return valuesList;
    }

    /**
     * 是否处理尾差
     * @param lendRule
     * @return
     */
    private boolean handleDiffValue(LendRule lendRule) {
        // 全回灌，且资方试算时不处理尾差，全部以资方为准
        return !(CalcPlanService.fundTrialFlag(lendRule) && isAllRecharge(lendRule));
    }

    private List<TrialStagePlan> fixRateCoupon(LoanTrialBo loanTrialBo) {
        CjjClientPreconditions.checkArgument(StringUtils.isNotBlank(loanTrialBo.getCoupon().getUseConditions()));
        CouponUseConditions couponUseCondition = getCouponUseConditions(loanTrialBo.getCoupon().getUseConditions());
        BigDecimal fixedRate = getFixRate(couponUseCondition);
        return reCalcTrialPlansByDiscountRate(loanTrialBo, fixedRate);
    }

    private BigDecimal getFixRate(CouponUseConditions couponUseCondition) {
        String fixedRateStr = couponUseCondition.getFixedRate();
        BigDecimalBuilder fixedRateBuilder = new BigDecimalBuilder(new BigDecimal(fixedRateStr.substring(0, fixedRateStr.length() - 1)));
        return fixedRateBuilder.divide(100).valueof();
    }
}
