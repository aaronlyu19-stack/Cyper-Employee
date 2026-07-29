package cn.caijiajia.repayfront.configuration;

import cn.caijiajia.repayfront.configuration.dto.BpmConfig;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.constants.FunSwitchCode;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchWithUidGrayConfig;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.mockito.internal.matchers.StartsWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/13
 */
@Component
public class ConfigsFunction {

    @Autowired
    private Configs configs;

    /**
     * 是否打开指定开关，包含uid灰度
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch, String uid) {
        return FunSwitchWithUidGrayConfig.isSwitchOn(funSwitch.getFunSwitch(), configs.getFunGraySwitch(), uid);
    }

    /**
     * 是否打开指定开关
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch) {
        return isSwitchOn(funSwitch, null);
    }

    /**
     * @return 系统发起BPM流程所用的uid
     */
    public String bpmSubmitSystemUid() {
        BpmConfig bpmConfig = configs.getBpmConfig();
        if (StringUtils.isBlank(bpmConfig.getSystemSubmitUid())) {
            throw ExceptionUtils.newServerException(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED);
        }
        return bpmConfig.getSystemSubmitUid();
    }

    /**
     * 查询默认卡灰度
     */
    public boolean checkQueryDefaultCardGrayUid(String uid){
        List<String> uidList = configs.getQueryDefaultCardGrayUidList();
        return uidList.stream().anyMatch(uid::startsWith);
    }


    /**
     * BizFlow1.5新版本获取bizKey
     * @param bizFlowVersion
     * @return
     */
    public String getBizFlowBizkey(String bizFlowVersion) {
        return configs.getBizFlowBizKeyConf().get(bizFlowVersion);
    }

    /**
     * 主动唤醒流程校验
     * @return
     */
    public boolean checkManualNotifyFlow() {
        return configs.getManualNotifyFlowConf();
    }

    /**
     * DCP 提前还当期灰度uid
     */
    public boolean checkDcpEarlyRepayCurrPlanGray(String uid) {
        List<String> dcpEarlyRepayCurrPlanGrayUidConf = configs.getDcpEarlyRepayCurrPlanGrayUidConf();
        return dcpEarlyRepayCurrPlanGrayUidConf.stream().noneMatch(uid::startsWith);
    }


    /**
     * 特征平台迁移灰度uid校验
     * @param uid 用户标识
     * @return 是否迁移新特征平台
     */
    public boolean checkFeatureQueryGray(String uid) {
        List<String> featureQueryGrayUidList = configs.getFeatureQueryGrayUidConf();
        return featureQueryGrayUidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 根据资金方和资金包获取资产属性
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 资产属性
     */
    public String getAssetsAttributeByAssetKey(String assetBank, String assetId) {
        String assetKey = assetBank + "-" + assetId;
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(assetKey)) {
            return configs.getFundsPartnerConfig().get(assetKey).getAssetsAttribute();
        }
        return null;
    }

}
