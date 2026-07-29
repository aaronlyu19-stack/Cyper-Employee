package cn.caijiajia.fundcore.service.configmigration;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundPartner;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigRepayConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.MultiFundDarkPeriod;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayPlanConfig;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundconfig.common.workshop.config.FundConfigGuaranteeCompany;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.DefaultObtainEsignParams;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 读取资金配置中心配置，并兼容confplus配置
 */
@Service
@Slf4j
public class ConfigurationService extends AbstractConfigurationService {

    @Autowired
    private FundConfigs fundConfigs;

    @Autowired
    private CommonService commonService;

    @Autowired
    private DefaultObtainEsignParams defaultObtainEsignParams;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    /**
     * 资方利率
     *
     * @param bank
     * @param assetId
     * @return
     */
    public String getInterestRate(String bank, String assetId) {
        String switchKey = "interestRate";
        return super.getComparedConfig(switchKey, getConfigNewRate(bank, assetId), getConfigPlusRate(bank, assetId));
    }

    /**
     * 浮动利率 百分位：e.g 返回 7表示7%
     *
     * @param bank
     * @param assetId
     * @return
     */
    public String getFloatingRate(String bank, String assetId) {
        //百分位：e.g 7表示7%
        BigDecimal interestRate = new BigDecimal(getInterestRate(bank, assetId));
        //百分位：e.g 3.85表示3.85%
        BigDecimal lprRate = this.defaultObtainEsignParams.getLprRate();
        return interestRate.subtract(lprRate).toString();
    }

    /**
     * 浮动利率 百分位：e.g 返回 7表示7%
     *
     * @param bank
     * @param assetId
     * @return
     */
    public String getFloatingRateByStage(String bank, String assetId, Integer stage) {
        //百分位：e.g 7表示7%
        BigDecimal interestRate = new BigDecimal(Optional.ofNullable(getInterestRateByPeriods(bank, assetId, stage)).orElse("0"));
        //百分位：e.g 3.85表示3.85%
        BigDecimal lprRate = this.defaultObtainEsignParams.getLprRate();
        return interestRate.subtract(lprRate).toString();
    }

    /**
     * 是否在黑暗期
     *
     * @param bank
     * @param assetId
     * @param bizType
     * @return
     */
    public boolean isDarkness(String bank, String assetId, String bizType) {
        //资金配置中心只支持放款黑暗期，还款黑暗期，轻资产的授信黑暗期
        if (!BizSupportEnum.LEND.name().equals(bizType) && !BizSupportEnum.REPAY.name().equals(bizType) && !BizSupportEnum.CREDIT.name().equals(bizType)) {
            return commonService.isDarkness(bank, bizType);
        }

        //比较特殊黑暗期
        return inDarknessByFundConfig(bank, assetId, bizType);
    }

    /**
     *
     * @param bank
     * @param assetId
     * @return
     */
    public String getGuaranteeCompany(String bank, String assetId) {
        LendRule lendRule = getLendRule(getConfigKey(bank, assetId));

        return Optional.ofNullable(lendRule).isPresent() ? lendRule.getGuaranteeCompany() :null;
    }
    private boolean inDarknessByFundConfig(String bank, String assetId, String bizType) {
        try {
            List<MultiFundDarkPeriod> darkPeriods = getFundDarkPeriods(bank, assetId, bizType);
            log.info("资方多黑暗期配置,bank={},assetId={},darkPeriods={}", bank, assetId, darkPeriods);
            if (null != darkPeriods) {
                return darkPeriods.stream().filter(MultiFundDarkPeriod::getDarkPeriod).anyMatch(x -> {
                    try {
                        // 如果日期 + 时间
                        if (StringUtils.isNotBlank(x.getDarkStartDate()) && StringUtils.isNotBlank(x.getDarkEndDate())) {
                            String beginTimeStr = x.getDarkStartDate() + " " + StringUtils.defaultIfEmpty(x.getDarkStartTime(), "00:00");
                            String endTimeStr = x.getDarkEndDate() + " " + StringUtils.defaultIfEmpty(x.getDarkEndTime(), "00:00");
                            return DateUtils.dateTimeInRange(LocalDateTime.parse(beginTimeStr, DateUtils.LOCAL_DATE_TIME_FORMATTER), LocalDateTime.parse(endTimeStr, DateUtils.LOCAL_DATE_TIME_FORMATTER));
                        } else if (StringUtils.isNotBlank(x.getDarkStartTime()) && StringUtils.isNotBlank(x.getDarkEndTime())) {
                            // 只有时间
                            return DateUtils.timeInRange(LocalTime.parse(x.getDarkStartTime(), DateUtils.LOCAL_TIME_FORMATTER),
                                    LocalTime.parse(x.getDarkEndTime(), DateUtils.LOCAL_TIME_FORMATTER));
                        }
                        return false;
                    } catch (Exception e) {
                        log.warn("特殊黑暗期异常,bank:{},assetId:{},bizType:{}", bank, assetId, bizType, e);
                        return false;
                    }
                });
            }
            return false;
        } catch (Exception e) {
            log.warn("特殊黑暗期异常,bank:{},assetId:{},bizType:{}", bank, assetId, bizType, e);
            return false;
        }

    }

    private List<MultiFundDarkPeriod> getFundDarkPeriods(String bank, String assetId, String bizType) {
        FundConfigLendConfig lendConfig = getLendConfig(bank, assetId);
        if (Objects.isNull(lendConfig) || Objects.isNull(lendConfig.getDarkPeriodModule())){
            return null;
        }
        if (BizSupportEnum.LEND.name().equals(bizType)) {
            return lendConfig.getDarkPeriodModule().getMultiLendFundDarkPeriod();
        }
        if (BizSupportEnum.REPAY.name().equals(bizType)) {
            return lendConfig.getDarkPeriodModule().getMultiRepayFundDarkPeriod();
        }
        if (BizSupportEnum.CREDIT.name().equals(bizType)) {
            return lendConfig.getDarkPeriodModule().getMultiCreditFundDarkPeriod();
        }
        return null;
    }

    private String getConfigPlusRate(String bank, String assetId) {
        Map<String, String> fundInterestRate = this.configs.getFundInterestRate();
        if (null == fundInterestRate) {
            return null;
        }
        String rate = fundInterestRate.get(bank + "." + assetId);
        if (StringUtils.isBlank(rate)) {
            rate = fundInterestRate.get(bank);
        }
        return rate;
    }

    private String getConfigNewRate(String bank, String assetId) {
        LendRule lendRule = getLendRule(getConfigKey(bank, assetId));
        return null != lendRule ? lendRule.getRate().toString() : null;
    }

    public LendRule getLendRule(String key) {
        try {
            return this.fundConfigs.getLendRule().get(key);
        } catch (Exception e) {
            log.warn("查询资金配置中心异常,{}", key, e);
            return null;
        }
    }

    public static String getConfigKey(String bank, String assetId) {
        if (StringUtils.isBlank(bank)) {
            log.warn("获取配置缺失bank字段");
            return null;
        }
        return new StringBuilder(bank).append("-").append(Optional.ofNullable(assetId).orElse(bank)).toString();
    }

    /***
     * 获取借款参数
     * @param bank
     * @param assetId
     * @param
     * @return
     */
    public List<PeriodAmountMapping> getPeriodAmount(String bank, String assetId) {
        LendRule lendRule = getLendRule(getConfigKey(bank, assetId));
        List<PeriodAmountMapping> amountMappings = null == lendRule ? null : lendRule.getPeriodAmountMapping();
        return amountMappings;
    }

    public FundsPartner getFundsPartner(String bank, String assetId) {
        return fundConfigs.getFundsPartnerMap().get(getConfigKey(bank, assetId));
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
     * 是否只支持储蓄卡
     *
     * @param bank
     * @param assetId
     * @return
     */
    public boolean isOnlySupportDebit(String bank, String assetId) {
        return fundConfigService.isOnlySupportDebit(bank, assetId);
    }

    /**
     * 还款计划配置中是否有担保费
     *
     * @param bank
     * @param assetId
     * @return
     */
    public boolean isContainWarrantyFee(String bank, String assetId) {
        LendRule lendRule = getLendRule(getConfigKey(bank, assetId));
        return  Optional.of(lendRule).map(LendRule::getRepayPlanConfig).map(RepayPlanConfig::getContainWarrantyFee).orElse(false);
    }

    /**
     * 根据期数获取资方利率
     *
     * @param bank
     * @param assetId
     * @return
     */
    public String getInterestRateByPeriods(String bank, String assetId, Integer periods) {
        LendRule lendRule = getLendRule(getConfigKey(bank, assetId));
        String rateByPeriods = null;
        // 优先读取资金配置中心分期后面的综合利率，兜底用外层的利率返回。
        if (lendRule != null) {
            rateByPeriods = lendRule.getRate() != null ? lendRule.getRate().toString() : null;
            try {
                List<PeriodAmountMapping> periodAmountMapping = lendRule.getPeriodAmountMapping();
                if (CollectionUtils.isNotEmpty(periodAmountMapping) && periods != null) {
                    Map<Integer, PeriodAmountMapping> periodMap = periodAmountMapping.stream().collect(Collectors.toMap(PeriodAmountMapping::getPeriod, Function.identity()));
                    rateByPeriods = periodMap.containsKey(periods) && periodMap.get(periods).getPeriodCapitalCost() != null ? periodMap.get(periods).getPeriodCapitalCost().toString() : lendRule.getRate().toString();
                }
            } catch (Exception e) {
                log.warn("获取资金利率异常");
            }
        }
        return rateByPeriods;
    }

    public FundConfigLendConfig getLendConfig(String bank, String assetId) {
        return fundWorkshopConfigClient.getLendConfig(bank, assetId);
    }

    public Integer getCreditForbiddenDay(String bank, String assetId) {
        FundConfigLendConfig fundConfigLendConfig = fundWorkshopConfigClient.getLendConfig(bank, assetId);
        if (fundConfigLendConfig != null && fundConfigLendConfig.getCreditBasicConfigModule() != null && fundConfigLendConfig.getCreditBasicConfigModule().getProhibitionPeriod() != null) {
            return fundConfigLendConfig.getCreditBasicConfigModule().getProhibitionPeriod();
        }
        return null;
    }

    public FundConfigBasicConfig getBasicConfig(String bank, String assetId){
        FundConfigBasicConfig fundConfigBasicConfig = fundWorkshopConfigClient.getBasicConfig(bank,assetId);
        return fundConfigBasicConfig;
    }

    /**
     * 获取担保公司信息
     *
     * @param guaranteeCompanyCode 担保公司编号
     * @return 担保公司信息
     */
    public FundConfigGuaranteeCompany getGuaranteeCompanyAddr(String guaranteeCompanyCode){
        FundConfigGuaranteeCompany fundConfigGuaranteeCompany = null;
        try {
            fundConfigGuaranteeCompany = fundWorkshopConfigClient.getGuaranteeCompany(guaranteeCompanyCode);
        } catch (Exception e) {
            log.warn("{}获取担保公司地址异常", guaranteeCompanyCode, e);
        }
        return fundConfigGuaranteeCompany;
    }

    /**
     * 获取新的还款规则
     *
     * @param bank
     * @param assetId
     * @return
     */
    public FundConfigRepayConfig getRepayConfig(String bank, String assetId){
        return fundWorkshopConfigClient.getRepayConfig(bank, assetId);
    }

    /**
     * 获取资金配置
     *
     * @param bank
     * @param assetId
     * @return
     */
    public FundConfigFundPartner getFundPartnerConfig(String bank, String assetId) {
        return fundWorkshopConfigClient.getFundPartnerConfig(bank, assetId);
    }
}
