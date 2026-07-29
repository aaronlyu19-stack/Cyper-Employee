package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.common.FundFeeLimitService;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 获取资金配置中心的费率挡板公共服务类
 **/
@Service("fundFeeLimitService")
public class FundFeeLimitServiceImpl implements FundFeeLimitService {

    @Autowired
    private FundConfig fundConfig;

    @Override
    public void refreshFundFeeLimit4StageOrder(StageOrderWrapper stageOrderWrapper) {
        String key = new StringBuilder(stageOrderWrapper.getBank().name()).append("-").append(stageOrderWrapper.getAssetId()).toString();
        Map<String, AccountingProcess> accountingProcessMap = fundConfig.getAccountingProcess(stageOrderWrapper);
        if (accountingProcessMap.isEmpty() || accountingProcessMap.get(key) == null) {
            return;
        }
        AccountingProcess.FundFeeConfig fundFeeConfig = accountingProcessMap.get(key).getFundFeeConfig();
        if(fundFeeConfig == null){
            return;
        }
        stageOrderWrapper.setFundFeeLimit((new BigDecimalBuilder(fundFeeConfig.getFundFeeLimit())).divide(new BigDecimal(100)).valueof());
    }
}
