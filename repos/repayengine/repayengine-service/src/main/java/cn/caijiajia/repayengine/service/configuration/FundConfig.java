package cn.caijiajia.repayengine.service.configuration;

import cn.caijiajia.assemble.element.domainobj.fundconfig.*;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PaymentModelModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.RepayPlanModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.fundconfig.common.constant.AccountingProcessConst;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Component("fundConfig")
public class FundConfig {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    /**
     * 是否是轻资产 v2
     */
    public boolean isSeamlessV2(String assetBank) {
        Assert.notNull(assetBank, "assetBank 不能为空");

        AssetAttributeEnum assetAttributeEnum = fundsPartnerServiceUtil.getAssetAttributeEnumByBank(assetBank);
        if (assetAttributeEnum == AssetAttributeEnum.UNKNOWN) {
            RE_LOG.warn(null, LogPayLoad.of("无法通过资金配置中心判断是否是轻重资产", assetBank));
        }
        return assetAttributeEnum == AssetAttributeEnum.LIGNT_ASSET;
    }

    /**
     * 在原有资金配置中心基础上新增支持随借随还业务的配置拦截
     */
    public Map<String, AccountingProcess> getAccountingProcess(StageOrderWrapper stageOrder) {
        //如果是随借随还的订单，不走资金配置中心，直接采用repayengine的默认配置
        if (ProductEnum.ANY_REPAY.equals(stageOrder.getProduct())) {
            String bankAssertId = new StringBuilder(stageOrder.getBank().name()).append("-").append(stageOrder.getAssetId()).toString();
            //提前结清配置
            AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = AccountingProcess.EarlySettleFeeConfig
                    .builder()
                    .defaultFeeRule(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()) == null ? AccountingProcessConst.EARLY_SETTLE_BY_DAY : configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()).get(Constant.ANY_REPAY_FUND_CONF_DEFAULT_EARLY_SETTLE_FEE_FEE_RULE).toString())
                    .build();
            //退款配置
            AccountingProcess.MulRefundConfigV2 mulRefundConfigV2 = AccountingProcess.MulRefundConfigV2
                    .builder()
                    .defaultRefundFlag(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()) == null ? Boolean.FALSE : Boolean.valueOf(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()).get(Constant.ANY_REPAY_FUND_CONF_DEFAULT_REFUND_FLAG).toString()))
                    .defRefundRule(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()) == null ? AccountingProcessConst.REFUND_RULE_THROUGH_INTEREST : configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()).get(Constant.ANY_REPAY_FUND_CONF_DEFAULT_REFUND_RULE).toString())
                    .funderFeeRateLimit(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()) == null ? BigDecimal.valueOf(35.99) : new BigDecimal(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()).get(Constant.ANY_REPAY_FUND_CONF_FUNDER_FEERATE_LIMIT).toString()))
                    .minRefundLimit(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()) == null ? BigDecimal.valueOf(0.20) : new BigDecimal(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()).get(Constant.ANY_REPAY_FUND_CONF_MIN_REFUND_LIMIT).toString()))
                    .build();
            AccountingProcess.FundFeeConfig fundFeeConfig = AccountingProcess.FundFeeConfig
                    .builder()
                    .fundFeeLimit((configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()) == null ? BigDecimal.valueOf(35.99) : new BigDecimal(configs.fetchAnyRepayFundConfigByBank(stageOrder.getBank().name()).get(Constant.ANY_REPAY_FUND_CONF_FUNDER_FEERATE_LIMIT).toString())))
                    .build();
            Map<String, AccountingProcess> accountingProcessMap = new HashedMap();
            accountingProcessMap.put(bankAssertId,
                    AccountingProcess.builder()
                            .mulRefundConfigV2(mulRefundConfigV2)
                            .earlySettleFeeConfig(earlySettleFeeConfig)
                            .fundFeeConfig(fundFeeConfig)
                            .build());
            return accountingProcessMap;
        }
        return configs.getAccountingProcess();
    }

    /**
     * 判断资方是否存在保费,如果配置缺失，默认有保费
     */
    public boolean isWarrantyFeeContained(String assetKey) {

        Map<String, LendRule> fundsLendRule = configs.getFundsLendRule();
        if (fundsLendRule == null) {
            return true;
        }
        LendRule lendRule = fundsLendRule.get(assetKey);
        if (lendRule == null) {
            return true;
        }

        if (lendRule.getRepayPlanConfig() == null) {
            return true;
        }
        return BooleanUtils.isTrue(lendRule.getRepayPlanConfig().getContainWarrantyFee());
    }

    /**
     * 当前时间是否在资方还款黑暗期内
     */
    public boolean compareNowAndExeDate(String assetKey) {
        Map<String, LendRule> fundsLendRule = configs.getFundsLendRule();
        if (MapUtils.isEmpty(fundsLendRule) || fundsLendRule.get(assetKey) == null) {
            log.warn(JSON.toJSONString(LogPayLoad.of(ErrorCode.REPAY_FUND_CONF_ACCOUNTING_ERROR.getMsg(), assetKey)));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_FUND_CONF_ACCOUNTING_ERROR);
        }
        LendRule lendRule = fundsLendRule.get(assetKey);
        LendRule.RepaymentDarkPeriod repaymentDarkPeriod = lendRule.getRepaymentDarkPeriod();
        String nowTime = new SimpleDateFormat("HH:mm").format(DateUtil.toDate(LocalDateTime.now()));
        if (repaymentDarkPeriod != null && repaymentDarkPeriod.getDarkPeriod() != null && repaymentDarkPeriod.getDarkPeriod()) {
            String darkStartTime = repaymentDarkPeriod.getDarkStartTime();
            String darkEndTime = repaymentDarkPeriod.getDarkEndTime();
            if (darkEndTime.compareTo(darkStartTime) >= 0) { //结束时间大于开始时间
                if (nowTime.compareTo(darkStartTime) >= 0 && nowTime.compareTo(darkEndTime) <= 0) {
                    return true;
                }
            } else { //结束时间小于于开始时间，跨日
                if (nowTime.compareTo(darkStartTime) >= 0 || nowTime.compareTo(darkEndTime) <= 0) {
                    return true;
                }
            }
        }
        String nowDate = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(DateUtil.toDate(LocalDateTime.now()));
        List<LendRule.MultiFundDarkPeriod> multiRepayFundDarkPeriod = lendRule.getMultiRepayFundDarkPeriod();
        if (CollectionUtils.isNotEmpty(multiRepayFundDarkPeriod)) {
            for (LendRule.MultiFundDarkPeriod item : multiRepayFundDarkPeriod) {
                if (item == null) {
                    continue;
                }
                if (item.getDarkPeriod() != null && item.getDarkPeriod()) {
                    //黑暗期by天纬度，yyyy-MM-dd HH:mm
                    if (StringUtils.isNotBlank(item.getDarkStartDate()) && StringUtils.isNotBlank(item.getDarkEndDate())) {
                        String darkStartDate = new StringBuilder(item.getDarkStartDate()).append(" ").append(item.getDarkStartTime()).toString();
                        String darkEndDate = new StringBuilder(item.getDarkEndDate()).append(" ").append(item.getDarkEndTime()).toString();
                        if (nowDate.compareTo(darkStartDate) >= 0 && nowDate.compareTo(darkEndDate) <= 0) {
                            return true;
                        }
                        //黑暗期by小时纬度，HH:mm
                    } else if (StringUtils.isNotBlank(item.getDarkStartTime()) && StringUtils.isNotBlank(item.getDarkEndTime())) {
                        String darkStartTime = item.getDarkStartTime();
                        String darkEndTime = item.getDarkEndTime();
                        if (darkEndTime.compareTo(darkStartTime) >= 0) { //结束时间大于开始时间
                            if (nowTime.compareTo(darkStartTime) >= 0 && nowTime.compareTo(darkEndTime) <= 0) {
                                return true;
                            }
                        } else { //结束时间小于于开始时间，跨日
                            if (nowTime.compareTo(darkStartTime) >= 0 || nowTime.compareTo(darkEndTime) <= 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * 逾期天数是否超过宽限期
     * repaymentDate    应还款日
     */
    public boolean getIsOverdueLimit(Date repaymentDate, String assetKey) {
        Map<String, RepayRule> repayRule = configs.getRepayRule();
        Integer gracePeriod = 0;
        if (MapUtils.isNotEmpty(repayRule) && repayRule.get(assetKey) != null && repayRule.get(assetKey).getGracePeriod() != null) {
            gracePeriod = repayRule.get(assetKey).getGracePeriod();
        }
        long days = DateUtil.between(LocalDateTime.ofInstant(repaymentDate.toInstant(), ZoneId.systemDefault()), LocalDateTime.now(), ChronoUnit.DAYS);
        return days > gracePeriod;
    }

    /**
     * 获取资产类型
     *
     * @param bank
     * @param assetId
     * @return 返回轻、重资产类型
     * "lightAsset"
     * "heavyAsset"
     */
    public String getAssetType(String bank, String assetId) {
        String key = new StringBuilder(bank).append("-").append(assetId).toString();
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return configs.getFundsPartnerConfig().get(key).getAssetsAttribute();
        }
        return fundsPartnerServiceUtil.getAssetAttributeEnumByBank(bank).getCode();
    }

    public String getCompensator(String bank, String assetId) {
        return getCompensator(bank + Constant.MIDDLE_LINE_SPLIT_CHAR + assetId);
    }
    /**
     * 获取资金配置中心-新算费配置-兜底方
     */
    public String getCompensator(String assetKey) {
        Map<String, CalfeeConfigV2> fundConfCalfeeConfigV2 = configs.getFundConfCalfeeConfigV2();
        if (MapUtils.isEmpty(fundConfCalfeeConfigV2) || fundConfCalfeeConfigV2.get(assetKey) == null || CollectionUtils.isEmpty(fundConfCalfeeConfigV2.get(assetKey).getCalfeeConfigList())) {
            return null;
        }
        return fundConfCalfeeConfigV2.get(assetKey).getCalfeeConfigList().get(0).getCompensator();
    }

    /**
     * 判断项目是否结束，主要针对信托类资方
     * 3.【信托是否结束】取当前日期与资金配置中心新算费页面的【项目结束时间】比较值，
     * 如果【当前日期】>=【项目结束时间】，【信托是否结束】入参【true】；
     * 如果【当前日期】<【项目结束时间】，【信托是否结束】入参【false】；
     * 如果【项目结束时间】为空，【信托是否结束】入参【false】。
     */
    public boolean checkProjectEnd(String assetKey) {
        Map<String, CalfeeConfigV2> fundConfCalfeeConfigV2 = configs.getFundConfCalfeeConfigV2();
        if (MapUtils.isEmpty(fundConfCalfeeConfigV2) || fundConfCalfeeConfigV2.get(assetKey) == null || CollectionUtils.isEmpty(fundConfCalfeeConfigV2.get(assetKey).getCalfeeConfigList())) {
            return false;
        }
        String projectEndTime = fundConfCalfeeConfigV2.get(assetKey).getCalfeeConfigList().get(0).getProjectEndTime();
        if (StringUtils.isBlank(projectEndTime)) {
            return false;
        }
        return DateUtil.toShortDateString().compareTo(projectEndTime) >= 0;
    }

    /**
     * 获取资金配置中心-还款环节-扣款方式
     */
    public String getDeductWay(String assetKey) {
        Map<String, RepayRule> repayRule = configs.getRepayRule();
        if (MapUtils.isEmpty(repayRule) || repayRule.get(assetKey) == null) {
            return null;
        }
        return repayRule.get(assetKey).getDeductWay() == null ? null : repayRule.get(assetKey).getDeductWay().name();
    }

    /**
     * 是否超过切扣时间点
     * @param assetKey
     * @return
     */
    public boolean getIsOverdueLimitTime(String assetKey) {
        Map<String, RepayRule> repayRule = configs.getRepayRule();
        if (MapUtils.isEmpty(repayRule) || repayRule.get(assetKey) == null || StringUtils.isBlank(repayRule.get(assetKey).getGracePeriodTime())) {
            return false;
        }
        long minutes = DateUtil.between(DateUtil.parseDateString(DateUtil.toShortDateString() + " " + repayRule.get(assetKey).getGracePeriodTime() + ":00"), LocalDateTime.now(), ChronoUnit.MINUTES);
        return minutes >= 0;
    }





    /********************************************************     以下为新资金配置中心读取方式      ***********************************************************************/
    /********************************************************     以下为新资金配置中心读取方式      ***********************************************************************/
    /********************************************************     以下为新资金配置中心读取方式      ***********************************************************************/
    /**
     * 校验对资结清前是否支持数禾兜底扣
     * @param assetBank
     * @param assetId
     * @return
     */
    public boolean checkSupportPayment(String assetBank, String assetId) {
        RepayCheckModule repayCheckModule = getRepayCheckModule(assetBank, assetId);
        if(repayCheckModule != null && repayCheckModule.getFundSettlePocketDeduction() != null){
            return BooleanUtils.isTrue(repayCheckModule.getFundSettlePocketDeduction());
        }
        //产品已确认 默认true
        return true;
    }

    /**
     * 获取还款校验配置区信息
     */
    public RepayCheckModule getRepayCheckModule(String assetBank, String assetId){
        FundConfigRepayConfig repayConfig = getRepayConfig(assetBank,assetId);
        if(repayConfig != null && repayConfig.getRepayCheckModule() != null){
            return repayConfig.getRepayCheckModule();
        }
        return null;
    }

    /**
     * 获取还款配置
     */
    private FundConfigRepayConfig getRepayConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getRepayConfig(assetBank, assetId);
    }


    /**
     * 获取资方扣款成分枚举
     * @param assetBank
     * @param assetId
     * @return
     */
    public String getFundDeductComponent(String assetBank, String assetId){
        PaymentModelModule paymentModelModule = getPaymentModelModule(assetBank, assetId);
        if(paymentModelModule != null){
            return paymentModelModule.getFundDeductionPart();
        }
        return null;
    }
    /**
     * 获取扣款方式模块配置
     * @return
     */
    public PaymentModelModule getPaymentModelModule(String assetBank, String assetId) {
        FundConfigBasicConfig basicConfig = getBasicConfig(assetBank, assetId);
        if(basicConfig != null){
            return basicConfig.getPaymentModelModule();
        }
        return null;
    }

    /**
     * 获取基础配置
     */
    private FundConfigBasicConfig getBasicConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getBasicConfig(assetBank, assetId);
    }

    /**
     * 获取资方要求协议支付配置
     * @return
     */
    public Boolean getProtocolPaymentConfig(String assetBank, String assetId) {
        FundBasicConfigModule fundBasicConfigModule = getFundBasicConfigModule(assetBank, assetId);
        if(fundBasicConfigModule != null){
            return fundBasicConfigModule.getProtocolPaymentConfig();
        }
        return null;
    }

    /**
     * 获取扣款方式模块配置
     * @return
     */
    public FundBasicConfigModule getFundBasicConfigModule(String assetBank, String assetId) {
        FundConfigLendConfig fundConfigLendConfig = getLendConfig(assetBank, assetId);
        if(fundConfigLendConfig != null){
            return fundConfigLendConfig.getFundBasicConfigModule();
        }
        return null;
    }

    /**
     * 是否超过切扣时间
     * 当前时间 大于等于 还款日+切扣天数+切扣时间  则返回true
     * 当前时间 小于 还款日+切扣天数+切扣时间  则返回false
     * @param repaymentDate    应还款日
     * @param assetBank    资方
     * @param assetId    资金包
     * @return 是否超过切扣时间
     */
    public boolean checkCutDeductTime(Date repaymentDate, String assetBank, String assetId) {
        CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule = getCompensatoryRepurchaseRuleModule(assetBank, assetId);
        if (compensatoryRepurchaseRuleModule == null) {
            log.info("未获取的切扣配置");
            return true;
        }
        if(compensatoryRepurchaseRuleModule.getCutDeductIntervalDays() == null
                || StringUtils.isBlank(compensatoryRepurchaseRuleModule.getCutDeductTime())){
            //获取配置失败，默认按照切扣处理
            log.info("未获取的切扣配置,切扣天数:{},切扣时间:{}", compensatoryRepurchaseRuleModule.getCutDeductIntervalDays(), compensatoryRepurchaseRuleModule.getCutDeductTime());
            return true;
        }

        //还款日加上切扣天数
        //eg:还款日为2024-06-26，切扣天数2，则cutDayDate = 2024-06-28
        String cutDayDate = DateUtil.toShortDateString(DateUtil.addDays(repaymentDate, compensatoryRepurchaseRuleModule.getCutDeductIntervalDays()));
        //对切扣天数添加指定切扣时间，cutDeductTime 配置样例：23:30
        String cutDayTime =  cutDayDate + " " + compensatoryRepurchaseRuleModule.getCutDeductTime() + ":00";

        //当前时间是否大于切扣时间
        return DateUtil.between(DateUtil.parseDateString(cutDayTime), LocalDateTime.now(), ChronoUnit.MINUTES) >= 0;
    }


    /**
     * 代偿/回购规则
     * @param assetBank    资方
     * @param assetId    资金包
     * @return 代偿/回购规则
     */
    public CompensatoryRepurchaseRuleModule getCompensatoryRepurchaseRuleModule(String assetBank, String assetId){
        FundConfigFundRepayRule fundConfigFundRepayRule = getFundRepayRule(assetBank, assetId);
        if(fundConfigFundRepayRule != null){
            return fundConfigFundRepayRule.getCompensatoryRepurchaseRuleModule();
        }
        return null;
    }

    /**
     * 获取回灌方式
     *
     * @return
     */
    public String getRechargeType(String assetBank, String assetId) {
        RepayPlanModule repayPlanModule = getRepayPlanModule(assetBank, assetId);
        if(repayPlanModule != null){
            return repayPlanModule.getRechargeType();
        }
        return null;
    }

    /**
     * 还款计划区配置
     *
     * @return
     */
    public RepayPlanModule getRepayPlanModule(String assetBank, String assetId) {
        FundConfigLendConfig fundConfigLendConfig = getLendConfig(assetBank, assetId);
        if(fundConfigLendConfig != null){
            return fundConfigLendConfig.getRepayPlanModule();
        }
        return null;
    }

    /**
     * 获取借款配置
     */
    private FundConfigLendConfig getLendConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getLendConfig(assetBank, assetId);
    }

    /**
     * 获取资金方属性
     * @param assetBankName
     * @param assetId
     * @return
     */
    public String getFundAttribute(String assetBankName, String assetId) {
        FundConfigFundPartner fundPartner = getFundPartnerConfig(assetBankName,assetId);
        if(fundPartner != null){
            return fundPartner.getFundAttribute();
        }
        return null;
    }

    /**
     * 获取资金方配置
     */
    private FundConfigFundPartner getFundPartnerConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getFundPartnerConfig(assetBank, assetId);
    }

    /**
     * 获取资金方还款规则
     */
    private FundConfigFundRepayRule getFundRepayRule(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getFundRepayRule(assetBank, assetId);
    }
}
