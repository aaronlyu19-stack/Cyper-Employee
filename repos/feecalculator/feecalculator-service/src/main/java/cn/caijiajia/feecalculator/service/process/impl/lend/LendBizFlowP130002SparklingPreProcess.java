package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.sparkling.constant.SparklingFact;
import cn.caijiajia.feecalculator.common.sparkling.input.lend.*;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.configs.AccountingConfigBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import cn.caijiajia.feecalculator.service.v2.adjust.AdjustOneInterestService;
import cn.caijiajia.feecalculator.service.v2.coupon.CouponServiceV2;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.feecalculator.service.v2.coupon.impl.FreeCouponServiceImpl;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.constant.lendrule.RechargeTypeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayPlanConfig;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.RepayMethod;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * sparkling参数预处理
 */
@Slf4j
@Component("LendBizFlowP130002")
public class LendBizFlowP130002SparklingPreProcess extends AbstractLendBizFlowService {

    @Autowired
    private AdjustOneInterestService adjustOneInterestService;
    @Autowired
    private FreeCouponServiceImpl freeCouponService;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> context) {
        LoanTrialBo loanTrialBo = context.getRequestParam().getLoanTrialBo();

        Lend lend = new Lend();
        BeanCopyUtil.copy(loanTrialBo, lend);
        //构建产品配置
        buildProductConfigs(lend, loanTrialBo);
        //构建资方配置
        buildFundConfigs(lend, loanTrialBo);
        //构建账户配置
        buildAccountConfigs(lend, loanTrialBo.getAccountConfig());
        //构建回灌数据
        buildBankStagePlans(lend, loanTrialBo.getBankStagePlans());
        //构建优惠券
        buildCoupon(lend, loanTrialBo);

        context.getRequestParam().setSparklingStartTime(new Date());
        lend.setBizSerial(context.getBizSerial());
        LogUtil.log(log, configs.getLogFlag().getLendSparkingIn(), "lendSparkingIn",
                LogUtil.buildSparkingIn(SparklingFact.LEND_FACT, lend));

        context.addFact(SparklingFact.LEND_FACT, lend);
        context.addFact("uid", loanTrialBo.getUid());
        return createSuccessProcessResult();
    }

    /**
     * 构建优惠券
     * @param lend
     * @param loanTrialBo
     */
    private void buildCoupon(Lend lend, LoanTrialBo loanTrialBo) {
        Coupon coupon = loanTrialBo.getCoupon();
        if (Objects.isNull(coupon)) {
            return;
        }
        List<BalanceComponentEnum> balanceComponentEnums = getBalanceComponentEnums(loanTrialBo);

        UseConditions useConditions = null;
        if (Objects.nonNull(coupon.getUseConditions())) {
            CouponUseConditions couponUseCondition = LendCouponService.transferUserConditions(coupon.getUseConditions());

            // 折扣比例
            BigDecimal discount = getDiscount(coupon.getCouponTypeEnum(), couponUseCondition);
            // 优惠利率下限
            BigDecimal discountRatioLimitValue = FunctionTools.divide100(isYhqFeeRate(coupon.getCouponTypeEnum()) ?
                    couponUseCondition.getFeerateDiscountLimit() : couponUseCondition.getDiscountRatioLimitValue());
            // 优惠券指定利率
            BigDecimal fixedRate = getFixdRate(coupon.getCouponTypeEnum(), couponUseCondition);

            BigDecimal redeemAmtMaxLimit = null;
            if (StringUtils.isNotBlank(couponUseCondition.getRedeemAmtMaxLimit())) {
                String deductMaxAmountStr = couponUseCondition.getRedeemAmtMaxLimit();
                if (StringUtils.isNumeric(deductMaxAmountStr)) {
                    BigDecimalBuilder deductMaxAmountBuilder = new BigDecimalBuilder(new BigDecimal(deductMaxAmountStr));
                    redeemAmtMaxLimit = deductMaxAmountBuilder.multiply(FunctionTools.ONE_HUNDRED.intValue()).valueof();
                }
            }


            useConditions = UseConditions.builder()
                    .offerType(Objects.nonNull(couponUseCondition.getOfferType()) ? couponUseCondition.getOfferType().name() : null)
                    .offerPeriodsType(Objects.nonNull(couponUseCondition.getOfferPeriodsType()) ? couponUseCondition.getOfferPeriodsType().name() : null)
                    .offerPeriods(couponUseCondition.getOfferPeriods())
                    .discountRatioLimitValue(discountRatioLimitValue)
                    .redeemLimitAmt(FunctionTools.yuanToFen(couponUseCondition.getRedeemLimitAmt()))
                    .discountRatioValue(discount)
                    .redeemAmtMaxLimit(redeemAmtMaxLimit)
                    .fenToYuanValue(couponUseCondition.getFenToYuanValue())
                    .freeDays(couponUseCondition.getFreeDays())
                    .fixedRate(fixedRate)
                    .redeemType(couponUseCondition.getRedeemType())
                    .rebate(couponUseCondition.getRebate())
                    .effectiveComponentList(CollectionUtils.isNotEmpty(balanceComponentEnums) ?
                            balanceComponentEnums.stream().map(Enum::name).collect(Collectors.toList()) : Lists.newLinkedList())
                    .build();

            // SettleConfigs补充
            if (CouponTypeEnum.INTEREST_FREE_NEW == coupon.getCouponTypeEnum()) {
                int freeDays = freeCouponService.getFreeDays(coupon);
                freeCouponService.setFreeFeeConfigs(loanTrialBo, freeDays, balanceComponentEnums);
            }
        }


        lend.setCoupon(cn.caijiajia.feecalculator.common.sparkling.input.lend.Coupon.builder()
                .couponType(Objects.nonNull(coupon.getCouponTypeEnum()) ? coupon.getCouponTypeEnum().name() : null)
                .value(coupon.getValue())
                .useConditions(useConditions)
                .build());
    }

    private BigDecimal getFixdRate(CouponTypeEnum couponTypeEnum, CouponUseConditions couponUseCondition) {
        BigDecimal fixedRate = null;
        if (isYhqFeeRate(couponTypeEnum)) {
            fixedRate = FunctionTools.divide100(couponUseCondition.getFixedFeerate());
        }
        if (StringUtils.isNotBlank(couponUseCondition.getFixedRate())) {
            String fixedRateStr = couponUseCondition.getFixedRate();
            BigDecimalBuilder fixedRateBuilder = new BigDecimalBuilder(new BigDecimal(fixedRateStr.substring(0, fixedRateStr.length() - 1)));
            fixedRate = fixedRateBuilder.divide(100).valueof();
        }
        return fixedRate;
    }

    private static List<BalanceComponentEnum> getBalanceComponentEnums(LoanTrialBo loanTrialBo) {
        Coupon coupon = loanTrialBo.getCoupon();
        LendRule lendRule = loanTrialBo.getLendRule();
        // 新息费券无需配置优惠成分
        if (CouponTypeEnum.YHQ_INTEREST == coupon.getCouponTypeEnum() || isYhqFeeRate(coupon.getCouponTypeEnum())) {
            return Lists.newArrayList();
        }
        List<BalanceComponentEnum> balanceComponentEnums;
        if (lendRule != null  && CouponTypeEnum.TRADE_FULL_MINUS != coupon.getCouponTypeEnum()) {
            balanceComponentEnums = LendCouponService.getBalanceComponentEnums(coupon, lendRule);
            if (CollectionUtils.isEmpty(balanceComponentEnums)) {
                String ext = String.format("couponType:%s", coupon.getCouponTypeEnum().name());
                LogMonitorUtils.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_COUPON, ext, loanTrialBo);
                return Lists.newArrayList();
            }
        } else {
            balanceComponentEnums = CouponServiceV2.DEFAULT_COUPON_EFFECTIVE_BALANCE;
        }
        return balanceComponentEnums;
    }

    /**
     * 优惠比例
     * @param couponTypeEnum
     * @param couponUseCondition
     * @return 如75折，则返回0.25
     */
    private BigDecimal getDiscount(CouponTypeEnum couponTypeEnum, CouponUseConditions couponUseCondition) {
        BigDecimal discount = null;
        // 新息费券，75表示75折，优惠25%
        if (CouponTypeEnum.YHQ_INTEREST == couponTypeEnum && couponUseCondition.getInterestDiscount() != null) {
            discount = BigDecimal.ONE.subtract(FunctionTools.divide100(couponUseCondition.getInterestDiscount()));
        }else if(isYhqFeeRate(couponTypeEnum)){
            // 新息费利率券，75表示75折，优惠25%
            if (couponUseCondition.getFeerateDiscount() != null) {
                discount = BigDecimal.ONE.subtract(FunctionTools.divide100(couponUseCondition.getFeerateDiscount()));
            }

        } else {
            // 其他券，75表示25折，优惠75%
            if (StringUtils.isNotBlank(couponUseCondition.getDiscountRatio())) {
                String discountStr = couponUseCondition.getDiscountRatio();
                BigDecimalBuilder discountBuilder = new BigDecimalBuilder(new BigDecimal(discountStr.substring(0, discountStr.length() - 1)));
                discount = discountBuilder.divide(FunctionTools.ONE_HUNDRED.intValue()).valueof();
            }
        }
        return discount;
    }

    /**
     * 新息费利率券
     * @param couponTypeEnum
     * @return
     */
    private static boolean isYhqFeeRate(CouponTypeEnum couponTypeEnum) {
        return CouponTypeEnum.YHQ_FEERATE == couponTypeEnum;
    }

    /**
     * 构建回灌数据
     *
     * @param lend
     * @param bankStagePlans
     */
    private void buildBankStagePlans(Lend lend, List<BankStagePlan> bankStagePlans) {
        if (CollectionUtils.isNotEmpty(bankStagePlans)) {
            lend.setBankStagePlans(bankStagePlans.stream()
                    .map(e -> {
                        BankStagePlans bankStagePlan = new BankStagePlans();
                        BeanCopyUtil.copy(e, bankStagePlan);
                        return bankStagePlan;
                    }).collect(Collectors.toList()));
        }
    }

    /**
     * 构建账户配置
     *
     * @param lend
     * @param accountConfig
     */
    private void buildAccountConfigs(Lend lend, AccountConfig accountConfig) {
        if (Objects.nonNull(accountConfig)) {
            lend.setAccountConfigs(AccountConfigs.builder()
                    .outAccountDay(accountConfig.getOutAccountDay())
                    .repayDay(accountConfig.getRepayDay())
                    .build());
        }
    }

    /**
     * 构建资方配置
     *
     * @param lend
     * @param loanTrialBo
     */
    private void buildFundConfigs(Lend lend, LoanTrialBo loanTrialBo) {
        LendRule lendRule = loanTrialBo.getLendRule();
        if (Objects.isNull(lendRule)) {
            return;
        }
        RepayPlanConfig repayPlanConfig = lendRule.getRepayPlanConfig();

        //减一日息相关配置
        AccountingProcess.CustomerInterestConfig customerInterest = adjustOneInterestService.getReduceConfig(loanTrialBo.getAccountingProcess(), loanTrialBo.getCalcAnnualFeeRate());
        CustomerInterestConfig customerInterestConfig = null;
        if (Objects.nonNull(customerInterest) && BooleanUtils.isTrue(customerInterest.getFirstStageAdjust())) {
            customerInterestConfig = CustomerInterestConfig.builder()
                    .interestRateRangeMin(customerInterest.getInterestRateRangeMin().doubleValue())
                    .interestRateRangeMax(customerInterest.getInterestRateRangeMax().doubleValue())
                    .adjustIngredientPart(customerInterest.getAdjustIngredientPart())
                    .firstStageAdjust(BooleanUtils.isTrue(customerInterest.getFirstStageAdjust()))
                    .build();
        }

        //月末放款调整配置
        RepayDaySetOfMonthEndConfig repayDaySetOfMonthEndConfig = null;
        if (Objects.nonNull(loanTrialBo.getAccountingProcess()) &&
                Objects.nonNull(loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd())) {
            List<Integer> loanDay = loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd().getLoanDay();
            repayDaySetOfMonthEndConfig = RepayDaySetOfMonthEndConfig.builder()
                    .type(Objects.nonNull(loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd().getType()) ?
                            loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd().getType().name() : null)
                    .repayDay(loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd().getRepayDay())
                    .loanDay(CollectionUtils.isNotEmpty(loanDay) ? loanDay.stream()
                            .map(Object::toString).collect(Collectors.toList()) : Lists.newArrayList())
                    .build();
        }

        lend.setFundConfigs(FundConfigs.builder()
                .capitalIRR(loanTrialBo.getCapitalIRR())
                .rechargeType(Objects.nonNull(repayPlanConfig) && Objects.nonNull(repayPlanConfig.getRechargeType()) ?
                        repayPlanConfig.getRechargeType().name() : RechargeTypeEnum.NO_RECHARGE.name())
                .containWarrantyFee(Objects.nonNull(repayPlanConfig) && BooleanUtils.isTrue(repayPlanConfig.getContainWarrantyFee()))
                .capitalLendTrial(BooleanUtils.isTrue(lendRule.getCapitalLendTrial()))
                .repayDayRelationToGuest(Objects.nonNull(repayPlanConfig) && Objects.nonNull(repayPlanConfig.getRepayDayRelationToGuest()) ?
                        repayPlanConfig.getRepayDayRelationToGuest().name() : null)
                .customerInterestConfig(customerInterestConfig)
                .repayDaySetOfMonthEndConfig(repayDaySetOfMonthEndConfig)
                .assetRepayChannel(loanTrialBo.getAssetRepayChannel())
                .maxRate(lendRule.getMaxRate() != null ? FunctionTools.divide100(lendRule.getMaxRate()) : null)
                .rateCaliber(lendRule.getRateCaliber())
                .build()
        );
        AccountingConfigBo accountingConfigBo = loanTrialBo.getAccountingConfigBo();
        if (accountingConfigBo != null && accountingConfigBo.isAmcFeeMode()) {
            if (!CalcPlanService.existWarrantyFee(lendRule)) {
                // 不存在保费时，将AMC模式转换为单保费模式进行计算
                lend.getFundConfigs().setCapitalIRR(accountingConfigBo.getAmcFeePointCut());
                lend.getFundConfigs().setContainWarrantyFee(true);
            }
        }
    }

    /**
     * 构建产品参数
     *
     * @param lend
     * @param loanTrialBo
     */
    private void buildProductConfigs(Lend lend, LoanTrialBo loanTrialBo) {
        Product product = loanTrialBo.getProduct();
        ProductSub productSub = loanTrialBo.getProductSub();

        RepayMethod productSubRepayMethod = productSub.getRepayMethod();
        // 周期类型
        CycleType cycleType = product.getCycleTypeMap().get(productSubRepayMethod);
        // 等额本息
        String repayMethod = productSubRepayMethod == RepayMethod.AI && cycleType == CycleType.A ? "AI_BY_DAY" : productSubRepayMethod.name();
        // 周期间隔天数
        Integer cycleIntervalDays = getCycleIntervalDays(loanTrialBo.getLendDate(), cycleType, productSub.getCycleIntervalValue());
        // 免息周期
        List<Integer> freeFeeStages = getFreeStages(loanTrialBo.getTotalStage(), productSub);

        lend.setProductConfigs(
                ProductConfigs.builder()
                        .productGroupType(loanTrialBo.getProductGroup().getProductGroupType().name())
                        .repayFreeIntInd(loanTrialBo.getProductSub().getRepayFreeIntInd().name())
                        .freeFeeStages(freeFeeStages)
                        .repayMethod(repayMethod)
                        .cycleIntervalDays(cycleIntervalDays)
                        .adjustmentRules(Objects.nonNull(loanTrialBo.getProduct().getAdjustmentRules()) ?
                                loanTrialBo.getProduct().getAdjustmentRules().name() : null)
                        .build()
        );
    }

    /**
     * 免息期数范围，默认为全部
     * @param totalStage
     * @param productSub
     * @return
     */
    public List<Integer> getFreeStages(int totalStage, ProductSub productSub) {
        List<Integer> freeFeeStages = Lists.newArrayList();
        for (int i = 1; i <= totalStage; i++) {
            // 前N期免息
            if ("B".equals(productSub.getRepFreePeriodType()) && i <= productSub.getRepFreePeriodValue()) {
                freeFeeStages.add(i);
            }
            // 后N期免息
            if ("A".equals(productSub.getRepFreePeriodType()) && totalStage - i < productSub.getRepFreePeriodValue()) {
                freeFeeStages.add(i);
            }
        }
        return freeFeeStages;
    }

    public Integer getCycleIntervalDays(Date lendDate, CycleType cycleType, Integer cycleIntervalValue) {
        if (cycleType == null || cycleIntervalValue == null) {
            return null;
        }
        Date targetDate = null;
        switch (cycleType) {
            case Y:
                targetDate = new DateTime(lendDate).plusYears(cycleIntervalValue).toDate();
                break;
            case M:
                targetDate = new DateTime(lendDate).plusMonths(cycleIntervalValue).toDate();
                break;
            case D:
                targetDate = new DateTime(lendDate).plusDays(cycleIntervalValue).toDate();
                break;
            case A:
            default:
        }
        return targetDate != null ? Math.abs(DateUtil.getDaysBetween(lendDate, targetDate)) : null;
    }

    @Override
    public String getName() {
        return BizFlowNodeEnum.lendSparklingPreServiceProcess.name();
    }

}
