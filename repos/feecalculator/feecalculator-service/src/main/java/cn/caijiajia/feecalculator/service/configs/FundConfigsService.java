package cn.caijiajia.feecalculator.service.configs;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.feecalculator.common.bo.config.FundRateGrayConfigBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author yinjiaqi
 * @Date 2020/5/14 14:37
 */
@Service
@Slf4j
public class FundConfigsService {

    private static final String BANK_ASSET_ID_JOINER = "-";

    private static final String DEFAULT_BANK_ASSET_ID = "DEFAULT";

    @Autowired
    private Configs configs;
    @Autowired
    private FundWorkShopService fundWorkShopService;
    @Autowired
    private LogMonitorService logMonitorService;

    private String getFoundKey(String bank, String assetId) {
        if (StringUtils.isBlank(bank)) {
            return null;
        } else if (StringUtils.isBlank(assetId)) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_BANK_WITHOUT_ASSETID, LogMonitorKeyEnum.LOAN_TRIAL_BANK_WITHOUT_ASSETID.getDesc(), bank, assetId);
            return null;
        }
        return String.join(BANK_ASSET_ID_JOINER, bank, assetId);
    }

    public AccountingProcess getAccountingProcess(String bank, String assetId) {
        String fundsConfigKey = getFoundKey(bank, assetId);
        if(fundsConfigKey == null) {
            return null;
        }
        Map<String, AccountingProcess> accountingProcessMap = configs.getAccountingProcess();
        if (accountingProcessMap == null) {
            String ext = String.format("bank:%s,assetId:%s,资金配置中心无对应配置,AccountingProcess", bank, assetId);
            logMonitorService.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_BANK_WITHOUT_CONFIG, ext, bank, assetId);
            return null;
        }
        AccountingProcess accountingProcess = accountingProcessMap.get(fundsConfigKey);
        if(accountingProcess == null){
            log.warn("bank:{},assetId:{},资金配置中心无对应配置,AccountingProcess", bank, assetId);
        }
        return accountingProcess;
    }

    public LendRule getLendRule(String bank, String assetId, String uid) {
        String fundsConfigKey = getFoundKey(bank, assetId);
        if (fundsConfigKey == null) {
            return null;
        }
        Map<String, LendRule> fundsLendRule = configs.getFundsLendRule();
        LendRule lendRule = fundsLendRule.get(fundsConfigKey);
        if (lendRule == null) {
            String ext = String.format("bank:%s,assetId:%s,资金配置中心无对应配置,LendRule", bank, assetId);
            logMonitorService.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_BANK_WITHOUT_CONFIG, ext, bank, assetId);
            return null;
        }
        // 配置内资金包改读新资金车间保费切线配置
        if (lendRateGray(uid, assetId)) {
            transWorkShopRate(bank, assetId, lendRule);
        }
        return lendRule;
    }

    private void transWorkShopRate(String bank, String assetId, LendRule lendRule) {
        FundConfigLendConfig lendConfig = fundWorkShopService.getFundConfigLendConfig(bank, assetId);
        if (lendConfig != null && lendConfig.getFundBasicConfigModule() != null) {
            FundBasicConfigModule configModule = lendConfig.getFundBasicConfigModule();
            lendRule.setRate(configModule.getGuaranteeFeePointcut());
            if (lendRule.getPeriodAmountMapping() != null && configModule.getPeriodAmountMapping() != null) {
                lendRule.getPeriodAmountMapping().forEach(periodAmountMapping ->
                        configModule.getPeriodAmountMapping().stream().filter(mapping -> periodAmountMapping.getPeriod().equals(mapping.getPeriod()))
                                .findFirst().ifPresent(newPeriodAmountMapping -> periodAmountMapping.setPeriodCapitalCost(newPeriodAmountMapping.getStagesGuaranteeFeePointcut())));
            }
        }
    }

    private boolean lendRateGray(String uid, String assetId) {
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        FundRateGrayConfigBo fundRateGrayConfigBo = configs.getFundRateGrayConfig();
        if (fundRateGrayConfigBo == null) {
            return false;
        }
        // 属性未配置表示全开
        if (MapUtils.isEmpty(fundRateGrayConfigBo.getFundRateGrayMap())) {
            return true;
        }
        Map<String, List<String>> fundRateGrayMap = fundRateGrayConfigBo.getFundRateGrayMap();
        if (fundRateGrayMap.containsKey(assetId)) {
            List<String> uidPreFixList = fundRateGrayMap.get(assetId);
            if (CollectionUtils.isEmpty(uidPreFixList)) {
                return true;
            }
            return uidPreFixList.stream().anyMatch(uid::startsWith);
        }
        if (fundRateGrayMap.containsKey(DEFAULT_BANK_ASSET_ID)) {
            List<String> uidPreFixList = fundRateGrayMap.get(DEFAULT_BANK_ASSET_ID);
            if (CollectionUtils.isEmpty(uidPreFixList)) {
                return true;
            }
            return uidPreFixList.stream().anyMatch(uid::startsWith);
        }
        return false;
    }

}
