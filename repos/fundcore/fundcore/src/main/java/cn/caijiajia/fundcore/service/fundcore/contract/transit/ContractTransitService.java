package cn.caijiajia.fundcore.service.fundcore.contract.transit;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 非标准协议灰度
 */
@Slf4j
@Service
public class ContractTransitService {

    @Autowired
    private Configs configs;

    /**
     * 协议迁移灰度开关
     *
     * @param bank
     * @return
     */
    public boolean contractMigrateFundSwitch(String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("contractMigrateFund"))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            // 没有指定资方默认走老的协议流程
            return false;
        }
        // 配置了指定资方，则走标准的协议流程
        return configBankList.contains(bank);
    }

    /**
     * 协议迁移灰度开关(bank,uid)
     * 1. contractMigrateFund 不包含的资方，MQ
     * 2. contractMigrateFund 包含的资方 && bank 灰度
     * 2.1 uid 命中前缀 ，灰度V2
     * 2.2 非2.1 ，MQ
     * 3. contractMigrateFund 包含的资方 && bank !灰度，V2
     *
     * @param bank
     * @param lendTransBo
     * @return
     */
    public boolean contractMigrateFundSwitch(String bank, LendTransBo lendTransBo) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("contractMigrateFund"))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            // 没有指定资方默认走老的协议流程
            return false;
        }
        //判断协议是否by uid 灰度
        if (configBankList.contains(bank) && checkContractGraySwitch(bank)) {
            JSONObject jsonObject = Optional.ofNullable(configs.getBusinessGrayBanks())
                    .map(v -> v.get(StandardBusinessTypeEnum.CONTRACT_TRANSIT.name()))
                    .orElse(null);
            // 取灰度的uid
            List<String> businessBankByUid = jsonObject.getJSONArray(bank).toJavaList(String.class);
            // uid不为空&&匹配上，在灰度内
            if (CollectionUtils.isNotEmpty(businessBankByUid) && businessBankByUid.stream().anyMatch(v -> lendTransBo.getUid().indexOf(v) == 0)) {
                lendTransBo.setContractMigrate(true);
                return true;
            }
            return false;
        }
        // 配置了指定资方，不需要走灰度，则走标准的协议流程
        return configBankList.contains(bank);
    }

    /**
     * 非标准协议灰度资方
     *
     * @param bank
     * @return
     */
    private boolean checkContractGraySwitch(String bank) {
        JSONObject jsonObject = Optional.ofNullable(configs.getBusinessGrayBanks())
                .map(v -> v.get(StandardBusinessTypeEnum.CONTRACT_TRANSIT.name()))
                .orElse(null);
        if (jsonObject == null) {
            return false;
        }
        //非标准协议灰度资方
        return jsonObject.containsKey(bank);
    }

    /**
     * 不需要上传营业执照
     *
     * @param bank
     * @param assetId
     * @return
     */
    public boolean noNeedUploadLicenseImage(String bank, String assetId) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("noNeedUploadLicenseImage"))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            // 不存在任何指定资方，则默认都需要上传营业执照
            return false;
        }
        String key = bank + "." + assetId;
        // 配置了指定资方，则指定资方不需要上传营业执照；
        return configBankList.contains(key);
    }

    /**
     * 是否需要调用协议通知查询
     *
     * @param bank
     * @return
     */
    public boolean needFileTransferNotifyQuery(String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("needFileTransferNotifyQueryFund"))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            // 没有指定资方，则不需要调用协议通知查询
            return false;
        }
        // 配置了指定资方，对应资方需要调用协议通知查询
        return configBankList.contains(bank);
    }

    /**
     * 非标准协议流程使用业务流1.5的资方
     *
     * @param bank
     * @return
     */
    public boolean bizFlowGrayContract(String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("bizFlowGrayContractFund"))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            // 没有指定资方，则默认使用1.3
            return false;
        }
        // 配置了指定资方，则使用业务流1.5
        return configBankList.contains(bank);
    }


}
