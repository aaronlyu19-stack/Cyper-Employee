package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

/**
 * 获取合同配置
 *
 * @Author wangjingyuan
 * @Date 2019-11-25 15:29
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignHelperService {

    public static final String SPOT = ".";

    @Autowired
    private ESignConfigs eSignConfigs;

    /**
     * 获取esign映射
     *
     * @param bank
     * @param bizSupport
     * @param assetId
     * @param guaranteeModel
     * @return
     */
    public EsignConfig.BankEsignMapping get(String bank, BizSupportEnum bizSupport, String assetId, String guaranteeModel) {
        String compositeBank = bank;
        if (!Strings.isNullOrEmpty(assetId)) {
            compositeBank = new StringBuilder(bank).append(SPOT).append(assetId).toString();
        }
        log.info("compositeBank:{}", compositeBank);
        EsignConfig.BankEsignMapping keys = null;
        // 联保的订单配置不同，需要区分。配置规则：${bank}.${assetId}.UNION.${bizSupport}
        if (Objects.equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel(), guaranteeModel)) {
            String tmpKey = new StringBuilder(compositeBank).append(SPOT).append(guaranteeModel).toString();
            keys = getEsignKey(tmpKey, bizSupport);
        }

        if (keys == null) {
            keys = getEsignKey(compositeBank, bizSupport);
            if (keys == null && !bank.equalsIgnoreCase(compositeBank)) {
                keys = getEsignKey(bank, bizSupport);
            }
        }
        return keys;
    }

    /**
     * 获取Esign的Key值
     *
     * @param bank
     * @param bizSupport
     * @return
     */
    private EsignConfig.BankEsignMapping getEsignKey(String bank, BizSupportEnum bizSupport) {
        StringBuilder esignKeyBuilder = new StringBuilder(bank);
        if (bizSupport != null) {
            esignKeyBuilder.append(SPOT).append(bizSupport.name());
        }
        String esignKey = esignKeyBuilder.toString();
        log.info("esignKey:{}", esignKey);
        if (eSignConfigs.getESignMappings().containsKey(esignKey)) {
            return eSignConfigs.getESignMappings().get(esignKey);
        } else {
            return eSignConfigs.getESignMappings().get(bank);
        }
    }

    /**
     * 此处逻辑目前适用于福琪光大，如果不适用请做修改
     *
     * @param bank
     * @param assetId
     * @return
     */
    public EsignConfig.BankEsignMapping get(String bank, String assetId) {
        Map<String, EsignConfig.BankEsignMapping> eSignMappings = eSignConfigs.getESignMappings();
        String compositeBank = bank;
        if (!Strings.isNullOrEmpty(assetId)) {
            compositeBank = new StringBuilder(bank).append(SPOT).append(assetId).toString();
        }
        final String finalBankName = compositeBank;
        Set<String> compsiteInterfaceIds = eSignMappings.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(finalBankName))
                .map(entry -> entry.getValue().getInterfaceId())
                .flatMap(Collection::parallelStream)
                .collect(toSet());
        if (compsiteInterfaceIds.isEmpty()
                && !compositeBank.equalsIgnoreCase(bank)) {
            return get(bank, null);
        } else {
            EsignConfig.BankEsignMapping bankEsignMapping = new EsignConfig.BankEsignMapping();
            bankEsignMapping.setBank(bank);
            bankEsignMapping.setInterfaceId(Lists.newArrayList(compsiteInterfaceIds));
            return bankEsignMapping;
        }
    }

    /**
     * 获取需要回灌的协议类型
     *
     * @param bank
     * @param assetId
     * @return
     */
    public List<EsignConfig.BankEsignInfo> getNeedRechargeInfo(String bank, String assetId) {
        return get(bank, assetId).getInterfaceId()
                .stream()
                .map(eSignConfigs.getESignInfos()::get)
                .filter(bankEsignInfo ->
                        bankEsignInfo.getNeedRecharge() != null && bankEsignInfo.getNeedRecharge()
                ).collect(toList());
    }
}
