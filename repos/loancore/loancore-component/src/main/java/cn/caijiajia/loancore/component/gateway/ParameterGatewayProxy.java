package cn.caijiajia.loancore.component.gateway;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.cutday.BuybackConfig;
import cn.caijiajia.loancore.component.bo.cutday.CompensateConfig;
import cn.caijiajia.loancore.component.bo.cutday.CutDayConfig;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyConfig;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.service.ParameterService;
import cn.caijiajia.loancore.config.loan.CfgLoan;
import cn.caijiajia.loancore.config.loan.CfgLoanProvider;
import cn.caijiajia.loancore.config.parameter.bean.*;
import cn.caijiajia.loancore.config.product.CfgProductProvider;
import cn.caijiajia.loancore.config.product.bean.CfgProduct;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用外部参数片代理类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/29
 */
@Component
public class ParameterGatewayProxy {

    @Autowired
    private CfgLoanProvider accountingProvider;
    @Autowired
    private CfgProductProvider productProvider;
    @Autowired
    private ParameterService parameterService;

    /**
     * 加载还款配置
     *
     * @param loan
     * @return
     */
    public RepayConfig getRepayConfig(LoanBO loan) {
        // 账务配置
        final CfgLoan cfgLoan = this.getCfgLoan(loan.getProductCd(), loan.getAssetId(), loan.getChannel());
        // 提前结清参数
        final EarlySettleParameter earlyRepayParameter = cfgLoan.getEarlySettleParameter();
        // 提前还当期参数
        final EarlyRepayPlanParameter earlyRepayPlanParameter = cfgLoan.getEarlyRepayPlanParameter();
        // 客账依赖资方还款试算场景
        final List<String> trialWithBankCondition = cfgLoan.getTrialWithBankCondition();
        // 客账入账回灌资账场景
        final List<String> incomeWithBankCondition = cfgLoan.getIncomeWithBankCondition();
        // cfgLoan
        final Map<String, RepayOrderParameter> repayOrderParameters = cfgLoan.getRepayOrderParameters();
        return new RepayConfig()
                .setEarlySettleParameter(earlyRepayParameter)
                .setEarlyRepayPlanParameter(earlyRepayPlanParameter)
                .setRepayOrderParameterNos(cfgLoan.getRepayOrderParameterNos())
                .setRepayOrderParameters(repayOrderParameters)
                .setTrialWithBankCondition(trialWithBankCondition)
                .setIncomeWithBankCondition(incomeWithBankCondition)
                ;
    }

    public CutDayConfig getCutDayConfig(String productCd, String assetId, String channel) {
        // 账务配置
        final CfgLoan cfgLoan = this.getCfgLoan(productCd, assetId, channel);
        if (cfgLoan == null) {
            return null;
        }
        PenaltyConfig penaltyConfig = new PenaltyConfig().setPenParameter(cfgLoan.getPenParameter()).setPenGraceDays(cfgLoan.getPenGraceDays());
        CompensateConfig compensateConfig = new CompensateConfig().setSupportCompensate(cfgLoan.getSupportCompensate()).setCompensateDays(cfgLoan.getCompensateDays());
        BuybackConfig buybackConfig = new BuybackConfig().setSupportBuyback(cfgLoan.getSupportBuyback()).setBuybackDays(cfgLoan.getBuybackDays());
        return CutDayConfig.builder().penaltyConfig(penaltyConfig).compensateConfig(compensateConfig).buybackConfig(buybackConfig).build();
    }

    /**
     * 入账顺序
     */
    public static RepayOrderParameter getRepayOrderParameters(List<RepayOrderCondition> repayOrderParameterNos,
                                                       Map<String, RepayOrderParameter> repayOrderParameters,
                                                       Boolean earlySettle) {
        Map<String, RepayOrderParameter> parameterMap = ObjectUtil.getWithoutNull(repayOrderParameters
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置入账顺序不能为空");
        List<RepayOrderCondition> result = repayOrderParameterNos.stream()
                .filter(it -> it.match(true, earlySettle))
                .sorted(Comparator.comparingInt(RepayOrderCondition::getOrder).reversed()).collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.size(result) > 0, "账务配置入账顺序不能为空");
        return parameterMap.get(result.get(0).getParameterNo());

    }
    /**
     * 获取信贷账户配置
     *
     * @param account
     * @return
     */
    public AccountConfig getAccountConfig(AccountBO account) {
        // 账务配置
        final CfgLoan accounting = this.getCfgLoan(account.getProductCd(), account.getAssetId(), account.getChannel());
        // 产品配置
        final CfgProduct product = this.getProduct(account.getProductCd());
        AccountConfig accountConfig = new AccountConfig().setStmt(ProductType.isStmt(product.getProductType()));
        parameterService.getStmtRepayDateParameter(accounting, null).ifPresent(parameter ->
                accountConfig.setStmtRepayDateParameterNo(parameter.getParameterNo())
                        .setSupportStmtRepayDate(parameter.getSupportStmtRepayDate())
                        .setStmtRepayDayType(parameter.getStmtRepayDay().getStmtRepayDayType())
                        .setMinusDays(parameter.getStmtRepayDay().getMinusDays())
                        .setStmtMappingRepayDays(parameter.getStmtRepayDay().getStmtMappingRepayDays())
        );
        return accountConfig;
    }

    /**
     * 构建放款配置
     *
     * @param loan
     * @return
     */
    public LendConfig getLendConfig(LoanBO loan) {
        // 账务配置
        final CfgLoan accounting = this.getCfgLoan(loan.getProductCd(), loan.getAssetId(), loan.getChannel());
        // 产品配置
        final CfgProduct product = this.getProduct(loan.getProductCd());

        // 基础借款配置映射
        LendConfig lendConfig = new LendConfig()
                .setStmt(ProductType.isStmt(product.getProductType()))
                .setPrincipalAndInterestRecharge(TermRechargeType.isPrincipalInterestRecharge(accounting.getTermRechargeType()))
                .setGuaranteeRecharge(TermRechargeType.isGuaranteeRecharge(accounting.getTermRechargeType()))
                .setGuarantee(accounting.getSupportGuaranteeFee())
                .setDoubleGuarantee(accounting.getSupportDoubleGuaranteeFee())
                .setBusinessType(product.getBusinessType())
                .setPenGraceDays(accounting.getPenGraceDays())
                .setJointLoanConfig(accounting.getJointLoanConfig())
                ;

        // 匹配利率参数
        final RateParameter rateParameter = parameterService.getRateParameter(accounting, loan.getInterestRate(), loan.getRateParameterNo());
        lendConfig.setRateParameterNo(rateParameter.getParameterNo());
        // 匹配还款方式参数
        final RepayMethodParameter repayMethodParameter = parameterService.getRepayMethodParameter(accounting, loan.getCycleIntervalValue(), loan.getRepayMethodParameterNo());

        lendConfig.setRepayMethodParameterNo(repayMethodParameter.getParameterNo())
                .setCycleType(repayMethodParameter.getCycleType())
                .setCycleIntervalValue(repayMethodParameter.getCycleIntervalValue())
                .setRepayMethod(repayMethodParameter.getRepayMethod());
        // 匹配计息方式
        final CalcInterestType calcInterestType = parameterService.getCalcInterestType(accounting, loan.getFreeRepay());
        lendConfig.setDefaultCalcInterestType(calcInterestType);
        // 账单日参数
        parameterService.getStmtRepayDateParameter(accounting, loan.getStmtRepayDateParameterNo()).ifPresent(parameter -> lendConfig
                .setStmtRepayDateParameterNo(parameter.getParameterNo())
                .setSupportStmtRepayDate(parameter.getSupportStmtRepayDate())
        );
        // 调整还款日
        parameterService.getAdjustRepayDateParameter(accounting, loan.getAdjustRepayDateParameterNo()).ifPresent(parameter -> lendConfig
                .setAdjustRepayDateParameterNo(parameter.getParameterNo())
                .setSupportAdjustRepayDate(parameter.getSupportAdjustRepayDays())
        );
        // 月末参数
        parameterService.getMappingRepayDateParameter(accounting, loan.getMappingRepayDateParameterNo()).ifPresent(parameter -> {
            lendConfig.setMappingRepayDateParameterNo(parameter.getParameterNo())
                    .setSupportMappingRepayDay(parameter.getSupportMappingRepayDay());
            parameterService.getMappingRepayDay(parameter).ifPresent(mappingRepayDay ->
                    lendConfig
                            .setRepayDay(mappingRepayDay.getRepayDay())
                            .setLoanDays(mappingRepayDay.getLoanDays()));
        });
        // 保费参数
        parameterService.getGuaranteeParameter(accounting, loan.getGuaranteeParameterNo()).ifPresent(parameter -> lendConfig
                .setGuaranteeParameterNo(parameter.getParameterNo())
                .setGuarantee(Indicator.Y)
                .setGuaranteeFeeTangent(accounting.getGuaranteeRate())
                .setGuaranteeFeeCalcMethod(parameter.getGuaranteeCalcType())
                .setGuaranteeType(parameter.getGuaranteeType())
        );
        // 双担保参数
        parameterService.getDoubleGuaranteeParameter(accounting, loan.getDoubleGuaranteeParameterNo()).ifPresent(parameter -> lendConfig
                .setDoubleGuaranteeParameterNo(parameter.getParameterNo())
                .setDoubleGuarantee(Indicator.Y)
                .setDoubleGuaranteeFeeTangent(parameter.getDoubleGuaranteeRate())
                .setDoubleGuaranteeFeeCalcMethod(parameter.getGuaranteeCalcType())
        );
        // 灵活还款参数
        parameterService.getFreeRepayParameter(accounting, loan.getFreeRepay(), loan.getFreeRepayParameterNo()).ifPresent(parameter -> lendConfig
                .setFreeRepayParameterNo(parameter.getParameterNo())
        );
        // 罚息参数
        final PenParameter penParameter = parameterService.getPenParameter(accounting, loan.getPenParameterNo());
        lendConfig.setPenParameterNo(penParameter.getParameterNo())
                .setPenRate(penParameter.getFixPenDayRate())
                .setPenCalcAmtType(penParameter.getPenCalcAmtType())
                .setPenRateCycleType(RateCycleType.D)
                .setPenParameter(penParameter);
        return lendConfig;
    }

    /**
     * 获取账务车间配置
     *
     * @param productCd
     * @param assetId
     * @param channel
     * @return
     */
    private CfgLoan getCfgLoan(String productCd, String assetId, String channel) {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(productCd), "账务配置产品不能为空");
        // 账务配置
        final CfgLoan accounting = accountingProvider.findCfgAccounting(productCd, assetId, channel);
        ExceptionUtils.checkNotNull(accounting, ErrorResponseEnum.ACCOUNTING_CONFIG_NULL,"账务配置不存在,参数:"+productCd+"_"+assetId+"_"+channel);
        return accounting;
    }

    /**
     * 获取产品配置
     *
     * @param productCd
     * @return
     */
    private CfgProduct getProduct(String productCd) {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(productCd), "产品参数不能为空");
        final CfgProduct product = productProvider.findProduct(productCd);
        ExceptionUtils.checkArgument(product != null, ErrorResponseEnum.PRODUCT_CONFIG_NULL);
        return product;
    }

}
