package cn.caijiajia.feecalculator.service.configs;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PaymentModelModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.domain.bo.configs.AccountingConfigBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.fundconfig.common.constant.DeductWayEnum;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author 1+7
 * @date 2024/1/29 上午10:55
 */
@Component
@Slf4j
public class FundWorkShopService {

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 账务相关配置获取
     * @param bank      资方
     * @param assetId   资金包
     * @return          账务相关通用配置
     */
    public AccountingConfigBo getAccountingConfig(String bank, String assetId) {
        AccountingConfigBo accountingConfigBo = new AccountingConfigBo();

        FundConfigLendConfig lendConfig = getFundConfigLendConfig(bank, assetId);
        buildConfigByLendConfig(accountingConfigBo, lendConfig);

        FundConfigBasicConfig basicConfig = getFundConfigBasicConfig(bank, assetId);
        buildConfigByBasicConfig(accountingConfigBo, basicConfig);
        return accountingConfigBo;
    }

    private static void buildConfigByBasicConfig(AccountingConfigBo accountingConfigBo, FundConfigBasicConfig basicConfig) {
        if (basicConfig == null) {
            return;
        }
        String paymentModel = getPaymentModule(basicConfig);
        accountingConfigBo.setPaymentModel(paymentModel);
    }

    private static String getPaymentModule(FundConfigBasicConfig basicConfig) {
        PaymentModelModule paymentModelModule = basicConfig.getPaymentModelModule();
        if (paymentModelModule == null||StringUtils.isBlank(paymentModelModule.getPaymentModel())) {
            return null;
        }
        String paymentModule;
        switch (DeductWayEnum.valueOf(paymentModelModule.getPaymentModel())) {
            case DOCKING:
            case DOCKING_SPLIT_ACCOUNT:
                paymentModule = DeductWayEnum.DOCKING.name();
                break;
            case THREE_SPLIT_ACCOUNT:
            case FOUR_SPLIT_ACCOUNT:
                paymentModule = DeductWayEnum.THREE_SPLIT_ACCOUNT.name();
                break;
            case BOTH_SIDE_DEDUCT:
                paymentModule = DeductWayEnum.BOTH_SIDE_DEDUCT.name();
                break;
            case PAYMENT:
                paymentModule = DeductWayEnum.PAYMENT.name();
                break;
            default:
                paymentModule = null;
        }
        return paymentModule;
    }

    private static void buildConfigByLendConfig(AccountingConfigBo accountingConfigBo, FundConfigLendConfig lendConfig) {
        if (lendConfig == null) {
            return;
        }
        if (lendConfig.getFundBasicConfigModule() != null) {
            // 保费配置
            FundBasicConfigModule fundBasicConfigModule = lendConfig.getFundBasicConfigModule();
            BigDecimal rate = FunctionTools.divide100(fundBasicConfigModule.getGuaranteeFeePointcut());
            accountingConfigBo.setGuaranteeFeePointcut(rate);
            // 双保配置
            if (CollectionUtils.isNotEmpty(fundBasicConfigModule.getPeriodAmountMapping())) {
                Map<Integer, BigDecimal> guaranteeFeeRateByStage = fundBasicConfigModule.getPeriodAmountMapping().stream()
                        .filter(e -> e.getStagesGuaranteeFeePointcut() != null)
                        .collect(Collectors.toMap(
                                PeriodAmountMapping::getPeriod,
                                periodAmountMapping -> FunctionTools.divide100(periodAmountMapping.getStagesGuaranteeFeePointcut()))
                        );
                accountingConfigBo.setGuaranteeFeeRateByStage(guaranteeFeeRateByStage);
            }
            // AMC费用配置
            accountingConfigBo.setAmcFeeMode(BooleanUtils.isTrue(fundBasicConfigModule.getContainAMCFee()));
            accountingConfigBo.setAmcFeePointCut(FunctionTools.divide100(fundBasicConfigModule.getAmcFeePointcut()));
        }
    }

    /**
     * 保费切割点
     *
     * @param lendConfig
     * @param totalStage
     * @return 小时，0.2399 样式
     */
    public static BigDecimal getGuaranteeFeePointcut(FundConfigLendConfig lendConfig, Integer totalStage) {
        if (lendConfig.getFundBasicConfigModule() == null) {
            return null;
        }
        BigDecimal rate = null;
        FundBasicConfigModule fundBasicConfigModule = lendConfig.getFundBasicConfigModule();
        if (CollectionUtils.isNotEmpty(fundBasicConfigModule.getPeriodAmountMapping())) {
            List<PeriodAmountMapping> periodAmountMappings = fundBasicConfigModule.getPeriodAmountMapping();
            rate = periodAmountMappings.stream()
                    .filter(e -> totalStage.equals(e.getPeriod()))
                    .map(PeriodAmountMapping::getStagesGuaranteeFeePointcut)
                    .findFirst().orElse(null);
        }
        if (rate == null) {
            rate = fundBasicConfigModule.getGuaranteeFeePointcut();
        }
        return rate != null ? FunctionTools.divide100(rate) : null;
    }

    public FundConfigLendConfig getFundConfigLendConfig(String bank, String assetId) {
        if (StringUtils.isAnyBlank(bank, assetId)) {
            return null;
        }
        FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(bank, assetId);
        if (lendConfig == null) {
            String ext = String.format("bank:%s,assetId:%s,资金车间无 LEND_CONFIG 对应配置", bank, assetId);
            logMonitorService.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_BANK_WITHOUT_CONFIG, ext, bank, assetId);
            return null;
        }
        return lendConfig;
    }

    public FundConfigBasicConfig getFundConfigBasicConfig(String bank, String assetId) {
        if (StringUtils.isAnyBlank(bank, assetId)) {
            return null;
        }
        FundConfigBasicConfig fundConfigBasicConfig = fundWorkshopConfigClient.getBasicConfig(bank, assetId);
        if (fundConfigBasicConfig == null) {
            String ext = String.format("bank:%s,assetId:%s,资金车间无 BASIC_CONFIG 对应配置", bank, assetId);
            logMonitorService.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_BANK_WITHOUT_CONFIG, ext, bank, assetId);
            return null;
        }
        return fundConfigBasicConfig;
    }

}
