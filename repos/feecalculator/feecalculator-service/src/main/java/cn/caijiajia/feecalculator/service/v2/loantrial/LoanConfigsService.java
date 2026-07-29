package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.configs.AccountingConfigBo;
import cn.caijiajia.feecalculator.domain.bo.configs.BankExtraConfigs;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.GrayUtilService;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.FundWorkShopService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v2.GrayCalcVersionService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.ProductService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.accountprocess.SettlementAdvanceTypeEnum;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.constant.lendrule.RechargeTypeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayPlanConfig;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.def.OmnibusFeeDetails;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import cn.sunline.cls.param.enums.UpperLimitOfRate;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2020/9/16 21:22
 */
@Service
@Slf4j
public class LoanConfigsService {

    @Autowired
    private FundConfigsService fundConfigsService;
    @Autowired
    private ProductConfigService productConfigService;
    @Autowired
    private ProductService productService;
    @Autowired
    private GrayCalcVersionService grayCalcVersionService;
    @Autowired
    private Configs configs;
    @Autowired
    private FundWorkShopService fundWorkShopService;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private GrayUtilService grayUtilService;

    public LoanTrialBo buildConfigs(LoanTrialBo loanTrialBo) {
        LoanTrialBo loanTrialBoAndConfigs = new LoanTrialBo();
        BeanUtils.copyProperties(loanTrialBo, loanTrialBoAndConfigs);
        // 读资金配置中心
        LendRule lendRule = getLendRule(loanTrialBoAndConfigs);
        log.info("bank:{},assetId:{},LendRule:{},r_i:{}", loanTrialBoAndConfigs.getBank(), loanTrialBoAndConfigs.getAssetId(), JSONObject.toJSONString(lendRule), ParameterThreadLocal.getRequestId());
        // 车间相关配置
        AccountingConfigBo accountingConfigBo = fundWorkShopService.getAccountingConfig(loanTrialBo.getBank(), loanTrialBo.getAssetId());
        log.info("bank:{},assetId:{},AccountingConfigBo:{},r_i:{}", loanTrialBoAndConfigs.getBank(), loanTrialBoAndConfigs.getAssetId(), JSONObject.toJSONString(accountingConfigBo), ParameterThreadLocal.getRequestId());
        loanTrialBoAndConfigs.setAssetRepayChannel(accountingConfigBo.getPaymentModel());
        AccountingProcess accountingProcess = fundConfigsService.getAccountingProcess(loanTrialBoAndConfigs.getBank(), loanTrialBoAndConfigs.getAssetId());
        log.info("bank:{},assetId:{},AccountingProcess:{}", loanTrialBoAndConfigs.getBank(), loanTrialBoAndConfigs.getAssetId(), JSONObject.toJSONString(accountingProcess));
        BigDecimal capitalIRR = FundCoreService.getConfigsCapitalIRR(lendRule, loanTrialBo.getTotalStage());
        // 小贷核心动态资金成本兼容逻辑
        Map<String, BankExtraConfigs> extraDealByBank = configs.getExtraDealByBank();
        if (capitalIRR != null && extraDealByBank.containsKey(loanTrialBoAndConfigs.getBank())
                && BankExtraConfigs.LowRateDealStrategy.MIN_WITH_RATE.name().equals(extraDealByBank.get(loanTrialBoAndConfigs.getBank()).getLowRateCutLineStrategy())) {
            capitalIRR = loanTrialBo.getAnnualFeeRate().min(capitalIRR);
        }
        if (CalcPlanService.existWarrantyFee(lendRule) && capitalIRR == null) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_WARRANTY_RATE_CONFIG_ERROR, loanTrialBoAndConfigs);
        }
        // 获取靠挡费率
        BigDecimal nearGearsAnnualFeeRate = getNearGearsAnnualFeeRate(loanTrialBoAndConfigs.getAnnualFeeRate(), lendRule, capitalIRR);
        loanTrialBoAndConfigs.setCapitalIRR(capitalIRR);
        loanTrialBoAndConfigs.setCalcAnnualFeeRate(nearGearsAnnualFeeRate);
        // 车间统一配置
        loanTrialBoAndConfigs.setAccountingConfigBo(accountingConfigBo);
        // 放款配置
        loanTrialBoAndConfigs.setLendRule(lendRule);
        // 账务配置
        loanTrialBoAndConfigs.setAccountingProcess(accountingProcess);
        // 读产品工厂
        ProductGroup productGroup = productConfigService.mapProductGroupByCode(loanTrialBoAndConfigs.getProductGroupCd());
        Product product = productConfigService.mapProductByCode(loanTrialBoAndConfigs.getProductCd());
        ProductSub productSub = productConfigService.mapProductSubByCode(loanTrialBoAndConfigs.getProductCd(), loanTrialBoAndConfigs.getProductSubCd());
        loanTrialBoAndConfigs.setProductGroup(productGroup);
        loanTrialBoAndConfigs.setProduct(product);
        loanTrialBoAndConfigs.setProductSub(productSub);

        LoanConfigs loanConfigs = getLoanConfigs(loanTrialBoAndConfigs);
        loanTrialBoAndConfigs.setLoanConfigs(loanConfigs);
        // 重新赋值真实计算费率
        BigDecimal calcAnnualFeeRate = realRate(loanConfigs.getUpperLimitOfRate(), loanTrialBoAndConfigs.getCalcAnnualFeeRate());
        loanTrialBoAndConfigs.setCalcAnnualFeeRate(calcAnnualFeeRate);
        return loanTrialBoAndConfigs;
    }

    private LendRule getLendRule(LoanTrialBo loanTrialBo) {
        // 外部直接传入保费切线，系统按 数禾试算、非回灌、有保费、还款日对日 进行试算
        if (LendTrialSceneEnum.COUPON_TRIAL.name().equals(loanTrialBo.getLendTrialScene())) {
            CjjClientPreconditions.checkNotNull(loanTrialBo.getFundRate());
            LendRule lendRule = new LendRule();
            RepayPlanConfig repayPlanConfig = RepayPlanConfig.builder()
                    .containWarrantyFee(true)
                    .rechargeType(RechargeTypeEnum.NO_RECHARGE)
                    .build();
            lendRule.setRepayPlanConfig(repayPlanConfig);
            lendRule.setRate(FunctionTools.ONE_HUNDRED.multiply(loanTrialBo.getFundRate()));
            return lendRule;
        } else {
            return fundConfigsService.getLendRule(loanTrialBo.getBank(), loanTrialBo.getAssetId(),loanTrialBo.getUid());
        }
    }

    /**
     * 计算综合费率上限
     *
     * @param upperLimitOfRate
     * @param annualFeeRate
     * @return
     */
    private BigDecimal realRate(BigDecimal upperLimitOfRate, BigDecimal annualFeeRate) {
        if (upperLimitOfRate != null) {
            return upperLimitOfRate.min(annualFeeRate);
        } else {
            return annualFeeRate;
        }
    }

    public static BigDecimal getNearGearsAnnualFeeRate(BigDecimal annualFeeRate, LendRule lendRule, BigDecimal capitalIRR) {
        BigDecimal useAnnualFeeRate = annualFeeRate;
        if (capitalIRR != null && annualFeeRate.compareTo(capitalIRR) < 0) {
            useAnnualFeeRate = capitalIRR;
        }
        if (isNearGearsCalFee(lendRule)) {
            List<BigDecimal> nearGearsRate = lendRule.getRepayPlanConfig().getNearGearsRate();
            CjjClientPreconditions.checkArgument(CollectionUtils.isNotEmpty(nearGearsRate));
            nearGearsRate.sort(BigDecimal::compareTo);
            useAnnualFeeRate = adjustAnnualFeeRateIfNecessary(annualFeeRate, nearGearsRate);
        }
        return useAnnualFeeRate;
    }

    private static BigDecimal adjustAnnualFeeRateIfNecessary(BigDecimal annualFeeRate, Collection<BigDecimal> multiAnnualFeeRate) {
        for (BigDecimal right : multiAnnualFeeRate) {
            BigDecimal rate = FunctionTools.divide100(right);
            if (annualFeeRate.compareTo(rate) <= 0) {
                //  do adjust 向上调整
                return rate;
            }
        }
        return annualFeeRate;
    }

    private static boolean isNearGearsCalFee(LendRule lendRule) {
        if (lendRule == null || lendRule.getRepayPlanConfig() == null) {
            return false;
        }
        return BooleanUtils.isTrue(lendRule.getRepayPlanConfig().getNearGearsCalFee());
    }

    public LoanConfigs getLoanConfigs(LoanTrialBo loanTrialBo) {
        CalculatorVersionEnum calculatorVersion = grayCalcVersionService.grayCalc(loanTrialBo.getProductCd(), loanTrialBo.getBank(), loanTrialBo.getUid());
        LoanConfigs loanConfigs;
        switch (calculatorVersion) {
            case IRR_AND_APR:
                loanConfigs = transferLoanConfigs(loanTrialBo);
                break;
            case ALL_IRR:
            default:
                loanConfigs = LoanConfigs.builder().calculatorVersion(calculatorVersion).build();
                break;
        }
        return loanConfigs;
    }


    private LoanConfigs transferLoanConfigs(LoanTrialBo loanTrialBo){
        LoanConfigs loanConfigs = new LoanConfigs();
        loanConfigs.setCalculatorVersion(CalculatorVersionEnum.IRR_AND_APR);
        if (Objects.isNull(loanTrialBo.getLendRule())) {
            return loanConfigs;
        }
        Product product = loanTrialBo.getProduct();

        LendRule lendRule = loanTrialBo.getLendRule();
        AccountingProcess accountingProcess = loanTrialBo.getAccountingProcess();

        BigDecimal lpr = getLpr();

        LendConfigs lendConfigs = buildLendConfigs(loanTrialBo);
        BigDecimal upperLimitOfRate = calcUpperLimitOfRate(lendRule, lendConfigs);
        SettleConfigs settleConfigs = buildSettleConfigs(loanTrialBo.getTotalStage(), loanTrialBo.getProductSubCd(), product, lendRule, accountingProcess, upperLimitOfRate);
        PenaltyConfigs penaltyConfigs = buildPenaltyConfigs(accountingProcess,loanTrialBo.getProductSubCd(), product, upperLimitOfRate);
        loanConfigs.setLendConfigs(lendConfigs);
        loanConfigs.setSettleConfigs(settleConfigs);
        loanConfigs.setPenaltyConfigs(penaltyConfigs);
        loanConfigs.setLpr(lpr);
        loanConfigs.setUpperLimitOfRate(upperLimitOfRate);
        return loanConfigs;
    }

    private BigDecimal calcUpperLimitOfRate(LendRule lendRule, LendConfigs lendConfigs) {
        BigDecimal productLimitIrr = lendConfigs.getProductLimitOfRate();
        if (CalcPlanService.existWarrantyFee(lendRule)) {
            // 有保费
            return productLimitIrr.min(
                    lendConfigs.getWarrantyFeeLimitOfRate().add(lendConfigs.getFundRate())
            );
        } else {
            return productLimitIrr.min(lendConfigs.getFundLimitOfRate());
        }
    }

    private LendConfigs buildLendConfigs(LoanTrialBo loanTrialBo) {
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setFundLimitOfRate(FundCoreService.getHighestIrr(loanTrialBo.getAccountingProcess(),loanTrialBo.getLendDate()));
        lendConfigs.setFundRate(FundCoreService.getConfigsCapitalIRR(loanTrialBo.getLendRule(), loanTrialBo.getTotalStage()));
        // 保费配置
        lendConfigs.setExistWarrantyFee(CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule()));
        lendConfigs.setUseDoubleGuarantee(BooleanUtils.isTrue(loanTrialBo.getLendRule().getUseDoubleGuarantee()));
        BigDecimal doubleGuaranteeFeePointcut = FunctionTools.divide100(loanTrialBo.getLendRule().getDoubleGuaranteeFeePointcut());
        lendConfigs.setDoubleWarrantyPointcut(doubleGuaranteeFeePointcut);

        OmnibusFeeDetails omnibusFeeDetails = productConfigService.retrieveOmnibusFeeDetails(loanTrialBo.getProductCd(),
                loanTrialBo.getProductSubCd(), OmnibusFeeType.ZH);
        BigDecimal configUpLimitOfRate = getConfigUpLimitOfRate(omnibusFeeDetails);
        LoanCalcType loanCalcType = omnibusFeeDetails.getRateCalculationStandard() != null ?
                LoanCalcType.valueOf(omnibusFeeDetails.getRateCalculationStandard().name()) : null;
        BigDecimal upLimitOfRate = getUpLimitOfRate(loanTrialBo.getTotalStage(), omnibusFeeDetails, configUpLimitOfRate, loanCalcType);
        lendConfigs.setProductLimitOfRate(upLimitOfRate);
        lendConfigs.setConfigProductLimitOfRate(configUpLimitOfRate);
        lendConfigs.setRateCalculationStandard(loanCalcType);

        OmnibusFeeDetails warrantyFeeDetails = productConfigService.retrieveOmnibusFeeDetails(loanTrialBo.getProductCd(),
                loanTrialBo.getProductSubCd(), OmnibusFeeType.GFD);
        if (warrantyFeeDetails != null) {
            BigDecimal warrantyFeeLimit = getConfigUpLimitOfRate(warrantyFeeDetails);
            lendConfigs.setWarrantyFeeLimitOfRate(warrantyFeeLimit);
        }
        // AMC赋值
        if (loanTrialBo.getAccountingConfigBo() != null) {
            lendConfigs.setAmcFeeMode(loanTrialBo.getAccountingConfigBo().isAmcFeeMode());
            lendConfigs.setAmcFeePointCut(loanTrialBo.getAccountingConfigBo().getAmcFeePointCut());
        }
        return lendConfigs;
    }

    private BigDecimal getUpLimitOfRate(Integer totalStage, OmnibusFeeDetails omnibusFeeDetails, BigDecimal configUpLimitOfRate, LoanCalcType loanCalcType) {
        BigDecimal upLimitOfRate;
        if (UpperLimitOfRate.U == omnibusFeeDetails.getUpperLimitOfRate()) {
            upLimitOfRate = configUpLimitOfRate;
        } else {
            CjjClientPreconditions.checkNotNull(loanCalcType);
            upLimitOfRate = getUpLimitRateIrr(totalStage, loanCalcType, configUpLimitOfRate);
        }
        return upLimitOfRate;
    }

    private BigDecimal getConfigUpLimitOfRate(OmnibusFeeDetails omnibusFeeDetails) {
        BigDecimal productLimitOfRate = null;
        switch (omnibusFeeDetails.getUpperLimitOfRate()) {
            case F:
                // LPR4倍
                productLimitOfRate = getLprQuadruple();
                break;
            case S:
                // 自定义费率
                productLimitOfRate = getServiceFeeRate(omnibusFeeDetails);
                break;
            case U:
                // 无上限
                productLimitOfRate = BigDecimal.ONE;
                break;
        }
        return productLimitOfRate;
    }

    private PenaltyConfigs buildPenaltyConfigs(AccountingProcess accountingProcess, String productSubCd, Product product, BigDecimal upperLimitOfRate) {
        OmnibusFeeDetails omnibusFeeDetails = productConfigService.retrieveOmnibusFeeDetails(product.getProductCd(), productSubCd, OmnibusFeeType.FX);
        PenaltyConfigs penaltyConfigs = new PenaltyConfigs();
        penaltyConfigs.setPenaltyComponents(product.getPenaltyRadix().name());
        BigDecimal penaltyRate;
        switch (omnibusFeeDetails.getCostBaffleLimit()) {
            case F:
                penaltyRate = FunctionTools.calcDayRate(getLprQuadruple());
                break;
            case S:
                penaltyRate = getServiceFeeRate(omnibusFeeDetails);
                break;
            case L:
            default:
                penaltyRate = FunctionTools.calcDayRate(upperLimitOfRate);
        }
        AccountingProcess.FinesRule finesRule = accountingProcess.getFinesRule();
        if (finesRule != null && finesRule.getFinesRate() != null) {
            BigDecimal finesRate = FunctionTools.divide100(finesRule.getFinesRate());
            // 最终罚息费率 = min(产品罚息费率,资方罚息费率)
            penaltyRate = penaltyRate.min((finesRate));
        }
        penaltyConfigs.setPenaltyRate(penaltyRate);
        return penaltyConfigs;
    }

    private SettleConfigs buildSettleConfigs(Integer totalStage, String productSubCd, Product product, LendRule lendRule, AccountingProcess accountingProcess, BigDecimal upperLimitOfRate) {
        OmnibusFeeDetails omnibusFeeDetails = productConfigService.retrieveOmnibusFeeDetails(product.getProductCd(), productSubCd, OmnibusFeeType.ADV);
        SettleConfigs settleConfigs = new SettleConfigs();

        LoanCalcType loanCalcType = LoanCalcType.valueOf(omnibusFeeDetails.getCostBaffleType().name());

        settleConfigs.setOverchargeRefund(omnibusFeeDetails.getOverchargeRefund().getBooleanValue());
        settleConfigs.setMinRefundAmount(omnibusFeeDetails.getMinRefundAmount());
        settleConfigs.setCostBaffleType(loanCalcType);
        BigDecimal costBaffleLimit = null;
        switch (omnibusFeeDetails.getCostBaffleLimit()) {
            case F:
                // lpr4倍
                costBaffleLimit = getLprQuadruple();
                break;
            case S:
                // 固定值
                costBaffleLimit = getServiceFeeRate(omnibusFeeDetails);
                break;
            case L:
                // 综合费率上限
                costBaffleLimit = upperLimitOfRate;
                break;
        }
        // 实际挡板挡板值
        BigDecimal costBaffleRate = getUpLimitRateIrr(totalStage, loanCalcType, costBaffleLimit);
        settleConfigs.setConfigCostBaffleRate(costBaffleLimit);
        settleConfigs.setCostBaffleRate(costBaffleRate);

        // 结清方式
        SettlementCalculationMethod settlementCalculationMethod = getSettlementCalculationMethod(product, omnibusFeeDetails);
        settleConfigs.setSettlementCalculationMethod(settlementCalculationMethod);

        SettlementAdvanceTypeEnum settlementAdvanceTypeEnum = accountingProcess.getEarlySettleFeeConfig() == null ? null : accountingProcess.getEarlySettleFeeConfig().getSettlementType();
        EarlySettleJudgeTypeEnum earlySettleJudgeTypeEnum = FundCoreService.convertToEarlySettleJudgeTypeEnum(settlementAdvanceTypeEnum);
        settleConfigs.setEarlySettleJudgeType(earlySettleJudgeTypeEnum);

        settleConfigs.setIncomeOrder(productService.getOrderedItem(product));
        List<BalanceComponentEnum> allowCouponComponents = lendRule.getRepayCouponEffectiveBalance();
        List<ComponentsEnum> componentsEnums = CollectionUtils.isEmpty(allowCouponComponents) ? new ArrayList<>()
                : allowCouponComponents.stream().map(FundCoreService::convertToComponentsEnum).collect(Collectors.toList());
        settleConfigs.setAllowCouponComponents(componentsEnums);
        return settleConfigs;
    }

    private static SettlementCalculationMethod getSettlementCalculationMethod(Product product, OmnibusFeeDetails omnibusFeeDetails) {
        // 表明结清方式为灵活还款，按日计息+支持灵活还款
        SettlementCalculationMethod settlementCalculationMethod = SettlementCalculationMethod.valueOf(
                omnibusFeeDetails.getSettlementCalculationMethod().name());
        if (StringUtils.equals(Indicator.Y.name(), product.getSupportAnyRepayInd())) {
            if (SettlementCalculationMethod.DAY.name().equals(omnibusFeeDetails.getSettlementCalculationMethod().name())) {
                settlementCalculationMethod = SettlementCalculationMethod.DAY_FREE;
            }
        }
        return settlementCalculationMethod;
    }

    private BigDecimal getServiceFeeRate(OmnibusFeeDetails omnibusFeeDetails) {
        return FunctionTools.divide100(omnibusFeeDetails.getServiceFeeRate());
    }

    /**
     * 获取费率上限值(IRR)
     * @param totalStage        借款期数
     * @param loanCalcType      费率类型(APR/IRR)
     * @param costBaffleLimit   上限费率(APR/IRR)
     * @return
     */
    private BigDecimal getUpLimitRateIrr(Integer totalStage, LoanCalcType loanCalcType, BigDecimal costBaffleLimit) {
        BigDecimal costBaffleRate;
        switch (loanCalcType) {
            case APR:
                costBaffleRate = FunctionTools.aprToIRR(costBaffleLimit, totalStage);
                break;
            case IRR:
                default:
                costBaffleRate = costBaffleLimit;
                break;
        }
        return costBaffleRate;
    }

    /**
     *
     * @return lpr4倍
     */
    private BigDecimal getLprQuadruple() {
        BigDecimal lpr = getLpr();
        return lpr.multiply(BigDecimal.valueOf(4));
    }

    private BigDecimal getLpr() {
        return configs.getLpr();
    }

}
