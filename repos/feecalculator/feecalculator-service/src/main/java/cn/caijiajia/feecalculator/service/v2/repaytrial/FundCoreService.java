package cn.caijiajia.feecalculator.service.v2.repaytrial;

import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.RefundConfig;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.fundconfig.common.constant.accountprocess.SettlementAdvanceTypeEnum;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 查询资金配置中心
 * @author zhangxin
 * @date 2020-05-09 11:05
 */
@Service
@Slf4j
public class FundCoreService {

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigsService fundConfigsService;

    public RepayTrialConfigsV2 getRepayTrialConfigs(String bank, String assetId, Date firstInterestDate){

        AccountingProcess accountingProcess = getAccountingProcess(bank, assetId);
        RepayTrialConfigsV2 repayTrialConfigsV2 = new RepayTrialConfigsV2();

        if(accountingProcess != null){
            AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = accountingProcess.getEarlySettleFeeConfig();
            String earlySettleFeeRule = getEarlySettleRule(earlySettleFeeConfig, firstInterestDate);
            BigDecimal highestIrr = getHighestIrr(accountingProcess, firstInterestDate);
            repayTrialConfigsV2.setEarlySettleFeeRule(earlySettleFeeRule);
            repayTrialConfigsV2.setHighestIrr(highestIrr);
            //获取提前结清判断规则
            SettlementAdvanceTypeEnum settlementAdvanceTypeEnum = accountingProcess.getEarlySettleFeeConfig() == null? null : accountingProcess.getEarlySettleFeeConfig().getSettlementType();
            EarlySettleJudgeTypeEnum earlySettleJudgeTypeEnum = convertToEarlySettleJudgeTypeEnum(settlementAdvanceTypeEnum);
            repayTrialConfigsV2.setEarlySettleJudgeTypeEnum(earlySettleJudgeTypeEnum);

        }
        LendRule lendRule = fundConfigsService.getLendRule(bank,assetId, null);
        if(lendRule != null){
            List<BalanceComponentEnum> allowCouponComponents = lendRule.getRepayCouponEffectiveBalance();
            List<ComponentsEnum> componentsEnums = CollectionUtils.isEmpty(allowCouponComponents)? new ArrayList<>()
                    : allowCouponComponents.stream().map(FundCoreService::convertToComponentsEnum).collect(Collectors.toList());
            repayTrialConfigsV2.setAllowCouponComponents(componentsEnums);
        }

        return repayTrialConfigsV2;
    }

    @Deprecated
    public BigDecimal getCapitalIrr(RepayTrialOrderV2 repayTrialOrderV2){
        LendRule lendRule = fundConfigsService.getLendRule(repayTrialOrderV2.getBank(), repayTrialOrderV2.getAssetId(), null);

        BigDecimal capitalIrr = repayTrialOrderV2.getCapitalIrr();

        if(repayTrialOrderV2.getCapitalIrr() == null){
            log.info("还款V2未传资金利率,订单号:{}", repayTrialOrderV2.getOrderNo());
            capitalIrr = getConfigsCapitalIRR(lendRule, repayTrialOrderV2.getTotalStage());
        }

        if(lendRule != null && !CalcPlanService.existWarrantyFee(lendRule)) {
            //无保费，资金成本设置为订单年化
            capitalIrr = repayTrialOrderV2.getAnnualFeeRate();
        }
        return capitalIrr;
    }

    public static BigDecimal getConfigsCapitalIRR(LendRule lendRule, Integer totalStage) {
        if (lendRule == null) {
            return null;
        }
        // 优先读取按期资金成本
        BigDecimal capitalIRRByStage = null;
        if (CollectionUtils.isNotEmpty(lendRule.getPeriodAmountMapping())) {
            PeriodAmountMapping periodAmountMapping = lendRule.getPeriodAmountMapping().stream()
                            .filter(e -> totalStage.equals(e.getPeriod()))
                            .findFirst().orElse(null);
            if (periodAmountMapping != null) {
                capitalIRRByStage = periodAmountMapping.getPeriodCapitalCost();
            }
        }
        // 按期资金成本为空时，默认取原资金成本
        BigDecimal capitalIRR = ObjectUtils.defaultIfNull(capitalIRRByStage, lendRule.getRate());

        return capitalIRR != null ? FunctionTools.divide100(capitalIRR) : null;
    }

    public static EarlySettleJudgeTypeEnum convertToEarlySettleJudgeTypeEnum(SettlementAdvanceTypeEnum settlementAdvanceTypeEnum){
        if(settlementAdvanceTypeEnum == null){
            return null;
        }
        switch (settlementAdvanceTypeEnum) {
            case ALL_SETTLE:
                return EarlySettleJudgeTypeEnum.ALL;
            case PRINCIPLE_FEE_SETTLE:
                return EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE;

            default:
                return null;
        }
    }

    public static ComponentsEnum convertToComponentsEnum(BalanceComponentEnum balanceComponentEnum){
        if(balanceComponentEnum == null){
            return null;
        }
        switch (balanceComponentEnum) {
            case PRINCIPAL:
                return ComponentsEnum.PRINCIPAL;
            case FEE:
                return ComponentsEnum.FEE;
            case WARRANTY_FEE:
                return ComponentsEnum.WARRANTY_FEE;
            case INTEREST:
                return ComponentsEnum.INTEREST;
            case LATE_FEE:
                return ComponentsEnum.LATE_FEE;
            case COMPOUND_INTEREST:
                return ComponentsEnum.COMPOUND_INTEREST;
            case PREPAYMENT_FEE:
                return ComponentsEnum.EARLY_SETTLE_FEE;

            default:
                return null;
        }

    }

    private AccountingProcess getAccountingProcess(String bank, String assetId){
        Map<String, AccountingProcess> accountingProcessMap = configs.getAccountingProcess();

        String key = bank+ "-" + assetId;

        if (accountingProcessMap == null || accountingProcessMap.get(key) == null) {
            return null;
        }

        return accountingProcessMap.get(key);
    }

    /**
     * 查询提前结清计算规则
     */
    private String getEarlySettleRule(AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig, Date firstInterestDate){


        if (earlySettleFeeConfig == null) {
            return null;
        }

        if (CollectionUtils.isEmpty(earlySettleFeeConfig.getFeeRuleEffectiveTimes())) {
            return earlySettleFeeConfig.getDefaultFeeRule();
        }

        List<AccountingProcess.FeeRuleEffectiveTime> feeRuleEffectiveTimeList = earlySettleFeeConfig.getFeeRuleEffectiveTimes();

        for (AccountingProcess.FeeRuleEffectiveTime effectiveTime : feeRuleEffectiveTimeList) {
            if (DateUtil.compareDate(firstInterestDate, DateUtil.convert2Date(effectiveTime.getEffectiveStartTime(), "yyyy-MM-dd")) >= 0
                    && DateUtil.compareDate(DateUtil.convert2Date(effectiveTime.getEffectiveEndTime(), "yyyy-MM-dd"), firstInterestDate) >= 0) {
                return effectiveTime.getFeeRule();
            }
        }

        return earlySettleFeeConfig.getDefaultFeeRule();
    }

    /**
     * 是否需要调用资方试算
     * @return
     */
    public boolean isNeedBankGatewayTrial(String bank, String assetId){
        List<String> needBankGatewayTrialBank = configs.getEarlySettleFundCoreTrialBank();
        return needBankGatewayTrialBank.contains(bank);
    }


    /**
     * 查询退款配置
     */
    public RefundConfig getRefundLimit(String bank, String assetId, Date firstInterestDate){

        AccountingProcess accountingProcess = getAccountingProcess(bank, assetId);
        if(accountingProcess == null){
            throw new CjjClientException(ErrorCode.UND_CONF_ACCOUNTING_PROCESS_MUL_REFUND_CONFIG_ERROR.getCode(), "资金配置中心配置缺失-AccountingProcess-MulRefundConfig");
        }

        AccountingProcess.MulRefundConfigV2 refundConfigV2 = accountingProcess.getMulRefundConfigV2();
        if(refundConfigV2 == null){
            throw new CjjClientException(ErrorCode.UND_CONF_ACCOUNTING_PROCESS_MUL_REFUND_CONFIG_ERROR.getCode(), "资金配置中心配置缺失-AccountingProcess-MulRefundConfig");
        }

        BigDecimal highestIrr = getHighestIrr(accountingProcess, firstInterestDate);

        AccountingProcess.RefundRuleEffectiveTime refundRuleEffectiveTime = fetchRefundRuleByEffectiveTime(firstInterestDate, refundConfigV2);

        return RefundConfig.builder()
                .refundFlag(refundRuleEffectiveTime.getRefundFlag())
                .refundRule(refundRuleEffectiveTime.getRefundRule())
                .fundFeeRateLimit(highestIrr)
                .minRefundLimit(refundConfigV2.getMinRefundLimit().multiply(new BigDecimal(100)).intValue())
                .build();
    }

    /**
     * 获取IRR提前结清挡板费率
     */
    public static BigDecimal getHighestIrr(AccountingProcess accountingProcess, Date firstInterestDate) {
        if (accountingProcess == null) {
            return Constants.HIGHEST_IRR;
        }

        AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = accountingProcess.getEarlySettleFeeConfig();
        if (earlySettleFeeConfig == null) {
            return Constants.HIGHEST_IRR;
        }

        List<AccountingProcess.FeeRuleEffectiveTime> feeRuleEffectiveTimeList = earlySettleFeeConfig.getFeeRuleEffectiveTimes();
        AccountingProcess.FeeRuleEffectiveTime effectiveTime = getEarlySettleFeeConfig(feeRuleEffectiveTimeList, firstInterestDate);
        if(effectiveTime != null) {
            if(effectiveTime.getFundFeeLimit() != null) {
                return new BigDecimalBuilder(effectiveTime.getFundFeeLimit()).divide(new BigDecimal(100)).valueof();
            }
            return Constants.HIGHEST_IRR;
        }

        if(earlySettleFeeConfig.getDefaultFundFeeLimit() != null) {
            return new BigDecimalBuilder(earlySettleFeeConfig.getDefaultFundFeeLimit()).divide(new BigDecimal(100)).valueof();
        }

        return Constants.HIGHEST_IRR;
    }

    public static AccountingProcess.FeeRuleEffectiveTime getEarlySettleFeeConfig(List<AccountingProcess.FeeRuleEffectiveTime>  feeRuleEffectiveTimeList, Date firstInterestDate) {
        if (CollectionUtils.isNotEmpty(feeRuleEffectiveTimeList)) {
            for (AccountingProcess.FeeRuleEffectiveTime effectiveTime : feeRuleEffectiveTimeList) {
                if (DateUtil.compareDate(firstInterestDate, DateUtil.convert2Date(effectiveTime.getEffectiveStartTime(), "yyyy-MM-dd")) >= 0
                        && DateUtil.compareDate(DateUtil.convert2Date(effectiveTime.getEffectiveEndTime(), "yyyy-MM-dd"), firstInterestDate) >= 0) {
                    return effectiveTime;
                }
            }
        }
        return null;
    }


    /**
     * 获取退款配置
     */
    private AccountingProcess.RefundRuleEffectiveTime fetchRefundRuleByEffectiveTime(Date firstInterestDate, AccountingProcess.MulRefundConfigV2 mulRefundConfig) {

        List<AccountingProcess.RefundRuleEffectiveTime> refundRuleEffectiveTimes = ObjectUtils.defaultIfNull(mulRefundConfig.getRefundRuleEffectiveTime(), Lists.newArrayList());

        //订单放款日期
        for (AccountingProcess.RefundRuleEffectiveTime refundRuleEffectiveTime : refundRuleEffectiveTimes) {
            //统一三者的时间格式
            Date configStartTime = DateUtil.convert2Date(refundRuleEffectiveTime.getRefundEffectiveStartTime(), "yyyy-MM-dd");
            Date configEndTime = DateUtil.convert2Date(refundRuleEffectiveTime.getRefundEffectiveEndTime(), "yyyy-MM-dd");
            if (DateUtil.compareDate(firstInterestDate, configStartTime) >= 0
                    && DateUtil.compareDate(configEndTime, firstInterestDate) >=0 ) {
                return refundRuleEffectiveTime;
            }
        }
        return AccountingProcess.RefundRuleEffectiveTime.builder()
                .refundRule(mulRefundConfig.getDefRefundRule())
                .refundFlag(mulRefundConfig.getDefaultRefundFlag()).build();
    }

}
