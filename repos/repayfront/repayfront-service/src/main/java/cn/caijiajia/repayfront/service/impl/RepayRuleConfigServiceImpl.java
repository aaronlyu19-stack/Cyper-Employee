package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineParamElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.constant.SupportTypeEnum;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.DarkPeriod;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.RepayLimitMsg;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.DarkPeriodModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.lendrule.FlexibleRepayMinAmountEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule.RepayFront;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.repayrule.RepayRuleDetail;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchFundNewConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchGrayConfig;
import cn.caijiajia.repayfront.domain.bo.RepayLimitConf;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.factory.RepayRuleQueryFactory;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import cn.caijiajia.repayfront.mapping.RepayRuleMapper;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.service.IRepayRuleQueryService;
import cn.caijiajia.repayfront.util.JsonUtil;
import cn.caijiajia.repayfront.util.ThreadPoolUtil;
import cn.caijiajia.repayfront.util.TimeUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 还款校验规则相关服务实现
 * 查询
 * 映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/13
 */
@Slf4j
@Service
public class RepayRuleConfigServiceImpl implements IRepayRuleConfigService {

    /**
     * 资金配置中心线下还款规则项的key
     */
    private static final String OFFLINE_TAG = "OFFLINE";
    /**
     * 资金配置中心人工扣款规则项的key
     */
    private static final String MANUAL_DEDUCT_TAG = "collectionManualChargeControl";

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private Configs configs;
    @Autowired
    @Qualifier("grayConfigCheckTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RepayRuleQueryFactory repayRuleQueryFactory;
    @Autowired
    private RepayRuleConfigGray repayRuleConfigGray;
    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private IAccountingConfigGather accountingConfigGather;
    /**
     * 根据还款场景对应的校验规则，从资金配置中心或账务车间获取配置。
     * 资金配置的获取依据不同场景有所区别：
     * - 从资金配置中心获取配置时：仅需资金包信息。
     * - 从账务车间获取配置时：需要资金包、产品、渠道组等信息。
     *
     * @param assetBank       资金方标识
     * @param assetId         资金包标识
     * @param repayWay        还款方式
     * @param productCd       产品标识
     * @param channelGroup    渠道组标识
     * @param assetsAttribute 资金属性
     * @param uid             用户id
     * @return 返回资金配置中心的还款校验规则对象，如果无法获取则返回null。
     * @see cn.caijiajia.repayengine.common.enums.RepayWay 还款方式枚举
     */
    @Override
    public RepayRuleBo getRepayRuleByAssetKeyAndRepayWay(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup, String assetsAttribute, String uid) {
        // 从新逻辑查询还款配置
        final RepayRuleBo repayRuleBoFromNew = this.getRepayRule(assetBank, assetId, productCd, channelGroup, repayWay, assetsAttribute, uid);
        if (repayRuleBoFromNew != null) {
            repayRuleBoFromNew.setChangeNewRuleGrayFlag(repayRuleConfigGray.changeNewRuleGrayConfigConf(assetId,uid,repayWay));
            return repayRuleBoFromNew;
        }
        // 从老逻辑查询还款配置,如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleOld())) {
            log.info("assetid {} productCd {} channelGroup {} repayWay {} assetsAttribute {} getRepayRule from fund config plus", assetId, productCd, channelGroup, repayWay, assetsAttribute);
        }

        // 获取并根据资产键（资金方+资金包）获取还款规则，不是随借随还产品的，获取资金配置的还款规则
        Map<String, RepayRule> repayRuleMap = configs.getRepayRuleMap();
        String assetKey = assetBank + "-" + assetId;
        if (repayRuleMap != null) {
            RepayRule repayRule = repayRuleMap.get(assetKey);
            final RepayRuleBo repayRuleBo = getRepayRuleBo(repayRule, repayWay);
            // 异步双读验证
            this.asyncCheck(repayRuleBo, assetBank, assetId, repayWay, productCd, channelGroup, assetsAttribute);
            return repayRuleBo;
        }
        return null;
    }

    /**
     * 获取还款控制模块
     * 使用场景:
     * 1. 账单制还款校验: 当期plan-单期提前提交，时间限制规则(EarlyRepayLimitDays)
     * 2. 账单制还款校验: 当期plan-单期提前提交规则(EarlyRepay)
     * 3. 还款规则配置信息: 当期到期plan-单期提交(EarlyRepay)
     * 4. 还款规则配置信息: 当期plan-单期提前提交，时间限制(EarlyRepayLimitDays)
     * 5. 还款规则配置信息: 当期到期plan-单期提交(ExpireRepay)
     * 6. 还款规则配置信息: 逾期前部分还款(AppBeforePartRepayExceed)
     * 7. 还款规则配置信息: 最后一期的提前结清(ClearEarlyOnlyLastPlan)
     * 8. 还款规则配置信息: 该订单放款日x日内不得还款；对应对客message(RepayLimitMsg)
     *
     * @param assetBank 银行
     * @param assetId   资金包
     * @param uid       用户id
     * @return
     */
    @Override
    public RepayControlModule getRepayControlModule(String assetBank, String assetId, String uid) {
        final boolean repayControlModuleSwitchAccountingConfigConf = repayRuleConfigGray.repayControlModuleSwitchAccountingConfigConf(assetId, uid);
        if (BooleanUtils.isTrue(repayControlModuleSwitchAccountingConfigConf)) {
            RepayControlModule repayControlModule = new RepayControlModule();
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            if (repayRuleOnline != null) {
                repayControlModule.setEarlyRepay(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectBoolean(repayRuleOnline.getEarlyRepay()));
                repayControlModule.setEarlyRepayLimitDays(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectInteger(repayRuleOnline.getEarlyRepayLimitDays()));
                repayControlModule.setExpireRepay(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectBoolean(repayRuleOnline.getExpireRepay()));
                repayControlModule.setAppBeforePartRepayExceed(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectBoolean(repayRuleOnline.getAppBeforePartRepayExceed()));
                repayControlModule.setClearEarlyOnlyLastPlan(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectBoolean(repayRuleOnline.getClearEarlyOnlyLastPlan()));
                RepayLimitMsg repayLimitMsg = new RepayLimitMsg();
                repayLimitMsg.setDay(RepayRuleMapper.INSTANCE.convertOnlineRepayLimitDays(repayRuleOnline.getRepayLimitDay()));
                repayControlModule.setRepayLimitMsg(repayLimitMsg);
            }
            return repayControlModule;
        }
        return fundConfigGather.getRepayControlModule(assetBank, assetId);
    }

    /**
     * 获取还款前置校验模块
     * 使用场景:
     * 1. 还款规则配置信息: 对资结清前是否支持兜底扣(FundSettlePocketDeduction)
     * 2. 支付工具校验策略入参: 对资结清前是否支持兜底扣(FundSettlePocketDeduction)
     * 3. 还款校验规则策略入参: 对资结清前是否支持兜底扣(FundSettlePocketDeduction)
     *
     * @param assetBank 银行
     * @param assetId   资金包
     * @param uid       用户id
     * @return
     */
    @Override
    public RepayCheckModule getRepayCheckModule(String assetBank, String assetId, String uid) {
        final boolean repayCheckModuleSwitchAccountingConfigConf = repayRuleConfigGray.repayCheckModuleSwitchAccountingConfigConf(assetBank,assetId, uid);
        RepayCheckModule repayCheckModule = new RepayCheckModule();
        if (BooleanUtils.isTrue(repayCheckModuleSwitchAccountingConfigConf)) {
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            if (repayRuleOnline != null) {
                repayCheckModule.setFundSettlePocketDeduction(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectReversalBoolean(repayRuleOnline.getFundSettlePocketDeduction()));
            }
            return repayCheckModule;
        }
        //以下为轻资产逻辑，读资金配置新还款环节
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigGather.queryFundConfigFundRepayRule(assetBank, assetId);
        if(fundConfigFundRepayRule != null){
            repayCheckModule.setFundSettlePocketDeduction(RepayRuleMapper.INSTANCE.convertFundConfigParamElementObjectReversalBoolean(fundConfigFundRepayRule.getRoutingInvokeJudgeRuleModule()));
        }
        return repayCheckModule;
    }

    /**
     * 获取还款前置校验模块
     * 使用场景:
     * 1. 校验灵活还款业务的特殊配置: 还款校验-灵活还款剩余本金最小金额(flexibleRepayRemainPrincipalMinAmount)
     * 2. 校验灵活还款业务的特殊配置: 还款校验-灵活还款还款最小金额(flexibleRepayMinAmount)
     *
     * @param bank    银行
     * @param assetId 资金包
     * @param uid     用户id
     * @return
     */
    @Override
    public RepayFront repayFront(String bank, String assetId, String uid) {
        final boolean freeRepaySwitchAccountingConfigConf = repayRuleConfigGray.freeRepaySwitchAccountingConfigConf(assetId, uid);
        if (BooleanUtils.isTrue(freeRepaySwitchAccountingConfigConf)) {
            RepayRule.RepayFront repayFront = new RepayRule.RepayFront();
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            if (repayRuleOnline != null) {
                repayFront.setFlexibleRepayMinAmount(Optional.ofNullable(repayRuleOnline.getFlexibleRepayMinAmount().getOnlineStringValue()).map(FlexibleRepayMinAmountEnum::valueOf).orElse(null));
                repayFront.setFlexibleRepayRemainPrincipalMinAmount(repayRuleOnline.getFlexibleRepayRemainPrincipalMinAmount().getOnlineDecimalValue());
            }
            return repayFront;
        }
        return fundConfigGather.repayFront(bank, assetId);
    }

    /**
     * 微信支付配置
     * 使用场景:
     * 1. 支付工具校验: 是否支持微信支付配置(wechatPay)
     * 2. 支付工具校验策略入参: 是否支持微信支付配置(wechatPay)
     *
     * @param bank       银行
     * @param assetId    资金包
     * @param fundSettle 资方是否结清
     * @param uid        用户id
     * @return
     */
    @Override
    public Optional<PayToolFundConfig> weChatPay(String bank, String assetId, boolean fundSettle, String uid) {
        // 新资金配置开关判断，如果开启，则根据新的资金配置规则查询并构建支付工具配置
        if (BooleanUtils.isTrue(repayRuleConfigGray.repayToolSwitchAccountingConfigConf(assetId, uid))) {
            // 查询线上账务车间配置
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            return Optional.ofNullable(repayRuleOnline)
                    .map(source -> PayToolFundConfig.builder()
                            .payType(PayType.WECHAT_PAY.name())
                            .assetBank(bank)
                            .assetId(assetId)
                            .supported(SupportTypeEnum.SUPPORT.equals(source.getSupportWeChatRepay().getOnlineSupportType()))
                            .exposed(configs.getAliPaySdkBattleAssetIdList().contains(assetId) ? Boolean.FALSE : SupportTypeEnum.SUPPORT.equals(source.getSupportWeChatRepay().getOnlineSupportType()))
                            .build());
        }
        return fundConfigGather.weChatPay(bank, assetId, fundSettle);
    }

    /**
     * 支付宝支付配置
     * 使用场景:
     * 1. 支付工具校验: 是否支持支付宝支付配置(aliPay)
     * 2. 支付工具校验策略入参: 是否支持支付宝支付配置(aliPay)
     *
     * @param bank       银行
     * @param assetId    资金包
     * @param fundSettle 资方是否结清
     * @param uid        用户id
     * @return
     */
    @Override
    public Optional<PayToolFundConfig> aliPaySdk(String bank, String assetId, boolean fundSettle, String uid) {
        // 新资金配置开关判断，如果开启，则根据新的资金配置规则查询并构建支付工具配置
        if (BooleanUtils.isTrue(repayRuleConfigGray.repayToolSwitchAccountingConfigConf(assetId, uid))) {
            // 查询资金配置的还款规则(新)
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            return Optional.ofNullable(repayRuleOnline)
                    .map(source -> PayToolFundConfig.builder()
                            .payType(PayType.ALIPAY_SDK.name())
                            .assetBank(bank)
                            .assetId(assetId)
                            .supported(SupportTypeEnum.SUPPORT.equals(source.getSupportAliRepay().getOnlineSupportType()))
                            .exposed(SupportTypeEnum.SUPPORT.equals(source.getSupportAliRepay().getOnlineSupportType()))
                            .build());
        }
        return fundConfigGather.aliPaySdk(bank, assetId, fundSettle);
    }

    /**
     * 支付宝支付配置
     * 使用场景:
     * 1. 支付工具校验: 是否支持支付宝支付配置(aliPay)
     * 2. 支付工具校验策略入参: 是否支持支付宝支付配置(aliPay)
     *
     * @param bank       银行
     * @param assetId    资金包
     * @param fundSettle 资方是否结清
     * @param uid        用户id
     * @return
     */
    @Override
    public Optional<PayToolFundConfig> aliPayApi(String bank, String assetId, boolean fundSettle, String uid) {
        // 新资金配置开关判断，如果开启，则根据新的资金配置规则查询并构建支付工具配置
        if (BooleanUtils.isTrue(repayRuleConfigGray.repayToolSwitchAccountingConfigConf(assetId, uid))) {
            // 查询资金配置的还款规则(新)
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            return Optional.ofNullable(repayRuleOnline)
                    .map(source -> PayToolFundConfig.builder()
                            .payType(PayType.ALIPAY_API.name())
                            .assetBank(bank)
                            .assetId(assetId)
                            .supported(SupportTypeEnum.SUPPORT.equals(source.getSupportAliRepay().getOnlineSupportType()))
                            .exposed(SupportTypeEnum.SUPPORT.equals(source.getSupportAliRepay().getOnlineSupportType()))
                            .build());
        }
        return fundConfigGather.aliPayApi(bank, assetId, fundSettle);
    }

    @Override
    public String repayDarkPeriodBlock(String bank, String assetId, String uid) {
        if (BooleanUtils.isTrue(repayRuleConfigGray.repayDarkPeriodSwitchAccountingConfigConf(bank,assetId, uid))) {
            final DarkPeriodModule darkPeriodModule = this.getDarkPeriodModule(bank, assetId, uid);
            if (darkPeriodModule == null || darkPeriodModule.getRepaymentDarkPeriod() == null) {
                return null;
            }
            String startTime = darkPeriodModule.getRepaymentDarkPeriod().getDarkStartTime();
            String endTime = darkPeriodModule.getRepaymentDarkPeriod().getDarkEndTime();
            if (StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)) {
                log.warn("资金配置中心还款黑暗期配置有误: {} - {}", startTime, endTime);
                return null;
            }
            boolean isDarkPeriod = TimeUtils.timeInRange(LocalTime.parse(startTime, DATE_TIME_FORMATTER), LocalTime.parse(endTime, DATE_TIME_FORMATTER));
            if (isDarkPeriod) {
                return String.format("该资金方在%s-%s期间因系统维护暂不支持还款，您可提前还款或在维护时间后还款。", startTime, endTime);
            }
            return null;
        }
        return fundConfigGather.repayDarkPeriodBlock(bank, assetId);
    }

    @Override
    public DarkPeriodModule getDarkPeriodModule(String assetBank, String assetId, String uid) {
        // 新资金配置开关判断，如果开启，则根据新的资金配置规则查询并构建还款黑暗期
        if (BooleanUtils.isTrue(repayRuleConfigGray.repayDarkPeriodSwitchAccountingConfigConf(assetBank,assetId, uid))) {
            DarkPeriodModule darkPeriodModule = new DarkPeriodModule();
            // 查询资金配置的还款规则(新)
            final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, Constants.CHANNEL_DEFAULT_DIMENSION_VAL, RepayWay.MANUAL_REPAY);
            if (repayRuleOnline != null) {
                DarkPeriod repaymentDarkPeriod = new DarkPeriod();
                repaymentDarkPeriod.setDarkPeriod(Optional.ofNullable(repayRuleOnline.getRepaymentDarkPeriod()).map(RepayRuleOnlineParamElementObject::getOnlineBooleanValue).orElse(null));
                repaymentDarkPeriod.setDarkStartTime(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectString(repayRuleOnline.getRepaymentDarkPeriodStart()));
                repaymentDarkPeriod.setDarkEndTime(RepayRuleMapper.INSTANCE.convertOnlineParamElementObjectString(repayRuleOnline.getRepaymentDarkPeriodEnd()));
                darkPeriodModule.setRepaymentDarkPeriod(repaymentDarkPeriod);
            }
            return darkPeriodModule;
        }
        return fundConfigGather.getDarkPeriodModule(assetBank, assetId);
    }

    /**
     * 获取指定模块的还款检查配置规则
     *
     * @param repayRule 资金配置中心还款规则
     * @param repayWay  还款方式
     * @see cn.caijiajia.repayengine.common.enums.RepayWay
     */
    private RepayRuleBo getRepayRuleBo(RepayRule repayRule, RepayWay repayWay) {
        if (repayRule == null) {
            return null;
        }
        String specialKey = mappingFundConfigItem(repayWay);
        Map<String, RepayRuleDetail> repayRuleDetailMap = repayRule.getRepayRuleDetails();
        // 线下、人工扣款还款规则读取
        if (MapUtils.isNotEmpty(repayRuleDetailMap) && repayRuleDetailMap.get(specialKey) != null) {
            RepayRuleDetail repayRuleDetail = repayRuleDetailMap.get(specialKey);
            RepayRuleBo repayRuleBo = modelMapper.map(repayRuleDetail, RepayRuleBo.class);
            // 有还款中分期，是否支持再次提交 默认不支持
            if (repayRuleBo.getStageInPayment() == null) {
                repayRuleBo.setStageInPayment(true);
            }
            // 资金包是否结束 默认是false，当为true时将规则置空即达到不校验的规则效果
            if (repayRuleBo.getFundPackageIsEnded() == null) {
                repayRuleBo.setFundPackageIsEnded(true);
            }
            if (repayWay != null && RepayWay.isAoOffline(repayWay) && BooleanUtils.isNotTrue(repayRuleBo.getFundPackageIsEnded())) {
                return null;
            }
            if (repayRuleDetail.getRepayLimitMsg() != null) {
                repayRuleBo.setRepayLimit(RepayLimitConf.builder()
                        .limitDays(repayRuleDetail.getRepayLimitMsg().getLimitDays())
                        .message(repayRuleDetail.getRepayLimitMsg().getMessage())
                        .build());
            }
            return repayRuleBo;
        }
        //线上 还款规则读取
        RepayRuleBo repayRuleBo = null;
        if (repayWay == null || RepayWay.isManualRepay(repayWay)) {
            repayRuleBo = assembleRepayRuleBo(repayRule);
            if (repayRule.getRepayLimitMsg() != null) {
                repayRuleBo.setRepayLimit(RepayLimitConf.builder()
                        .limitDays(repayRule.getRepayLimitMsg().getLimitDays())
                        .message(repayRule.getRepayLimitMsg().getMessage())
                        .build());
            }
        }
        return repayRuleBo;
    }

    private RepayRuleBo assembleRepayRuleBo(RepayRule repayRule) {
        RepayRuleBo repayRuleBo = modelMapper.map(repayRule, RepayRuleBo.class);
        if (repayRule.getRepayFront() != null) {
            RepayFront repayFront = repayRule.getRepayFront();
            repayRuleBo.setSupportPartRepayByNormalRepay(repayFront.getSupportPartRepayByNormalRepay());
            repayRuleBo.setSupportPartRepayByOverdueRepay(repayFront.getSupportPartRepayByOverdueRepay());
            if (repayFront.getRepayProcess() != null) {
                RepayFront.RepayProcess repayProcess = repayFront.getRepayProcess();
                repayRuleBo.setBlockRepayBeforeDockingIncomeSuccess(repayProcess.getBlockRepayBeforeDockingIncomeSuccess());
                repayRuleBo.setBlockPartRepayClaimed(repayProcess.getBlockPartRepayClaimed());
                repayRuleBo.setBlockPartRepayUnclaimed(repayProcess.getBlockPartRepayUnclaimed());
            }
        }
        return repayRuleBo;
    }

    /**
     * 根据还款方式映射资金配置还款检查部分的key
     *
     * @param repayWay 还款方式
     * @see cn.caijiajia.repayengine.common.enums.RepayWay
     */
    private String mappingFundConfigItem(RepayWay repayWay) {
        if (repayWay == null) {
            return null;
        }
        if (RepayWay.isAoOffline(repayWay)) {
            return OFFLINE_TAG;
        }
        if (RepayWay.isManualDeduct(repayWay)) {
            return MANUAL_DEDUCT_TAG;
        }
        return null;
    }

    /**
     * 获取还款规则
     *
     * @param assetBank       资产银行代码
     * @param assetId         资产ID
     * @param productCd       产品编码
     * @param channelGroup    渠道组
     * @param repayWay        还款方式
     * @param assetsAttribute 资产属性
     * @param uid             用户ID
     * @return RepayRuleBo 还款规则对象，如果在灰度测试中则返回相应的还款规则，否则返回null
     */
    private RepayRuleBo getRepayRule(String assetBank, String assetId, String productCd, String channelGroup, RepayWay repayWay, String assetsAttribute, String uid) {
        // 根据资产属性决定调用哪个灰度配置接口
        RepayWay actualRepayWay = ObjectUtils.defaultIfNull(repayWay, RepayWay.MANUAL_REPAY);
        Boolean inGrayFromAccountingConfig = repayRuleConfigGray.getRepayRuleFromAccountingConfigGray(assetId, actualRepayWay, assetsAttribute, uid);
        Boolean inGrayFromFundConfigNew = repayRuleConfigGray.getRepayRuleFromFundConfigNewGray(assetId, assetsAttribute, uid);
        // 如果在灰度测试中，则查询并返回还款规则
        if (BooleanUtils.isTrue(inGrayFromAccountingConfig) || BooleanUtils.isTrue(inGrayFromFundConfigNew)) {
            final Optional<IRepayRuleQueryService> repayRuleQueryService = repayRuleQueryFactory.getRepayRuleQueryService(actualRepayWay, assetsAttribute);
            if (repayRuleQueryService.isPresent()) {
                return repayRuleQueryService.get().getRepayRule(assetBank, assetId, actualRepayWay, productCd, channelGroup);
            }
        }
        return null;
    }

    /**
     * 异步对比验证
     * 根据配置和资金包灰度灰度进行异步对比验证
     * 该方法分别对重资产和轻资产进行异步检查。
     *
     * @param repayRuleBo     原还款规则对象，包含还款相关的规则信息
     * @param bank            银行代码，标识资金的来源银行
     * @param assetId         资金包ID，唯一标识一个资金包
     * @param repayWay        还款方式，定义了还款的具体方式
     * @param productCd       产品代码，标识这是一个什么样的产品（例如：贷款产品）
     * @param channelGroup    渠道组，标识通过哪个渠道组进行的交易
     * @param assetsAttribute 资产属性，用于进一步描述资产的特性或状态
     */
    private void asyncCheck(RepayRuleBo repayRuleBo, String bank, String assetId, RepayWay repayWay, String productCd, String channelGroup, String assetsAttribute) {
        final RepayRuleBo sourceRepayRuleBo = JSONObject.parseObject(JSONObject.toJSONString(repayRuleBo), RepayRuleBo.class);
        RepayWay actualRepayWay = ObjectUtils.defaultIfNull(repayWay, RepayWay.MANUAL_REPAY);
        // 异步检查重资产
        this.asyncCheckHeavyAsset(sourceRepayRuleBo, bank, assetId, actualRepayWay, productCd, channelGroup, assetsAttribute);
        // 异步检查轻资产
        this.asyncCheckLightAsset(sourceRepayRuleBo, bank, assetId, actualRepayWay, productCd, channelGroup, assetsAttribute);
    }

    /**
     * 异步对比验证还款规则的准确性。
     * 仅当资金包为轻资产且配置启用了异步对比验证时执行，通过比较还款规则确认规则是否一致。
     *
     * @param repayRuleBo     原还款规则对象，包含当前的还款规则信息。
     * @param bank            银行代码，标识资金来源。
     * @param assetId         资金包ID，用于标识具体的资金包。
     * @param repayWay        还款方式，指定还款的具体方式。
     * @param productCd       产品代码，标识贷款产品。
     * @param channelGroup    渠道组，标识贷款申请的来源渠道。
     * @param assetsAttribute 资产属性，用于判断是否为轻资产。
     */
    private void asyncCheckLightAsset(RepayRuleBo repayRuleBo, String bank, String assetId, RepayWay repayWay, String productCd, String channelGroup, String assetsAttribute) {
        // 获取并检查是否启用了异步对比验证配置
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleConfigGray.getRepayRuleFromFundConfigNewCheckGray(assetId, assetsAttribute)) {
            ThreadPoolUtil.samplingExecute(taskExecutor, repayRuleSwitchFundNewConf.getAsyncCheckLightAssetProbability(), repayRuleSwitchFundNewConf.getAsyncCheckLightAssetWeight(),
                    () -> {
                        // 对比当前规则与资金包配置的还款规则是否一致
                        final Optional<IRepayRuleQueryService> repayRuleQueryService = repayRuleQueryFactory.getRepayRuleQueryService(repayWay, assetsAttribute);
                        if (repayRuleQueryService.isPresent()) {
                            final RepayRuleBo repayRule = repayRuleQueryService.get().getRepayRule(bank, assetId, repayWay, productCd, channelGroup);
                            final boolean equals = JsonUtil.areEqual(repayRuleBo, repayRule, repayRuleSwitchFundNewConf.getLightAssetRepayRuleInvalidFields());
                            // 记录异步对比验证的结果到日志
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("date", new Date());
                            jsonObject.put("bizKey", Constants.METRIC_REPAY_RULE_SWITCH_FUND_NEW_CHECK_RESULT);
                            jsonObject.put("desc", "metric_repay_rule_switch_fund_new_check_result");
                            jsonObject.put("caller", ParameterThreadLocal.getRequester());
                            jsonObject.put("requestId", ParameterThreadLocal.getRequestId());
                            jsonObject.put("checkResult", equals);
                            jsonObject.put("repayWay", Optional.ofNullable(repayWay).map(RepayWay::name).orElse(null));
                            jsonObject.put("assetId", assetId);
                            jsonObject.put("productCd", productCd);
                            jsonObject.put("channelGroup", channelGroup);
                            jsonObject.put("assetsAttribute", assetsAttribute);
                            MetricsLogger.logJson(Constants.METRIC_REPAY_RULE_SWITCH_FUND_NEW_CHECK_RESULT, jsonObject);
                        }
                    });
        }
    }

    /**
     * 异步对比验证
     * 根据配置和资金包灰度灰度进行还款规则的验证
     *
     * @param repayRuleBo     原还款规则对象
     * @param assetId         资金包ID
     * @param repayWay        还款方式
     * @param productCd       产品代码
     * @param channelGroup    资产组
     * @param assetsAttribute 资产属性，用于判断是否轻资产
     */
    private void asyncCheckHeavyAsset(RepayRuleBo repayRuleBo, String bank, String assetId, RepayWay repayWay, String productCd, String channelGroup, String assetsAttribute) {
        final RepayRuleSwitchGrayConfig repayRuleSwitchGrayConfig = repayRuleConfigGray.getRepayRuleFromAccountingConfigCheckGray(assetId, repayWay, assetsAttribute);
        // 检查是否启用了异步对比验证
        if (repayRuleSwitchGrayConfig != null) {
            // 使用线程池执行异步对比验证任务
            ThreadPoolUtil.samplingExecute(taskExecutor, repayRuleSwitchGrayConfig.getProbability(), repayRuleSwitchGrayConfig.getWeight(),
                    () -> {
                        // 对比还款规则
                        final Optional<IRepayRuleQueryService> repayRuleQueryService = repayRuleQueryFactory.getRepayRuleQueryService(repayWay, assetsAttribute);
                        if (repayRuleQueryService.isPresent()) {
                            final RepayRuleBo repayRule = repayRuleQueryService.get().getRepayRule(bank, assetId, repayWay, productCd, channelGroup);
                            final boolean equals = JsonUtil.areEqual(repayRuleBo, repayRule, repayRuleSwitchGrayConfig.getRepayRuleInvalidFields());
                            // 记录异步对比验证的日志
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("date", new Date());
                            jsonObject.put("bizKey", Constants.METRIC_REPAY_RULE_SWITCH_ACCOUNTING_CHECK_RESULT);
                            jsonObject.put("desc", "metric_repay_rule_switch_accounting_check_result");
                            jsonObject.put("caller", ParameterThreadLocal.getRequester());
                            jsonObject.put("requestId", ParameterThreadLocal.getRequestId());
                            jsonObject.put("checkResult", equals);
                            jsonObject.put("repayWay", repayRuleSwitchGrayConfig.getRepayWay());
                            jsonObject.put("assetId", assetId);
                            jsonObject.put("productCd", productCd);
                            jsonObject.put("channelGroup", channelGroup);
                            jsonObject.put("assetsAttribute", assetsAttribute);
                            MetricsLogger.logJson(Constants.METRIC_REPAY_RULE_SWITCH_ACCOUNTING_CHECK_RESULT, jsonObject);
                        }
                    });
        }
    }
}
