package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.common.EarlySettleFeeRuleService;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 获取资金配置中心的提前结清规则公共服务类
 **/
@Service("earlySettleFeeRuleService")
public class EarlySettleFeeRuleServiceImpl implements EarlySettleFeeRuleService {
    @Autowired
    private FundConfig fundConfig;

    /**
     * 更新订单的提前结清规则
     */
    @Override
    public void refreshEarlySettleFeeConfig4StageOrder(StageOrderWrapper stageOrderWrapper) {

        String key = new StringBuilder(stageOrderWrapper.getBank().name()).append("-").append(stageOrderWrapper.getAssetId()).toString();
        Map<String, AccountingProcess> accountingProcessMap = fundConfig.getAccountingProcess(stageOrderWrapper);
        if (accountingProcessMap.isEmpty() || accountingProcessMap.get(key) == null) {
            return;
        }
        AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = accountingProcessMap.get(key).getEarlySettleFeeConfig();
        if (earlySettleFeeConfig == null) {
            return;
        }
        if (CollectionUtils.isEmpty(earlySettleFeeConfig.getFeeRuleEffectiveTimes())) {
            stageOrderWrapper.setEarlySettleFeeRule(earlySettleFeeConfig.getDefaultFeeRule());
            return;
        }

        List<AccountingProcess.FeeRuleEffectiveTime> feeRuleEffectiveTimeList = earlySettleFeeConfig.getFeeRuleEffectiveTimes();

        for (AccountingProcess.FeeRuleEffectiveTime effectiveTime : feeRuleEffectiveTimeList) {
            if (DateUtil.compareDate(stageOrderWrapper.getFirstInterestDate(), DateUtil.convert2Date(effectiveTime.getEffectiveStartTime(), "yyyy-MM-dd")) > 0
                    && DateUtil.compareDate(DateUtil.convert2Date(effectiveTime.getEffectiveEndTime(), "yyyy-MM-dd"), stageOrderWrapper.getFirstInterestDate()) > 0) {
                stageOrderWrapper.setEarlySettleFeeRule(effectiveTime.getFeeRule());
                break;
            }
        }
        stageOrderWrapper.setEarlySettleFeeRule(ObjectUtils.defaultIfNull(stageOrderWrapper.getEarlySettleFeeRule(), earlySettleFeeConfig.getDefaultFeeRule()));
    }
}
