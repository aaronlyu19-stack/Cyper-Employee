package cn.caijiajia.fundcore.service.fundcore.esign.support;

import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignHelperService;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

/**
 * ESign配置分析Service
 *
 * @Author wangjingyuan
 * @Date 2019-06-24 11:15
 * @Version 1.0
 **/
@Slf4j
@Service
public class ESignConfigAnalysisService {

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private BankSupportCheckService bankSupportCheckService;

    /**
     * 根据tmplCode查询对应bank值
     *
     * @param tmplCode
     * @return
     */
    public String handleMsg(String tmplCode) {
        Map<String, EsignConfig.BankEsignMapping> esignMappings = eSignConfigs.getESignMappings();
        Map<String, EsignConfig.BankEsignInfo> esignInfos = eSignConfigs.getESignInfos();
        for (Map.Entry<String, EsignConfig.BankEsignInfo> entry : esignInfos.entrySet()) {
            if (entry.getValue().getTemplateCode().equals(tmplCode)) {
                final String interfaceId = entry.getKey();
                String bank = esignMappings.entrySet().stream().filter(tmp -> tmp.getValue().getInterfaceId().contains(interfaceId))
                        .findAny().get().getValue().getBank();
                if (bankSupportCheckService.isAppSupportBank(bank)) {
                    return bank;
                }
            }
        }
        return null;
    }

    /**
     * 根据资方获取esign信息
     *
     * @param bank
     * @return
     */
    public List<EsignConfig.BankEsignInfo> getTmplCodeInfo(String bank) {
        EsignConfig.BankEsignMapping esignMapping = eSignConfigs.getESignMappings().get(bank);
        if (esignMapping != null) {
            List<String> interfaceIds = esignMapping.getInterfaceId();
            List<EsignConfig.BankEsignInfo> esignInfos = interfaceIds.stream()
                    .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId)).collect(toList());
            return esignInfos;
        }
        return null;
    }

    /**
     * 根据资方选择需要回灌的信息
     *
     * @param bank
     * @return
     */
    public List<EsignConfig.BankEsignInfo> getRechargeInfo(String bank) {
        // 当前资方所有的interfaceId
        List<String> bankInterfaceIds = Lists.newArrayList();

        eSignConfigs.getESignMappings()
                .entrySet().stream().filter(entry -> bank.equals(entry.getKey()))
//                .filter(eSignMapping -> bank.equals(eSignMapping.getBank()))
                .forEach(eSignMapping -> bankInterfaceIds.addAll(eSignMapping.getValue().getInterfaceId()));

        if (!CollectionUtils.isEmpty(bankInterfaceIds)) {
            List<EsignConfig.BankEsignInfo> esignInfos = bankInterfaceIds.stream()
                    .distinct()
                    .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                    // 筛选需要回灌的配置信息
                    .filter(bankEsignInfo -> {
                        if (bankEsignInfo.getNeedRecharge() == null) {
                            return false;
                        }
                        return bankEsignInfo.getNeedRecharge();
                    })
                    .collect(toList());
            return esignInfos;
        }
        return null;
    }

    /**
     * 根据资方选择需要回灌的信息
     *
     * @param bank
     * @return
     */
    public List<EsignConfig.BankEsignInfo> getRechargeInfo(String bank, String assetId) {
        if (!Strings.isNullOrEmpty(assetId)) {
            String esignKey = new StringBuilder(bank).append(EsignHelperService.SPOT).append(assetId).toString();
            List<EsignConfig.BankEsignInfo> rechargeInfos = getRechargeInfo(esignKey);
            if (CollectionUtils.isNotEmpty(rechargeInfos)) {
                return rechargeInfos;
            }
        }
        return getRechargeInfo(bank);
    }

}
