package cn.caijiajia.fundcore.service.fundtransflow;

import cn.caijiajia.fundcore.bo.common.StandardBusinessGrayBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc ：流程监控 开关
 * @auth ：majc
 * @date ：2024/1/30
 **/
@Slf4j
@Component
public class FlowMonitorSwitcher {

    @Autowired
    private Configs configs;

    public boolean isFlowMonitorSwitch(String bank, String bizKey, String bizSerial) {
        if (!switchOn()) {
            return false;
        }
        StandardBusinessGrayBo standardBusinessGrayBo = getConfig();
        boolean ifBank = matchBank(standardBusinessGrayBo,bank);
        boolean ifBizKey = matchBizKey(standardBusinessGrayBo,bizKey);
        boolean ifBizSerial = matchBizSerialPrefix(standardBusinessGrayBo,bizSerial);
        return ifBank && ifBizKey && ifBizSerial;
    }

    /**
     * 判断 bizSerial 是否符合配置中的前缀
     * 不存在 则全部符合
     * @param bizSerial
     * @return
     */
    private boolean matchBizSerialPrefix(StandardBusinessGrayBo grayBo,String bizSerial) {
        List<String> bizSerialPrefixList = grayBo.getBizSerialList();
        if (CollectionUtils.isEmpty(bizSerialPrefixList)) {
            return true;
        }
        return bizSerialPrefixList.stream().anyMatch(v -> bizSerial.indexOf(v) == 0);
    }

    /**
     * 判断 bizKey 是否符合配置中的值
     * 不存在 则全部符合
     * @param bizKey
     * @return
     */
    private boolean matchBizKey(StandardBusinessGrayBo grayBo,String bizKey) {
        List<String> bizKeyList = grayBo.getBizKeyList();
        if (CollectionUtils.isEmpty(bizKeyList)) {
            return true;
        }
        return bizKeyList.contains(bizKey);
    }

    /**
     * 判断 bank 是否符合配置中的值
     * 不存在 则全部符合
     *
     * @param bank
     * @return
     */
    public boolean matchBank(StandardBusinessGrayBo grayBo, String bank) {
        List<String> bankList = grayBo.getBankAssetIdList();
        if (CollectionUtils.isEmpty(bankList)) {
            return true;
        }
        return bankList.contains(bank);
    }

    public boolean switchOn() {
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        return businessGrayBanks.containsKey(StandardBusinessTypeEnum.TRANS_FLOW_MONITOR.name());
    }

    public StandardBusinessGrayBo getConfig() {
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        return JSONObject.toJavaObject(businessGrayBanks.get(StandardBusinessTypeEnum.TRANS_FLOW_MONITOR.name()), StandardBusinessGrayBo.class);
    }


}
