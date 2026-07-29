package cn.caijiajia.fundcore.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundDeductionMerchantNoConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.RepayPlanModule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.ProtocolParamReq;
import cn.caijiajia.bankgateway.common.resp.ProtocolParamResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfig;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.calfeeconfig.SettlementConfig;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.calfeeconfig.SettlementRulesConfig;
import cn.caijiajia.fundconfig.feignclient.FundConfigFeignClient;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.utils.LocalDateUtils;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.RepayCheckEnum.PUSH_INCOME_AFTER_MARGIN;
import static cn.caijiajia.fundcore.util.DateUtils.date2LocalDate;
import static cn.caijiajia.fundcore.util.DateUtils.date2LocalDateTime;

/**
 * 资金配置中心取值公共类
 */
@Slf4j
@Service
public class FundConfigService {

    @Autowired
    private FundConfigs fundConfigs;
    @Autowired
    private IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;

    @Autowired
    private FundConfigFeignClient fundConfigFeignClient;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    protected static String getConfigKey(String bank, String assetId) {
        if (StringUtils.isBlank(bank)) {
            log.warn("获取配置缺失bank字段");
            return null;
        }
        return new StringBuilder(bank).append("-").append(Optional.ofNullable(assetId).orElse(bank)).toString();
    }

    public FundsPartner getFundsPartner(String bank, String assetId) {
        FundsPartner fundsPartner = fundConfigs.getFundsPartnerMap().get(getConfigKey(bank, assetId));
        if (fundsPartner == null) {
            return getFundsPartner(bank);
        }
        return fundsPartner;
    }

    public FundsPartner getFundsPartner(String bank) {
        Optional<Map.Entry<String, FundsPartner>> fundsPartnerEntry = fundConfigs.getFundsPartnerMap().entrySet().stream().filter(entry -> {
            String[] configKey = entry.getKey().split("-");
            if (configKey[0].equals(bank)) {
                return true;
            }
            return false;
        }).findFirst();
        if (fundsPartnerEntry.isPresent()) {
            return fundsPartnerEntry.get().getValue();
        }
        return null;
    }

    /**
     * 根据bank获取已生效的第一个资金包配置
     * @param bank
     * @return
     */
    public FundsPartner getEffectiveFundsPartner(String bank) {
        Optional<Map.Entry<String, FundsPartner>> fundsPartnerEntry = fundConfigs.getFundsPartnerMap().entrySet().stream().filter(entry -> {
            String[] configKey = entry.getKey().split("-");
            return configKey[0].equals(bank) && entry.getValue().isTotalSwitch();
        }).findFirst();
        return fundsPartnerEntry.map(entry -> entry.getValue()).orElse(null);
    }


    public LendRule getLendRuleConfig(String bank, String assetId) {
        return fundConfigs.getLendRule().entrySet().stream()
                .filter(entry -> entry.getKey().equals(String.join("-", bank, assetId)))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    public RepayRule getRepayRuleConfig(String bank, String assetId) {
        return fundConfigs.getRepayRule().entrySet().stream()
                .filter(entry -> entry.getKey().equals(String.join("-", bank, assetId)))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * 算费率配置信息
     *
     * @param bank
     * @param assetId
     * @return
     */
    public CalfeeConfig getCalFeeConfig(String bank, String assetId) {
        CalfeeConfigV2 calfeeConfigV2 = fundConfigs.getCalfeeConfigV2Map().entrySet().stream()
                .filter(entry -> entry.getKey().equals(String.join("-", bank, assetId)))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
        if (calfeeConfigV2 == null || CollectionUtils.isEmpty(calfeeConfigV2.getCalfeeConfigList())) {
            return null;
        }
        return calfeeConfigV2.getCalfeeConfigList()
                .stream()
                .sorted(Comparator.comparing(CalfeeConfig::getEffectiveDate).reversed())
                .filter(config -> DateUtils.compareDate(DateUtils.stringToDate(config.getEffectiveDate(), "yyyy-MM-dd"), new Date()) < 0)
                .findFirst()
                .orElse(null);
    }

    public Integer getRepayGracePeriod(String bank, String assetId) {

        try {
            SettlementRulesConfig settlementRulesConfig = Optional.ofNullable(getCalFeeConfig(bank, assetId))
                    .map(CalfeeConfig::getSettlementRulesConfig)
                    .orElse(null);
            if (settlementRulesConfig == null || settlementRulesConfig.getOverdueRepayCalfeeConfig() == null) {
                return null;
            }
            return Optional.ofNullable(settlementRulesConfig.getOverdueRepayCalfeeConfig().getOverdueGracePeriod())
                    .orElse(null);
        } catch (Exception e) {
            log.warn("获取还款黑暗期异常,{},{}", bank, assetId, e);
            return null;
        }
    }

    public Integer getCompensationDay(String bank, String assetId) {

        try {
            String HAS_CONDITION = "1";
            CalfeeConfig calFeeConfig = getCalFeeConfig(bank, assetId);
            SettlementConfig settlementConfig = Optional.ofNullable(calFeeConfig.getSettlementRulesConfig()).map(SettlementRulesConfig::getSettlementConfig).orElse(null);
            boolean compensationFlag = Optional.ofNullable(settlementConfig).map(SettlementConfig::getSupportOverdueCompensation).orElse(false);
            if (HAS_CONDITION.equals(calFeeConfig.getCompensationCondition()) || compensationFlag) {
                return Integer.valueOf(calFeeConfig.getCompensationTime().getOverDueTime());
            }
            return null;
        } catch (Exception e) {
            log.warn("获取代偿天数异常,{},{}", bank, assetId, e);
            return null;
        }
    }

    /**
     * 征信宽容期
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 征信宽容期
     */
    public Integer getCreditTolerancePeriod(String bank, String assetId) {
        return Optional.ofNullable(getRepayRuleConfig(bank, assetId))
                .map(RepayRule::getCreditTolerancePeriod)
                .orElse(null);
    }

    /**
     * 切扣天数
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 切扣天数
     */
    @Deprecated
    public Integer getGracePeriod(String bank, String assetId) {
        return Optional.ofNullable(getRepayRuleConfig(bank, assetId))
                .map(RepayRule::getGracePeriod)
                .orElse(null);
    }

    /**
     * 切扣天数
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 切扣天数
     */
    public Integer getGracePeriodV2(String bank, String assetId) {
        return Optional.ofNullable(getFundConfigFundRepayRule(bank, assetId))
                .map(FundConfigFundRepayRule::getCompensatoryRepurchaseRuleModule)
                .map(CompensatoryRepurchaseRuleModule::getCutDeductIntervalDays)
                .orElse(null);
    }

    /**
     * 是否只支持储蓄卡，主要用于判断放款时候判断是否需要换卡
     *
     * @param bank
     * @param assetId
     * @return true false
     */
    public boolean isOnlySupportDebit(String bank, String assetId) {
        LendRule lendRule = getLendRuleConfig(bank, assetId);
        if (StringUtils.isEmpty(lendRule.getBankCardType())) {
            return false;
        }

        JSONArray cardTypes = JSONArray.parseArray(lendRule.getBankCardType());
        // 如果两个卡都支持，就返回false
        if (cardTypes.contains(CardType.DEBIT.name().toLowerCase())
                && cardTypes.contains(CardType.CREDIT.name().toLowerCase())) {
            return false;
        }

        return cardTypes.contains(CardType.DEBIT.name().toLowerCase());
    }

    /**
     * 获取算费配置中，项目结束时间
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 项目结束时间
     */
    public Date getProjectEndTime(String bank, String assetId) {
        String projectEndTime = Optional.ofNullable(getCalFeeConfig(bank, assetId))
                .map(CalfeeConfig::getProjectEndTime).orElse(null);
        if (StringUtils.isBlank(projectEndTime)) {
            return null;
        }
        return DateUtils.stringToDate(projectEndTime, "yyyy-MM-dd");
    }

    /**
     * 指定时间 >= 项目结束时间
     *
     * @param bank    资方
     * @param assetId 资金包
     * @param time    指定时间
     * @return 指定时间 >= 项目结束时间：true-是，false-否
     */
    public boolean isEqualOrAfterProjectEndTime(String bank, String assetId, @NonNull Date time) {
        Date projectEndTime = getProjectEndTime(bank, assetId);
        if (Objects.isNull(projectEndTime)) {
            return false;
        }
        return time.compareTo(projectEndTime) >= 0;
    }

    /**
     * 校验是否是轻资产
     *
     * @param bank
     * @param assetId
     * @return
     */
    public boolean ifLightAsset(String bank, String assetId) {
        FundsPartner fundsPartner = getFundsPartner(bank, assetId);
        if (fundsPartner == null) {
            return false;
        }
        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
        if (AssetAttributeEnum.LIGNT_ASSET.equals(code)) {
            return true;
        }
        return false;

    }

    /**
     * 校验是否是重资产
     *
     * @param bank
     * @param assetId
     * @return
     */
    public boolean ifHeavyAsset(String bank, String assetId) {
        FundsPartner fundsPartner = getFundsPartner(bank, assetId);
        if (fundsPartner == null) {
            return true;
        }
        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
        if (AssetAttributeEnum.HEAVY_ASSET.equals(code)) {
            return true;
        }
        return false;

    }

    /**
     * 校验是否是轻资产
     *
     * @param bank
     * @return
     */
    public boolean ifLightAsset(String bank) {
        FundsPartner fundsPartner = getFundsPartner(bank);
        if (fundsPartner == null) {
            return false;
        }
        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
        if (AssetAttributeEnum.LIGNT_ASSET.equals(code)) {
            return true;
        }
        return false;

    }

    public Integer getGracePeriod(RepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getRepayRuleConfig(bank, assetId);
        }
        return repayRule.getGracePeriod();
    }

    public Integer getGracePeriodV2(FundConfigFundRepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getFundConfigFundRepayRule(bank, assetId);
        }
        return repayRule.getCompensatoryRepurchaseRuleModule().getCutDeductIntervalDays();
    }

    /**
     * 信息流推送截止日期
     *
     * @param repayRule
     * @param bank
     * @param assetId
     * @return
     */
    public Integer getIncomePushDeadlineIntervalDays(FundConfigFundRepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getFundConfigFundRepayRule(bank, assetId);
        }
        return repayRule.getFundIncomePushRuleModule().getIncomePushDeadlineIntervalDays();
    }

    /**
     * 信息流推送截止时间
     *
     * @param repayRule
     * @param bank
     * @param assetId
     * @return
     */
    public String getIncomePushDeadlineTime(FundConfigFundRepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getFundConfigFundRepayRule(bank, assetId);
        }
        return repayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime();
    }

    public String getGracePeriodTime(RepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getRepayRuleConfig(bank, assetId);
        }
        return repayRule.getGracePeriodTime();
    }

    public String getGracePeriodTimeV2(FundConfigFundRepayRule fundConfigFundRepayRule, String bank, String assetId) {
        if (fundConfigFundRepayRule == null) {
            fundConfigFundRepayRule = getFundConfigFundRepayRule(bank, assetId);
        }
        // 切扣时间
        return fundConfigFundRepayRule.getCompensatoryRepurchaseRuleModule().getCutDeductTime();
    }


    public Integer getClaimDay(RepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getRepayRuleConfig(bank, assetId);
        }
        return repayRule.getClaimDay();
    }

    public Integer getClaimDayV2(FundConfigFundRepayRule repayRule, String bank, String assetId) {
        if (repayRule == null) {
            repayRule = getFundConfigFundRepayRule(bank, assetId);
        }
        return repayRule.getCompensatoryRepurchaseRuleModule().getRepurchaseDays();
    }

    /**
     * 这边获取债转后，客户结清了的订单，资方需要知道客户的还款信息，所以做推送信息流的操作
     *
     */
    public List<StagePlan> getDebtRepayPlan(StageOrder order, List<StagePlan> stagePlans,
                                            IncomeNotify incomeNotify, List<String> checkItems) {
        String bank = order.getFund();
        String assetId = order.getAssetId();
        List<StagePlan> stagePlanList = new ArrayList<>();
        RepayRule repayRule = getRepayRuleConfig(bank, assetId);
        // 切扣天数
        Integer gracePeriod = getGracePeriod(repayRule, bank, assetId);
        if (Objects.nonNull(gracePeriod)) {
            personalizedServiceFactory.filterIsMarginPlanPersonalizedHandler(bank, stagePlans, gracePeriod, incomeNotify);
            stagePlanList.addAll(stagePlans.stream().filter(v -> {
                if (checkItems.contains(PUSH_INCOME_AFTER_MARGIN.name())) {
                    return isMargin(v, gracePeriod, incomeNotify.getRepaymentDate());
                }
                boolean isPayoff = Objects.equals(StagePlanStatusEnum.PAY_OFF.name(), v.getFundStatus()) || (v.getIsMargin() != null && v.getIsMargin());
                return isPayoff || isMargin(v, gracePeriod, incomeNotify.getRepaymentDate());
            }).collect(Collectors.toList()));
        }

        // 回购不推信息流
        // 回购天数
        /*Integer claimDay = getClaimDay(repayRule, bank, assetId);
        if (Objects.nonNull(claimDay)) {
            stagePlanList.addAll(stagePlans.stream().filter(v -> {
                boolean isPayoff = Objects.equals(StagePlanStatusEnum.PAY_OFF.name(), v.getFundStatus()) || (v.getIsMargin() != null && v.getIsMargin());
                return isPayoff || isMargin(v, claimDay);
            }).collect(Collectors.toList()));
        }*/
        return stagePlanList;
    }


    public List<StagePlan> getGracePeriodRepayPlan(String bank, String assetId, List<StagePlan> stagePlans, RepayRule repayRule) {
        List<StagePlan> stagePlanList = new ArrayList<>();
        // 切扣天数
        Integer gracePeriod = getGracePeriod(repayRule, bank, assetId);
        if (Objects.nonNull(gracePeriod)) {
            stagePlanList.addAll(stagePlans.stream().filter(v -> Objects.equals(StagePlanStatusEnum.LENDING.name(), v.getFundStatus()) && getAfterRepayAndBeforeMarginPlan(v, gracePeriod)).collect(Collectors.toList()));
        } else {
            stagePlanList.addAll(stagePlans.stream().filter(v -> Objects.equals(StagePlanStatusEnum.LENDING.name(), v.getFundStatus())).collect(Collectors.toList()));
        }

        return stagePlanList;
    }

    /**
     * 获取宽限期内还款的分期
     *
     * @param stagePlan
     * @param gracePeriod
     * @return
     */
    private boolean getAfterRepayAndBeforeMarginPlan(StagePlan stagePlan, Integer gracePeriod) {
        //  : LocalDateTime.now().isBefore(lastRepayDateTime) && DateUtils.compareDate(new Date(), stagePlan.getRepayDate()) > 0
        // 应还款日
        Date repayDate = stagePlan.getRepayDate();
        Date now = new Date();
        Date lastGracePeriod = new DateTime(repayDate).plusDays(gracePeriod).toDate();
        // 最后切扣日在当前时间之后，并且还款日在当前时间之前。就算宽限期内还款
        return DateUtils.compareDate(now, lastGracePeriod) <= 0 && DateUtils.compareDate(now, stagePlan.getRepayDate()) > 0;
    }

    public List<StagePlan> getClaimDayRepayPlan(String bank, String assetId, List<StagePlan> stagePlans, RepayRule repayRule) {
        List<StagePlan> stagePlanList = new ArrayList<>();
        // 回购不推信息流
        // 回购天数
        Integer claimDay = getClaimDay(repayRule, bank, assetId);
        // 回购天数
        Integer gracePeriod = getGracePeriod(repayRule, bank, assetId);
        if (Objects.nonNull(claimDay)) {
            stagePlanList.addAll(stagePlans.stream().filter(v -> Objects.equals(StagePlanStatusEnum.LENDING.name(), v.getFundStatus()) && getAfterMarginAndBeforeClaim(v, claimDay, gracePeriod)).collect(Collectors.toList()));
        }
        return stagePlanList;
    }

    /**
     * 这边获取宽限期后，回购前的分期
     *
     * @param stagePlan
     * @param claimDay
     * @param gracePeriod
     * @return
     */
    private boolean getAfterMarginAndBeforeClaim(StagePlan stagePlan, Integer claimDay, Integer gracePeriod) {
        // 应还款日
        Date repayDate = stagePlan.getRepayDate();
        Date now = new Date();
        Date lastClaimDay = new DateTime(repayDate).plusDays(claimDay).toDate();
        Date lastGracePeriod = new DateTime(repayDate).plusDays(gracePeriod).toDate();
        return DateUtils.compareDate(now, lastGracePeriod) > 0 && DateUtils.compareDate(now, lastClaimDay) <= 0;

    }

    /**
     * 1.代偿回购
     * 2.代偿回购前的还款分期
     *
     * @param stagePlan         还款计划
     * @param gracePeriodOrRepo 代偿切扣天数或回购天数
     * @return true/false
     * true-1. 传入代偿天数,判断结果为代偿；2.传入回购天数，判断结果为回购
     * false-1. 传入代偿天数,判断结果为不满足代偿；2.传入回购天数，判断结果为不满足回购
     */
    public boolean isMargin(StagePlan stagePlan, int gracePeriodOrRepo, Date repaymentDate) {
        // 应还款日
        LocalDate repayDate = date2LocalDate(stagePlan.getRepayDate());
        // 1.还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        // 2.还款时间+回购天数，回购当天过后，开始回购
        LocalDateTime lastRepayDateTime = LocalDateTime.of(repayDate.plusDays(gracePeriodOrRepo), LocalTime.MAX);
        // 代偿或回购，无需通知资方
        //这里的时间从当前时间now -> 改为取RE通知资金用户的还款时间
        return LocalDateUtils.dateToLocalDateTime(repaymentDate).isAfter(lastRepayDateTime);
    }

    /**
     * 1.代偿回购
     * 2.代偿回购前的还款分期
     *
     * @param repayDate         还款计划的应还日期
     * @param gracePeriodOrRepo 代偿切扣天数或回购天数
     * @return true/false
     * true-1. 传入代偿天数,判断结果为代偿；2.传入回购天数，判断结果为回购
     * false-1. 传入代偿天数,判断结果为不满足代偿；2.传入回购天数，判断结果为不满足回购
     */
    public boolean isMargin(Date repayDate, int gracePeriodOrRepo, Date repaymentDate) {
        // 应还款日
        LocalDate repayLocalDate = date2LocalDate(repayDate);
        // 1.还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        // 2.还款时间+回购天数，回购当天过后，开始回购
        LocalDateTime lastRepayDateTime = LocalDateTime.of(repayLocalDate.plusDays(gracePeriodOrRepo), LocalTime.MAX);
        // 代偿或回购，无需通知资方
        //这里的时间从当前时间now -> 改为取RE通知资金用户的还款时间
        return LocalDateUtils.dateToLocalDateTime(repaymentDate).isAfter(lastRepayDateTime);
    }

    /**
     * 1.代偿回购
     * 2.代偿回购前的还款分期
     *
     * @param repayDate         还款计划的应还日期
     * @param gracePeriodOrRepo 代偿切扣天数或回购天数
     * @param gracePeriodTime  切扣时间 HH:mm 时间
     * @return true/false
     * true-1. 传入代偿天数,判断结果为代偿；2.传入回购天数，判断结果为回购
     * false-1. 传入代偿天数,判断结果为不满足代偿；2.传入回购天数，判断结果为不满足回购
     */
    public boolean isMargin(Date repayDate, int gracePeriodOrRepo, Date repaymentDate,String gracePeriodTime) {
        // 应还款日
        LocalDateTime repayDateTime = date2LocalDateTime(repayDate);
        if (StringUtils.isBlank(gracePeriodTime)) {
            return isMargin(repayDate, gracePeriodOrRepo, repaymentDate);
        }
        // 加上切扣时间
        String[] h2m = gracePeriodTime.split(":");
        int hour = Integer.parseInt(h2m[0]);
        int minute = Integer.parseInt(h2m[1]);
        if (hour == 0 && minute == 0) {
            return isMargin(repayDate, gracePeriodOrRepo, repaymentDate);
        }
        repayDateTime = repayDateTime.plusDays(gracePeriodOrRepo).
                plusHours(hour)
                .plusMinutes(minute);

        // 1.还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        // 2.还款时间+回购天数，回购当天过后，开始回购

        // 代偿或回购，无需通知资方
        //这里的时间从当前时间now -> 改为取RE通知资金用户的还款时间
        return LocalDateUtils.dateToLocalDateTime(repaymentDate).isAfter(repayDateTime);
    }

    /**
     * 获取资金配置中心还款校验配置
     *
     * @param bank
     * @param assetId
     * @return
     */
    public FundConfigFundRepayRule getFundConfigFundRepayRule(String bank, String assetId) {
        try {
            return fundConfigFeignClient.getFundRepayRule(bank, assetId);
        } catch (Exception e) {
            log.warn("获取资金配置中心还款校验配置失败-{}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取资金配置中心还款校验配置
     *
     * @param bank
     * @param assetId
     * @return
     */
    public FundConfigFundRepayRule getFundConfigFundRepayRuleByConfplus(String bank, String assetId) {
        try {
            return fundWorkshopConfigClient.getFundRepayRule(bank, assetId);
        } catch (Exception e) {
            log.warn("获取资金配置中心还款校验配置失败-{}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取资金配置中心扣款商户号配置
     * @param bank    资方
     * @param assetId 资金包
     * @return 扣款配置
     */
    public FundDeductionMerchantNoConfig getFundDeductionMerchantNoConfig(String bank, String assetId) {
        try {
            return fundConfigFeignClient.getFundDeductionMerchantNoConfig(bank, assetId);
        } catch (Exception e) {
            log.warn("获取资金配置中心还款校验配置失败-{}", e.getMessage());
            return null;
        }
    }



    /**
     * 获取还款日配置
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 还款日配置
     */
    public RepayDaySetOfMonthEndConfig repayDaySetOfMonthEndConfig (String bank, String assetId){
        FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(bank, assetId);
        return Optional.ofNullable(lendConfig)
                .map(FundConfigLendConfig::getRepayPlanModule)
                .map(RepayPlanModule::getRepayDaySetOfMonthEnd)
                .orElse(new RepayDaySetOfMonthEndConfig());
    }

    /**
     * 校验最后一期提前还，算结清还是正常还款
     * @param repayTransBo
     * @return
     */
    public boolean checkLastStageRepayAdvance(RepayTransBo repayTransBo) {
        if (repayTransBo.isRepayCheckGrayFlag()) {
            FundConfigFundRepayRule fundConfigFundRepayRule = getFundConfigFundRepayRule(repayTransBo.getBank(), repayTransBo.getAssetId());
            FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule = fundConfigFundRepayRule.getFundDeductEarlySettleCheckModule();
            return BooleanUtils.isTrue(fundDeductEarlySettleCheckModule.getSupportEarlySettleOnLastPlan());
        }
        return false;
    }

    /**
     * 获取代偿/回购天数
     */
    public Integer getCompensationDayFromFundRepayRule(String bank, String assetId) {
        FundConfigFundRepayRule fundConfigFundRepayRule = getFundConfigFundRepayRule(bank, assetId);
        CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule = Optional.ofNullable(fundConfigFundRepayRule)
                .map(FundConfigFundRepayRule::getCompensatoryRepurchaseRuleModule).orElse(null);
        if (compensatoryRepurchaseRuleModule == null) {
            return null;
        }

        if (compensatoryRepurchaseRuleModule.getSupportCompensation()) {
            return compensatoryRepurchaseRuleModule.getCompensatoryDays();
        } else if (compensatoryRepurchaseRuleModule.getSupportRepurchase()) {
            return compensatoryRepurchaseRuleModule.getRepurchaseDays();
        }
        return null;
    }

    /**
     * 根据bank随机获取一个资金包
     * @param bank 资方
     * @return 资金包
     */
    public String getRandomAssetId(String bank) {
        Map<String, FundsPartner> fundsPartnerMap = fundConfigs.getFundsPartnerMap();
        return fundsPartnerMap.values().stream()
                .filter(FundsPartner::isTotalSwitch)
                .filter(FundsPartner::isPublishStatus)
                .filter(fundsPartner -> bank.equals(fundsPartner.getBankCode()))
                .findFirst()
                .map(FundsPartner::getAssetId)
                .orElse(null);
    }

    /**
     * 查询协议参数
     * 从放款配置(FundBasicConfigModule)中提取协议系统所需参数，经格式转换后返回
     *
     * @param req 协议参数查询请求（bankCode, assetId）
     * @return 协议参数响应
     */
    public ProtocolParamResp queryProtocolParams(ProtocolParamReq req) {
        String bankCode = req.getBank();
        String assetId = req.getAssetId();
        FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(bankCode, assetId);
        if (lendConfig == null) {
            log.warn("未找到放款配置信息, bankCode:{}, assetId:{}", bankCode, assetId);
            return ProtocolParamResp.builder().build();
        }
        FundBasicConfigModule module = lendConfig.getFundBasicConfigModule();
        if (module == null) {
            log.warn("放款配置中无 FundBasicConfigModule, bankCode:{}, assetId:{}", bankCode, assetId);
            return ProtocolParamResp.builder().build();
        }

        // 构建响应
        ProtocolParamResp.ProtocolParamRespBuilder builder = ProtocolParamResp.builder();

        // 还呗提前结清费率
        if (module.getDefaultFeeRule() != null) {
            builder.defaultFeeRuleYear(scale2(module.getDefaultFeeRule()));
            builder.defaultFeeRuleDay(convertYearToDay(module.getDefaultFeeRule()));
        }

        // 还呗逾期罚息费率
        if (module.getPenaltyInterestRate() != null) {
            builder.penaltyInterestRateYear(scale2(module.getPenaltyInterestRate()));
            builder.penaltyInterestRateDay(convertYearToDay(module.getPenaltyInterestRate()));
        }

        // 资方提前结清费率（直接取值）
        if (module.getFundDefaultFeeRule() != null) {
            builder.fundDefaultFeeRuleYear(scale2(module.getFundDefaultFeeRule()));
        }

        // 资方逾期罚息费率 = 值 * (1 + 上浮值/100)
        if (module.getFundPenaltyInterestRate() != null) {
            BigDecimal rate = applyFloatUp(module.getFundPenaltyInterestRate(), module.getFundPenaltyInterestRateFloatUp());
            builder.fundPenaltyInterestRateYear(scale2(rate));
        }

        // 资方挪用罚息费率 = 值 * (1 + 上浮值/100)
        if (module.getFundMisusePenaltyInterestRate() != null) {
            BigDecimal rate = applyFloatUp(module.getFundMisusePenaltyInterestRate(), module.getFundMisusePenaltyInterestRateFloatUp());
            builder.fundMisusePenaltyInterestRateYear(scale2(rate));
        }

        return builder.build();
    }

    /**
     * 年化费率转日费率
     * 除以 360 天，保留 4 位小数，四舍五入（HALF_UP）
     */
    private BigDecimal convertYearToDay(BigDecimal yearRate) {
        if (yearRate == null) {
            return null;
        }
        return yearRate.divide(BigDecimal.valueOf(360), 4, RoundingMode.HALF_UP);
    }

    /**
     * 统一保留两位小数（HALF_UP）
     */
    private BigDecimal scale2(BigDecimal value) {
        return value == null ? null : value.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 应用上浮值：值 × (1 + 上浮值/100)
     * 上浮值为 null 时直接返回原值
     */
    private BigDecimal applyFloatUp(BigDecimal value, BigDecimal floatUp) {
        if (floatUp == null) {
            return value;
        }
        BigDecimal factor = BigDecimal.ONE.add(floatUp.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        return value.multiply(factor).setScale(6, RoundingMode.HALF_UP);
    }
}
