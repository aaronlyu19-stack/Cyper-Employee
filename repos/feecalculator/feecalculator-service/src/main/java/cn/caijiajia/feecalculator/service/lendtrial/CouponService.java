package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.feecalculator.common.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by qmac on 18/1/30.
 */
@Service
@Slf4j
public class CouponService {

    @Autowired
    private CalculationMethodFactory calculationMethodFactory;
    @Autowired
    private EqualPrincipalAndFeeService equalPrincipalAndFeeService;

    public List<LendTrialResp> computeWishCoupon(List<LendTrialResp> lendTrialList, LendTrialReq lendTrialReq
            , LendingTrialReq.LendingTrial lendingTrial, Date originalLendDate) {
        Coupon coupon = lendTrialReq.getCoupon();
        if (coupon == null || coupon.getCouponTypeEnum() == CouponTypeEnum.NONE) {
            return lendTrialList;
        }
        switch (coupon.getCouponTypeEnum()) {
            case INTEREST_FREE:
                return computeWithInterestFree(lendTrialList,lendTrialReq.getCouponAdjustWarrantyFee());
            case INTEREST:
                if(LendTrialService.needDealMonthEndLendDate(lendingTrial, originalLendDate)) {
                    //重新计算第一期保费
                    dealFirstPlanWarranty(originalLendDate, lendTrialReq, lendTrialList);
                }
                return computeWishVoucher(coupon, lendTrialList,lendTrialReq.getCouponAdjustWarrantyFee());
            case INTEREST_OFF:
                return computeWithInterestOff(coupon, lendTrialList,lendTrialReq.getCouponAdjustWarrantyFee());
            case INTEREST_DISCOUNT_COUPON:
            case FIXED_RATE_COUPON:
                if (BankEnum.CCICBANK.name().equals(lendTrialReq.getBank())) {
                    return interestDeductLendTrialCCICBANK(lendTrialList, lendTrialReq);
                }
                List<LendTrialResp> couponLendTrialRest = interestDeductLendTrial(lendTrialList, lendTrialReq);
                if(LendTrialService.needDealMonthEndLendDate(lendingTrial, originalLendDate)) {
                    //重新计算第一期保费
                    dealFirstPlanWarranty(originalLendDate, lendTrialReq, couponLendTrialRest);
                }
                return couponLendTrialRest;
                default:return lendTrialList;
        }
    }

    // 免息券；目前只减手续费，不减保费
    private List<LendTrialResp> computeWithInterestFree(List<LendTrialResp> lendTrialList, Boolean couponAdjustWarrantyFee) {
        return lendTrialList.stream().peek(lendTrialResp -> lendTrialResp.setFee(0)).collect(Collectors.toList());
    }

    // 利息直减券；目前只减手续费，不减保费
    private List<LendTrialResp> computeWithInterestOff(final Coupon coupon, List<LendTrialResp> lendTrialList, Boolean couponAdjustWarrantyFee) {
        return lendTrialList.stream().map(lendTrialResp -> {
            int interest;
            final int fenValue = coupon.fenValue();
            if (lendTrialResp.getStage() != lendTrialList.size()) {
                int tmpFee = lendTrialResp.getFee() - roundingUp(fenValue, lendTrialList.size());
                interest = tmpFee > 0 ? tmpFee : 0;
            }else{
                int minusValue = fenValue - roundingUp(fenValue, lendTrialList.size()) * (lendTrialList.size() - 1);
                int tmpFee = lendTrialResp.getFee() - minusValue;
                interest = tmpFee > 0 ? tmpFee : 0;
            }
            lendTrialResp.setFee(interest);
            return lendTrialResp;
        }).collect(Collectors.toList());
    }

    private List<LendTrialResp> computeWishVoucher(final Coupon coupon, List<LendTrialResp> lendTrialList, Boolean couponAdjustWarrantyFee) {
        return lendTrialList.stream().peek(lendTrialResp -> {
            int interest;
            if (BooleanUtils.toBoolean(couponAdjustWarrantyFee)) {
                if (lendTrialResp.getStage() == 1) {
                    int tmpInterest = lendTrialResp.getWarrantyFee() - coupon.fenValue();
                    interest = tmpInterest > 0 ? tmpInterest : 0;
                    lendTrialResp.setWarrantyFee(interest);
                }
            } else {
                if (lendTrialResp.getStage() == 1) {
                    int tmpInterest = lendTrialResp.getFee() - coupon.fenValue();
                    interest = tmpInterest > 0 ? tmpInterest : 0;
                    lendTrialResp.setFee(interest);
                }
            }
        }).collect(Collectors.toList());
    }

    //四舍五入 取整
    private int roundingUp(double dividends, double divisor){
        return Integer.parseInt(new DecimalFormat("0").format(dividends / divisor ));
    }

    /**
     * 大地保险试算
     * @param lendTrialList
     * @param lendTrialReq
     * @return
     */
    private List<LendTrialResp> interestDeductLendTrialCCICBANK(List<LendTrialResp> lendTrialList, LendTrialReq lendTrialReq){
        // 获取优惠券可调减成分
        List<ComponentsEnum> couponComponents = lendTrialReq.getAllowCouponComponents();
        // 为空，默认调所有
        if(CollectionUtils.isEmpty(couponComponents)){
            couponComponents = getComponents();
        }
        // 针对大地处理特殊逻辑
        if (lendTrialReq.getBankStageOrderBo() != null) {
            // 放款confirm场景
            LendTrialReq virtualReq = new LendTrialReq();
            BeanCopyUtil.copy(lendTrialReq, virtualReq);
            virtualReq.setBankStageOrderBo(null);
            // 根据用户定价重算原始计划
            List<LendTrialResp> trialResp = reCalcLendTrialResp(virtualReq); // 反推IRR
            BigDecimal actualIRR = getActualIRR(lendTrialList);
            Map<Integer, LendTrialResp> trialMap = trialResp.stream().collect(Collectors.toMap(LendTrialResp::getStage, Function.identity()));
            return calcNewRespOriginFee(trialMap, lendTrialList, actualIRR, couponComponents);
        } else {
            return getLendTrialResps(lendTrialList, lendTrialReq);
        }
    }

    private List<LendTrialResp> interestDeductLendTrial(List<LendTrialResp> lendTrialList, LendTrialReq lendTrialReq){
        // 获取优惠券可调减成分
        List<ComponentsEnum> couponComponents = lendTrialReq.getAllowCouponComponents();
        // 为空，默认调所有
        if(CollectionUtils.isEmpty(couponComponents)){
            couponComponents = getComponents();
        }

        // 无保费回灌资方，直接以资金方为准
        if(CalculationMethodEnum.SYNC_WITH_BANK.toString().equals(lendTrialReq.getTypes())){
            // TODO 回灌目前只有手续费，此处只取分期总和，所以用等额本息或等本等费都可以，此处暂用等额本息
            List<LendTrialResp> trialResp = equalPrincipalAndFeeService.getLendTrialList(lendTrialReq);
            // 反推IRR
            BigDecimal actualIRR = getActualIRR(lendTrialList);
            Map<Integer, LendTrialResp> trialMap = trialResp.stream().collect(Collectors.toMap(LendTrialResp::getStage, Function.identity()));
            return calcNewRespOriginFee(trialMap, lendTrialList, actualIRR, couponComponents);
        }

        return getLendTrialResps(lendTrialList, lendTrialReq);
    }

    private List<LendTrialResp> getLendTrialResps(List<LendTrialResp> lendTrialList, LendTrialReq lendTrialReq) {
        List<ComponentsEnum> couponComponents = lendTrialReq.getAllowCouponComponents();
        // 为空，默认调所有
        if(CollectionUtils.isEmpty(couponComponents)){
            couponComponents = getComponents();
        }
        List<LendTrialResp> couponResp = Lists.newArrayList();
        Map<Integer, LendTrialResp> trialRespMap = lendTrialList.stream().collect(Collectors.toMap(LendTrialResp::getStage, Function.identity()));
        Coupon coupon = lendTrialReq.getCoupon();
        CouponUseConditions couponUseCondition = getCouponUseConditions(coupon);
        // 固定利率券
        if(CouponTypeEnum.FIXED_RATE_COUPON.equals(coupon.getCouponTypeEnum())){
            BigDecimal fixedRate = getFixRate(couponUseCondition);
            BigDecimal realFixedRate = getNewAnnualFeeRateForCoupon(lendTrialReq, fixedRate);
            couponResp = getLendTrialResps(lendTrialReq, realFixedRate);
        }else if(CouponTypeEnum.INTEREST_DISCOUNT_COUPON.equals(coupon.getCouponTypeEnum())){
            // 利息抵扣券
            // 优惠券最大优惠金额
            BigDecimal newAnnualFeeRate = getNewAnnualFeeRate(lendTrialReq, couponUseCondition);
            BigDecimal realAnnualFeeRate = getNewAnnualFeeRateForCoupon(lendTrialReq, newAnnualFeeRate);
            couponResp = getLendTrialResps(lendTrialReq, realAnnualFeeRate);

            int maxDeductAmount = getDeductMaxAmout(couponUseCondition);
            // 获取减免总额
            int deductAmount = getDeductAmount(lendTrialList, couponResp);
            if(deductAmount > maxDeductAmount){
                // 获取IRR，获取分期计划，重算减免金额
                BigDecimal newIrr = getNewIrr(lendTrialList, maxDeductAmount);
                BigDecimal realNewIrr = getNewAnnualFeeRateForCoupon(lendTrialReq, newIrr);
                // 根据新的IRR计算分期计划
                couponResp = getLendTrialResps(lendTrialReq, realNewIrr);
                // 【大地资方由于全部回灌，不处理尾差】
                if (!StringUtils.equals(BankEnum.CCICBANK.name(), lendTrialReq.getBank())) {
                    // 若减免金额大于优惠券最大金额，则给新生成分期最后一期重新赋值
                    handleForMoreThanCouponAmount(lendTrialList, couponComponents, couponResp, maxDeductAmount);
                }
            }
        }
        return calcNewRespOriginFee(trialRespMap, couponResp, lendTrialReq.getAnnualFeeRate(),couponComponents);
    }

    private List<LendTrialResp> reCalcLendTrialResp(LendTrialReq lendTrialReq) {
        return calculationMethodFactory.getLendTrialList(CalculationMethodEnum.valueOf(lendTrialReq.getTypes()),lendTrialReq);
    }

    /**
     * 若减免金额大于优惠券最大金额，则给新生成分期最后一期重新赋值
     */
    private void handleForMoreThanCouponAmount(List<LendTrialResp> lendTrialList, List<ComponentsEnum> couponCompositions, List<LendTrialResp> couponResp, int maxDeductAmount) {
        int finalDeductAmount = getDeductAmount(lendTrialList, couponResp);
        if(finalDeductAmount != maxDeductAmount){
            int lastStageNo = couponResp.size();
            couponResp.forEach(item -> {
                if(item.getStage() != lastStageNo){
                    return;
                }
                if(couponCompositions.size() == 1 && couponCompositions.contains(ComponentsEnum.WARRANTY_FEE)){
                    CjjClientPreconditions.checkNotNull(item.getWarrantyFee(), "配置异常");
                    item.setWarrantyFee(item.getWarrantyFee() + finalDeductAmount - maxDeductAmount);
                }else if(couponCompositions.size() == 1 && couponCompositions.contains(ComponentsEnum.FEE)){
                    item.setFee(item.getFee() + finalDeductAmount - maxDeductAmount);
                }else {
                    if(ObjectUtils.defaultIfNull(item.getWarrantyFee(), 0) > 0){
                        item.setWarrantyFee(item.getWarrantyFee() + finalDeductAmount - maxDeductAmount);
                    }else {
                        item.setFee(item.getFee() + finalDeductAmount - maxDeductAmount);
                    }
                }
            });
        }
    }

    private BigDecimal getActualIRR(List<LendTrialResp> couponResp) {
        Integer totalPrincipal = couponResp.stream().mapToInt(LendTrialResp :: getPrincipal).sum();
        List<Integer> stagePlanAmountList = couponResp.stream().map(LendTrialResp::getTotalAmt).collect(Collectors.toList());
        return FunctionTools.calcIRR(totalPrincipal, stagePlanAmountList).setScale(4, RoundingMode.HALF_UP);
    }

    private List<ComponentsEnum> getComponents() {
        List<ComponentsEnum> couponAdjustComp = Lists.newArrayList();
        couponAdjustComp.add(ComponentsEnum.WARRANTY_FEE);
        couponAdjustComp.add(ComponentsEnum.FEE);
        return couponAdjustComp;
    }

    private List<LendTrialResp> getLendTrialResps(LendTrialReq lendTrialReq, BigDecimal realFixedRate) {
        setNewRate(lendTrialReq,realFixedRate);
        CalculationMethodEnum calcMethod = getNewCalculationMethod(lendTrialReq);
        if(calcMethod == CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE){
            lendTrialReq.setRate(ImmutableMap.of(RateType.YearRate, lendTrialReq.getAnnualFeeRate()));
        }
        CalculationMethod calculationMethod = calculationMethodFactory.getCalculationMethod(calcMethod);
        return  calculationMethod.getLendTrialList(lendTrialReq);
    }

    /**
     * 获取计息方式
     */
    private CalculationMethodEnum getNewCalculationMethod(LendTrialReq lendTrialReq) {
        if(lendTrialReq.getCapitalIRR() != null && lendTrialReq.getAnnualFeeRate().compareTo(lendTrialReq.getCapitalIRR()) <= 0
                && (lendTrialReq.getTypes().equals(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_AND_WARRANTY_FEE.toString()))){
            return  CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE;
        }
        return CalculationMethodEnum.valueOf(lendTrialReq.getTypes());
    }

    private BigDecimal getNewAnnualFeeRateForCoupon(LendTrialReq lendTrialReq, BigDecimal newAnnualFeeRate) {

        if(lendTrialReq.getCapitalIRR() != null && newAnnualFeeRate.compareTo(lendTrialReq.getCapitalIRR()) <= 0){
            // 靠档
            newAnnualFeeRate = getAdjustAnnualFeeRate(lendTrialReq, newAnnualFeeRate);
        }
        return newAnnualFeeRate;
    }

    private BigDecimal getNewAnnualFeeRate(LendTrialReq lendTrialReq, CouponUseConditions couponUseCondition) {
        BigDecimal discount = getDiscount(couponUseCondition);
        BigDecimalBuilder originFeeRate = new BigDecimalBuilder(lendTrialReq.getAnnualFeeRate());
        return originFeeRate.multiply(discount).valueof();
    }

    public static void main(String[] args) {
        CouponUseConditions couponUseCondition = JSONObject.parseObject("{\\\"minLoan\\\":3000,\\\"maxLoan\\\":100000,\\\"minStages\\\":12,\\\"maxStages\\\":12,\\\"redeemAmtMaxLimit\\\":\\\"30\\\",\\\"discountRatio\\\":\\\"30%\\\",\\\"applyToBizTypes\\\":[\\\"BALANCE_TRANSFER\\\"]}", CouponUseConditions.class);
        BigDecimal discount = getDiscount(couponUseCondition);
        System.out.println(discount);
    }

    private BigDecimal getAdjustAnnualFeeRate(LendTrialReq lendTrialReq, BigDecimal newIrr) {
        List<BigDecimal> multiAnnualFeeRate = lendTrialReq.getMultiAnnualFeeRate();
        if(CollectionUtils.isNotEmpty(multiAnnualFeeRate)){
            for (BigDecimal right : multiAnnualFeeRate) {
                if (newIrr.compareTo(right) <= 0) {
                    //  do adjust 向上调整
                    return right;
                }
            }
        }
        return lendTrialReq.getCapitalIRR();
    }

    private BigDecimal getNewIrr(List<LendTrialResp> lendTrialList, int maxDeductAmount) {
        int totalPrincipal = lendTrialList.stream().mapToInt(LendTrialResp::getPrincipal).sum();
        List<Integer> calcIRRIncome = buildCalcIRRParam(lendTrialList, maxDeductAmount);
        // 计算IRR
        return FunctionTools.calcIRR(totalPrincipal, calcIRRIncome);
    }


    private BigDecimal getFixRate(CouponUseConditions couponUseCondition) {
        String fixedRateStr = couponUseCondition.getFixedRate();
        CjjClientPreconditions.checkArgument(StringUtils.isNotBlank(fixedRateStr),"优惠券信息错误");
        BigDecimalBuilder fixedRateBuilder = new BigDecimalBuilder(new BigDecimal(fixedRateStr.substring(0, fixedRateStr.length() - 1)));
        return fixedRateBuilder.divide(100).valueof();
    }

    private CouponUseConditions getCouponUseConditions(Coupon coupon) {
        String useCoditions = coupon.getUseConditions();
        if(useCoditions == null ){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "优惠券信息错误!");
        }

        List<CouponUseConditions> couponUseConditions = JSON.parseArray(useCoditions, CouponUseConditions.class);
        if(CollectionUtils.isEmpty(couponUseConditions) || couponUseConditions.get(0) == null){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "优惠券信息错误!");
        }

        return couponUseConditions.get(0);
    }

    private List<LendTrialResp> calcNewRespOriginFee(Map<Integer, LendTrialResp> originResp, List<LendTrialResp> couponResp, BigDecimal annualFeeRate, List<ComponentsEnum> couponCompositions) {
        // 计算减免金额，赋值到最终resp上
        couponResp.forEach(resp -> {
            if(couponCompositions.size() == 1 && couponCompositions.contains(ComponentsEnum.WARRANTY_FEE)){
                resp.setOriginalWarrantyFee(originResp.get(resp.getStage()).getOriginalWarrantyFee());
            }else if(couponCompositions.size() == 1 && couponCompositions.contains(ComponentsEnum.FEE)){
                // 实现有问题，所有场景不应进入该分支
                log.warn("折扣券计算分支异常，r_i:", ParameterThreadLocal.getRequestId());
                resp.setOriginalFee(originResp.get(resp.getStage()).getOriginalFee());
            }else{
                resp.setOriginalWarrantyFee(originResp.get(resp.getStage()).getOriginalWarrantyFee());
                resp.setOriginalFee(originResp.get(resp.getStage()).getOriginalFee() +
                        originResp.get(resp.getStage()).getPrincipal() - resp.getPrincipal());
            }
            resp.setCalculationIRR(annualFeeRate);
        });
        return couponResp;
    }

    private static int getDeductMaxAmout(CouponUseConditions couponUseCondition) {
        String deductMaxAmoutStr = couponUseCondition.getRedeemAmtMaxLimit();
        BigDecimalBuilder deductMaxAmoutBuilder = new BigDecimalBuilder(new BigDecimal(deductMaxAmoutStr));
        return deductMaxAmoutBuilder.multiply(100).intValue();
    }

    private static BigDecimal getDiscount(CouponUseConditions couponUseCondition) {
        String discountStr = couponUseCondition.getDiscountRatio();
        BigDecimalBuilder discountBuilder = new BigDecimalBuilder(new BigDecimal(discountStr.substring(0, discountStr.length() - 1)));
        BigDecimal discount =  discountBuilder.divide(100).valueof();
        BigDecimalBuilder one = new BigDecimalBuilder(new BigDecimal(1));
        return one.subtract(discount).valueof();
    }


    private void setNewRate(LendTrialReq lendTrialReq, BigDecimal fixedRate){
        if(CalculationMethodEnum.SYNC_WITH_BANK_AND_WARRANTY_FEE.toString().equals(lendTrialReq.getTypes())
                && fixedRate.compareTo(lendTrialReq.getCapitalIRR()) < 0){
            lendTrialReq.setAnnualFeeRate(lendTrialReq.getCapitalIRR());
        }else{
            lendTrialReq.setAnnualFeeRate(fixedRate);
        }
        if(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_EQUAL_FEE.toString().equals(lendTrialReq.getTypes())){
            BigDecimal rate = FunctionTools.calcMonthFeeRate(lendTrialReq.getAnnualFeeRate(), lendTrialReq.getTotalStage(), lendTrialReq.getPrincipal());
            lendTrialReq.setRate(ImmutableMap.of(RateType.MonthRate, rate));
        }else if(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE.toString().equals(lendTrialReq.getTypes())){
            Map<RateType, BigDecimal> rate = ImmutableMap.of(RateType.YearRate, lendTrialReq.getAnnualFeeRate());
            lendTrialReq.setRate(rate);
        }else if(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_AND_WARRANTY_FEE.toString().equals(lendTrialReq.getTypes())
                    || CalculationMethodEnum.SYNC_WITH_BANK_AND_WARRANTY_FEE.toString().equals(lendTrialReq.getTypes())){
            Map<RateType, BigDecimal> rate = ImmutableMap.of(RateType.YearRate, lendTrialReq.getCapitalIRR());
            lendTrialReq.setRate(rate);
        }
    }

    private int getDeductAmount(List<LendTrialResp> originalLendTrialResp, List<LendTrialResp> interestDeductTrialResp) {
        int originTotalAmount = originalLendTrialResp.stream().mapToInt(LendTrialResp::getTotalAmt).sum();
        int currentTotalAmount = interestDeductTrialResp.stream().mapToInt(LendTrialResp::getTotalAmt).sum();
        // 减免金额
        return originTotalAmount - currentTotalAmount;
    }

    private List<Integer> buildCalcIRRParam(List<LendTrialResp> lendTrialList, int diffAmount) {
        // 获取期数
        int totalStage = lendTrialList.size();
        List<Integer> valuesList = Lists.newArrayList();
        // 获取临时分期计划，用户计算新的IRR
        Integer addAmount = diffAmount / totalStage;
        Integer lastAddAmount = diffAmount - (addAmount * (totalStage - 1));
        List<LendTrialResp> soredResp = lendTrialList.stream().sorted(Comparator.comparing(LendTrialResp::getStage)).collect(Collectors.toList());
        soredResp.forEach(item -> {
            if(item.getStage() == lendTrialList.size()){
                valuesList.add(item.getTotalAmt() - lastAddAmount);
            }else {
                valuesList.add(item.getTotalAmt() - addAmount);
            }
        });
        return valuesList;
    }

    public void dealFirstPlanWarranty(Date originalLendDate, LendTrialReq lendTrialReq, List<LendTrialResp> originalLendTrialResp) {
        //原始分期计划第一期
        LendTrialResp originalFirstPlan = originalLendTrialResp.stream()
                .filter(lendTrialResp -> lendTrialResp.getStage() == 1)
                .collect(Collectors.toList())
                .get(0);

        BigDecimal annualFeeRate = lendTrialReq.getAnnualFeeRate();
        for (LendTrialResp lendTrialResp : originalLendTrialResp) {
            if(lendTrialResp.getCalculationIRR() != null) {
                annualFeeRate = lendTrialResp.getCalculationIRR();
                break;
            }
        }

        //按客户年化生成等额本息分期计划
        Map<RateType, BigDecimal> rateMap = Maps.newHashMap();
        rateMap.put(RateType.MonthRate, RateType.YearRate.toMonthRate(annualFeeRate));
        LendTrialReq req = LendTrialReq.builder()
                .annualFeeRate(annualFeeRate)
                .principal(lendTrialReq.getPrincipal())
                .totalStage(lendTrialReq.getTotalStage())
                .rate(rateMap)
                .build();
        List<LendTrialResp> respList = equalPrincipalAndFeeService.getLendTrialList(req);

        int calcInterestDays = DateUtil.getDaysBetween(new DateTime(originalLendDate).withTimeAtStartOfDay().toDate(), new DateTime(originalFirstPlan.getRepayDay()).withTimeAtStartOfDay().toDate());
        //按日计息利息
        int firstPlanInterest = FunctionTools.calcDaysAmount(lendTrialReq.getPrincipal()
                , annualFeeRate, calcInterestDays);

        //新分期计划第一期
        LendTrialResp newFirstPlan = respList.stream()
                .filter(lendTrialResp -> lendTrialResp.getStage() == 1)
                .collect(Collectors.toList())
                .get(0);

        newFirstPlan.setFee(firstPlanInterest);

        int warrantyFee = newFirstPlan.getPrincipal() + newFirstPlan.getFee()
                - originalFirstPlan.getPrincipal() - originalFirstPlan.getFee();

        int warrantyFeeReduce = originalFirstPlan.getWarrantyFee() - warrantyFee;

        originalFirstPlan.setWarrantyFee(warrantyFee);
        originalFirstPlan.setOriginalWarrantyFee(originalFirstPlan.getOriginalWarrantyFee() - warrantyFeeReduce);
    }

}


