package cn.caijiajia.repayfront.configuration.impl;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineParamElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.constant.SupportTypeEnum;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigRepayConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.RevenueModelModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.DarkPeriodModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.constant.accountprocess.SettlementAdvanceTypeEnum;
import cn.caijiajia.fundconfig.common.constant.lendrule.FlexibleRepayMinAmountEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchFundNewConfig;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.TimeUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
@Slf4j
@Component
public class FundConfigGatherImpl implements IFundConfigGather {

    private static final Logger LOGGER = Logger.of(log);

    private static final String LIGHT_ASSET = "lightAsset";

    /**
     * 随时随还ProductCd集合
     */
    private static final Set<String> ANY_REPAY_SET = Sets.newHashSet("BALANCE_TRANSFER_ANY_REPAY","CASH_ANY_REPAY");

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private Configs configs;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Autowired
    private RepayRuleConfigGray repayRuleConfigGray;

    /**
     * 查询并配置微信支付的资金结算方式。
     *
     * @param bank 资产对应的银行代码
     * @param assetId 资产ID
     * @param fundSettle 是否资金结算
     * @return 返回支付工具的资金配置信息，可能为空
     */
    @Override
    public Optional<PayToolFundConfig> weChatPay(String bank, String assetId, boolean fundSettle) {
        // 查询旧的还款规则，并根据规则构建支付工具配置
        return repayRule(bank, assetId)
                .map(RepayRule::getRepayFront)
                .map(RepayRule.RepayFront::getWechatPay)
                .map(source -> PayToolFundConfig.builder()
                        .payType(PayType.WECHAT_PAY.name())
                        .assetBank(bank)
                        .assetId(assetId)
                        .supported(fundSettle ? source.getSupportedAfterFundSettle() : source.getSupportedBeforeFundSettle())
                        .exposed(configs.getAliPaySdkBattleAssetIdList().contains(assetId) ? Boolean.FALSE : (fundSettle ? source.getExposedAfterFundSettle() : source.getExposedBeforeFundSettle()))
                        .build());
    }

    /**
     * 使用AliPay SDK进行支付的基金配置接口。
     *
     * @param bank 银行代码，标识资产所属的银行。
     * @param assetId 资产ID，唯一标识一种支付方式。
     * @param fundSettle 是否资金结算，用于区分支付场景是在资金结算前还是结算后。
     * @return 返回一个Optional包装的PayToolFundConfig对象，包含了支付工具的配置信息。
     */
    @Override
    public Optional<PayToolFundConfig> aliPaySdk(String bank, String assetId, boolean fundSettle) {
        // 查询旧的还款规则，并根据规则构建支付工具配置
        return repayRule(bank, assetId)
                .map(RepayRule::getRepayFront)
                .map(RepayRule.RepayFront::getAliPay)
                .map(source -> PayToolFundConfig.builder()
                        .payType(PayType.ALIPAY_SDK.name())
                        .assetBank(bank)
                        .assetId(assetId)
                        .supported(fundSettle ? source.getSupportedAfterFundSettle() : source.getSupportedBeforeFundSettle())
                        .exposed(fundSettle ? source.getExposedAfterFundSettle() : source.getExposedBeforeFundSettle())
                        .build());

    }


    /**
     * 调用支付宝接口进行支付的配置方法。
     *
     * @param bank 银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @param fundSettle 是否资金结算，用于区分查询的规则。
     * @return 返回支付工具的资金配置信息，可能为空。
     */
    @Override
    public Optional<PayToolFundConfig> aliPayApi(String bank, String assetId, boolean fundSettle) {
        // 查询旧的还款规则，并根据规则构建支付工具配置
        return repayRule(bank, assetId)
                .map(RepayRule::getRepayFront)
                .map(RepayRule.RepayFront::getAliPay)
                .map(source -> PayToolFundConfig.builder()
                        .payType(PayType.ALIPAY_API.name())
                        .assetBank(bank)
                        .assetId(assetId)
                        .supported(fundSettle ? source.getSupportedAfterFundSettle() : source.getSupportedBeforeFundSettle())
                        .exposed(fundSettle ? source.getExposedAfterFundSettle() : source.getExposedBeforeFundSettle())
                        .build());
    }


    /**
     * 根据银行和资产ID获取还款规则
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 还款规则
     */
    @Override
    public RepayRule.RepayFront repayFront(String bank, String assetId) {
        return repayRule(bank, assetId).map(RepayRule::getRepayFront).get();
    }

    /**
     * 是否是轻资产
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 是否是轻资产
     */
    @Override
    public boolean isSeamless(String bank, String assetId) {
        String key = bank + "-" + assetId;
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(key).getAssetsAttribute());
        }
        return false;
    }

    /**
     * 是否是轻资产 v2
     *
     * @param assetBank 银行代码，标识资产所属的银行。
     * @return 是否是轻资产
     */
    @Override
    public boolean isSeamlessV2(String assetBank) {
        Assert.notNull(assetBank, "assetBank 不能为空");

        AssetAttributeEnum assetAttributeEnum = fundsPartnerServiceUtil.getAssetAttributeEnumByBank(assetBank);
        if (assetAttributeEnum == AssetAttributeEnum.UNKNOWN) {
            LOGGER.warn(null, LogPayLoad.of("无法通过资金配置中心判断是否是轻重资产", assetBank));
        }
        return assetAttributeEnum == AssetAttributeEnum.LIGNT_ASSET;
    }

    /**
     * 是否使用双担保
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 是否使用双担保
     */
    @Override
    public boolean isUseDoubleGuarantee(String bank, String assetId) {
        Optional<LendRule> lendRuleOpt = lendRule(bank, assetId);
        return (!lendRuleOpt.isPresent()) ? false : BooleanUtils.isTrue(lendRuleOpt.get().getUseDoubleGuarantee());
    }

    /**
     * 经与资金组李义确认：黑暗期包含起止时间；资金配置中心不应包含任何业务逻辑，只能提供基础配置信息，故是否处于黑暗期的判断只能由业务系统自行实现
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 是否正处于还款黑暗期，默认不在黑暗期
     */
    @Override
    public String repayDarkPeriodBlock(String bank, String assetId) {
        Optional<LendRule.RepaymentDarkPeriod> repaymentDarkPeriod = lendRule(bank, assetId)
                .map(LendRule::getRepaymentDarkPeriod)
                .filter(item -> BooleanUtils.isTrue(item.getDarkPeriod()));
        if (!repaymentDarkPeriod.isPresent()) {
            return null;
        }

        String startTime = repaymentDarkPeriod.get().getDarkStartTime();
        String endTime = repaymentDarkPeriod.get().getDarkEndTime();
        if (StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)) {
            LOGGER.warn(null, String.format("资金配置中心还款黑暗期配置有误: %s - %s", startTime, endTime));
            return null;
        }
        boolean isDarkPeriod = TimeUtils.timeInRange(LocalTime.parse(startTime, DATE_TIME_FORMATTER), LocalTime.parse(endTime, DATE_TIME_FORMATTER));
        if (isDarkPeriod) {
            String msg = String.format("该资金方在%s-%s期间因系统维护暂不支持还款，您可提前还款或在维护时间后还款。", startTime, endTime);
            return msg;
        }
        return null;
    }

    /**
     * 获取所有资金方
     *
     * @return 资金方列表
     */
    @Override
    public Collection<FundsPartner> getFundsPartners() {
        Map<String, FundsPartner> map = getFundsPartnerConfig();
        return map.values();
    }

    /**
     * 获取收益模式
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 收益模式
     */
    @Override
    public RevenueModelModule getRevenueModelModule(String assetBank, String assetId){
        FundConfigBasicConfig basicConfig = getBasicConfig(assetBank,assetId);
        if(basicConfig != null && basicConfig.getRevenueModelModule() != null){
            return basicConfig.getRevenueModelModule();
        }
        return null;
    }

    /**
     * 获取资产属性
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 资产属性
     */
    @Override
    public String getAssetType(String assetBank, String assetId){
        FundsPartner fundsPartner = getFundsPartnerFromWorkshop(assetBank,assetId);
        if(fundsPartner != null){
            return fundsPartner.getAssetsAttribute();
        }
        return null;
    }

    /**
     * 获取还款校验配置区信息
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 还款校验配置区信息
     */
    @Override
    public RepayCheckModule getRepayCheckModule(String assetBank, String assetId){
        FundConfigRepayConfig repayConfig = getRepayConfig(assetBank,assetId);
        if(repayConfig != null && repayConfig.getRepayCheckModule() != null){
            return repayConfig.getRepayCheckModule();
        }
        return null;
    }

    /**
     * 获取还款控制配置区信息
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 还款控制配置区信息
     */
    @Override
    public RepayControlModule getRepayControlModule(String assetBank, String assetId){
        FundConfigRepayConfig repayConfig = getRepayConfig(assetBank,assetId);
        if(repayConfig != null && repayConfig.getRepayControlModule() != null){
            return repayConfig.getRepayControlModule();
        }
        return null;
    }

    /**
     * 查询资金车间配置中的还款配置（新）。
     * 该方法首先检查是否启用了新的还款规则配置日志，如果启用，则记录日志信息。
     * 然后，根据提供的银行和资产ID，从资金车间配置客户端获取相应的还款规则。
     *
     * @param bank 表示银行的标识，用于查询特定银行的还款规则。
     * @param assetId 表示资产的标识，用于查询特定资产的还款规则。
     * @return FundConfigFundRepayRule 类型，表示查询到的还款规则配置。
     */
    @Override
    public FundConfigFundRepayRule queryFundConfigFundRepayRule(String bank, String assetId) {
        // 当还款规则切换配置存在且日志记录开关为真时，记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleNew())) {
            log.info("bank {} assetId {} getRepayRule from fund client new", bank, assetId);
        }
        // 根据提供的银行和资产ID获取还款规则
        return fundWorkshopConfigClient.getFundRepayRule(bank, assetId);
    }

    /**
     * 获取还款配置
     *
     * @param assetBank 资产银行代码
     * @param assetId 资产ID
     * @return FundConfigRepayConfig 还款配置对象
     */
    private FundConfigRepayConfig getRepayConfig(String assetBank, String assetId) {
        // 当还款规则切换配置存在且日志记录开关为真时，记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleOld())) {
            log.info("bank {} assetId {} getRepayRule from fund client", assetBank, assetId);
        }
        // 根据提供的银行和资产ID获取还款规则
        return fundWorkshopConfigClient.getRepayConfig(assetBank, assetId);
    }

    /**
     * 获取还款配置
     */
    private FundsPartner getFundsPartnerFromWorkshop(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getFundsPartnerFromWorkshop(assetBank, assetId);
    }

    /**
     * 获取基础配置
     */
    private FundConfigBasicConfig getBasicConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getBasicConfig(assetBank, assetId);
    }

    private Optional<LendRule> lendRule(String bank, String assetId) {
        String key = bank + "-" + assetId;
        if (configs.getLendRuleMap() != null) {
            return Optional.ofNullable(configs.getLendRuleMap().get(key));
        }
        return Optional.empty();
    }

    /**
     * 根据银行和资产ID获取还款规则。
     *
     * @param bank 银行代码，用于指定还款规则的银行。
     * @param assetId 资产ID，用于指定具体的资产对应的还款规则。
     * @return 返回一个Optional，如果找到对应的还款规则，则包含该规则；否则返回一个空的Optional。
     */
    private Optional<RepayRule> repayRule(String bank, String assetId) {
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleOld())) {
            log.info("bank {} assetId {} getRepayRule from fund config plus", bank, assetId);
        }
        // 生成还款规则的键，格式为"银行代码-资产ID"
        String key = bank + "-" + assetId;
        // 尝试从配置中获取还款规则映射
        Map<String, RepayRule> repayRuleMap = configs.getRepayRuleMap();
        // 如果还款规则映射存在，则根据键获取对应的还款规则，否则返回空Optional
        if (repayRuleMap != null) {
            return Optional.ofNullable(repayRuleMap.get(key));
        }
        return Optional.empty();
    }


    private Map<String, FundsPartner> getFundsPartnerConfig() {
        Map<String, FundsPartner> map = configs.getFundsPartnerConfig();
        if (map == null) {
            return Maps.newHashMap();
        }
        return map;
    }


    /**
     * 获取借款配置
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return FundConfigLendConfig 借款配置
     */
    public FundConfigLendConfig getLendConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getLendConfig(assetBank, assetId);
    }

    /**
     * 获取借款配置-黑暗期配置区
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return DarkPeriodModule 黑暗期配置
     */
    @Override
    public DarkPeriodModule getDarkPeriodModule(String assetBank, String assetId){
        FundConfigLendConfig lendConfig = getLendConfig(assetBank,assetId);
        if(lendConfig != null && lendConfig.getDarkPeriodModule() != null){
            return lendConfig.getDarkPeriodModule();
        }
        return null;
    }

    /**
     * 获取提前结清规则配置-提前结清判断类型
     *
     * @param bank    资金方
     * @param assetId 资金包
     * @return SettlementAdvanceTypeEnum 提前结清判断类型
     */
    @Override
    public SettlementAdvanceTypeEnum getSettlementType(String bank, String assetId){
        Optional<AccountingProcess> accountingProcess = accountingProcess(bank, assetId);
        if(accountingProcess.isPresent()){
            AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = accountingProcess.get().getEarlySettleFeeConfig();
            if(earlySettleFeeConfig != null && earlySettleFeeConfig.getSettlementType() != null){
                return earlySettleFeeConfig.getSettlementType();
            }
        }
        return null;
    }

    /**
     * 获取提前结清规则配置-包含清分提前费用
     *
     * @param productCd 产品cd
     * @param bank      资金方
     * @param assetId   资金包
     * @return Boolean 是否包含清分提前费用
     */
    @Override
    public Boolean checkContainClearEarlyFee(String productCd, String bank, String assetId) {
        if(StringUtils.isNotBlank(productCd) && ANY_REPAY_SET.contains(productCd)){
            return Boolean.FALSE;
        }
        SettlementAdvanceTypeEnum settlementType = getSettlementType(bank, assetId);
        if(SettlementAdvanceTypeEnum.ALL_SETTLE == settlementType){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private Optional<AccountingProcess> accountingProcess(String bank, String assetId) {
        String key = bank + "-" + assetId;
        Map<String, AccountingProcess> accountingProcessMap = configs.getAccountingProcess();
        if (accountingProcessMap != null) {
            return Optional.ofNullable(accountingProcessMap.get(key));
        }
        return Optional.empty();
    }



}
