package cn.caijiajia.lendengine.service.networkproxy.service;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.constants.BizDecisionNetworkProxyElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyCodeResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyParamReq;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import cn.caijiajia.lendengine.util.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;

/**
 * @author limingliang
 */
@Slf4j
public class NetworkProxyBuilder {

    private NetworkProxyBuilder() {
    }

    public static GeneralStrategyReq<BizDecisionNetworkProxyParamReq> buildGeneralStrategyReq(NetworkProxyCodeReq networkProxyCodeReq) {
        GeneralStrategyReq<BizDecisionNetworkProxyParamReq> generalStrategyReq = new GeneralStrategyReq<>();
        generalStrategyReq.setBizSerial(networkProxyCodeReq.getBizSerial());
        generalStrategyReq.setBizFlowBizSerial(IDUtils.genId());
        generalStrategyReq.setBizDecisionGeneralEnum(BizDecisionGeneralEnum.NETWORK_PROXY);
        generalStrategyReq.setBizContext(BizDecisionNetworkProxyParamReq.of(networkProxyCodeReq));
        generalStrategyReq.setElementReqList(Lists.newArrayList(
                BizDecisionNetworkProxyElementEnum.UID,
                BizDecisionNetworkProxyElementEnum.BANK,
                BizDecisionNetworkProxyElementEnum.ASSET_ID,
                BizDecisionNetworkProxyElementEnum.LEND_TYPE
        ));
        generalStrategyReq.setElementRespList(Lists.newArrayList(
                BizDecisionNetworkProxyElementEnum.ENABLED,
                BizDecisionNetworkProxyElementEnum.PROXY_CODE
        ));
        return generalStrategyReq;
    }

    public static NetworkProxyCodeResp buildNetworkProxyCodeResp(NetworkProxyCodeReq networkProxyCodeReq, Boolean enabled, BizDecisionNetworkProxyCodeResp paramResp) {
        NetworkProxyCodeResp networkProxyCodeResp = new NetworkProxyCodeResp();
        networkProxyCodeResp.setProxyCode(paramResp.getProxyCode());

        if (BooleanUtils.isNotTrue(enabled)) {
            networkProxyCodeResp.setEnabled(Boolean.FALSE);
            networkProxyCodeResp.setCodeDesc("决策结果代理未启用");
            return networkProxyCodeResp;
        }
        if (paramResp.getStatus() == BizDecisionNetworkProxyCodeResp.Status.FAILED) {
            networkProxyCodeResp.setEnabled(Boolean.FALSE);
            networkProxyCodeResp.setCodeDesc(paramResp.getResultDesc());
            return networkProxyCodeResp;
        }

        if (paramResp.getStatus() == BizDecisionNetworkProxyCodeResp.Status.SUCCESS) {
            networkProxyCodeResp.setEnabled(Boolean.TRUE);
            return networkProxyCodeResp;
        }

        LELog.warn(log, null, () -> LogPayLoadInvoke.of(ErrorRspCode.NETWORK_PROXY_CODE_EXCEPTION.getMsg(), networkProxyCodeReq, networkProxyCodeResp));
        networkProxyCodeResp.setEnabled(Boolean.FALSE);
        networkProxyCodeResp.setCodeDesc(ErrorRspCode.NETWORK_PROXY_CODE_EXCEPTION.getMsg());
        return networkProxyCodeResp;
    }

    public static NetworkProxyCodeResp buildForBlockedByConfig() {
        NetworkProxyCodeResp networkProxyCodeResp = new NetworkProxyCodeResp();
        networkProxyCodeResp.setEnabled(Boolean.FALSE);
        networkProxyCodeResp.setCodeDesc("网络代理配置开关关闭");
        return networkProxyCodeResp;
    }

    public static NetworkProxyCodeResp buildForLightAsset() {
        NetworkProxyCodeResp networkProxyCodeResp = new NetworkProxyCodeResp();
        networkProxyCodeResp.setEnabled(Boolean.FALSE);
        networkProxyCodeResp.setCodeDesc("轻资产默认关闭");
        return networkProxyCodeResp;
    }

    public static NetworkProxyCodeResp buildForBlockedByTimeout(int milliseconds) {
        NetworkProxyCodeResp networkProxyCodeResp = new NetworkProxyCodeResp();
        networkProxyCodeResp.setEnabled(Boolean.FALSE);
        networkProxyCodeResp.setCodeDesc("决策执行超时，限时" + milliseconds + "毫秒");
        return networkProxyCodeResp;
    }

    public static NetworkProxyCodeResp buildForBlockedDefault(String errorMsg) {
        NetworkProxyCodeResp networkProxyCodeResp = new NetworkProxyCodeResp();
        networkProxyCodeResp.setEnabled(Boolean.FALSE);
        networkProxyCodeResp.setCodeDesc("未识别异常：" + errorMsg);
        return networkProxyCodeResp;
    }
}
