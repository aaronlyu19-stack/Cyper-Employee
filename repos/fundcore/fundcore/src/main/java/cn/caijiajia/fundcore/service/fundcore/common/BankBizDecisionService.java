package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 资方业务流特征服务类
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 17:47
 * @Version 1.0
 **/
@Slf4j
@Service
public class BankBizDecisionService {

    @Autowired
    private Configs configs;

    /**
     * 获取资方的决策流fact
     *
     * @param bank
     * @return
     */
    public Map<String, Object> getBankBizDecision(String bank) {
        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        // 填写输入项
        List<String> bankBizDecision = configs.getBankBizDecision().get(bank);
        if (CollectionUtils.isNotEmpty(bankBizDecision)) {
            for (String bbDecision : bankBizDecision) {
                facts.put(bbDecision, YesNoEnum.YES);
            }
        }
        return facts;
    }

    /**
     * 根据bank，assetId，bizSupport获取资方的决策流fact
     *
     * @param bank
     * @return
     */
    public Map<String, Object> getBankBizDecisionByRepayTypeAndAssetId(String bank, String assetId, String bizSupportEnum) {
        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        List<String> bankBizDecision;
        String confKey = String.join(".", bank, assetId, bizSupportEnum);
        if (configs.getBankBizDecision().containsKey(confKey)) {
            bankBizDecision = configs.getBankBizDecision().get(confKey);
        } else {
            bankBizDecision = configs.getBankBizDecision().get(bank);
        }

        fillFacts(facts, bankBizDecision);
        return facts;
    }

    private void fillFacts(Map<String, Object> facts, List<String> bankBizDecision) {
        if (CollectionUtils.isNotEmpty(bankBizDecision)) {
            for (String bbDecision : bankBizDecision) {
                facts.put(bbDecision, YesNoEnum.YES);
            }
        }
    }

}
