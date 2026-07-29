package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * @author limingliang
 */
@Getter
@Setter
public class BizDecisionNetworkProxyCodeResp {

    /**
     * 网络代理编码取值状态
     */
    private Status status;

    /**
     * 网络代理编码
     */
    private String proxyCode;

    /**
     * 描述信息
     */
    private String resultDesc;

    public static BizDecisionNetworkProxyCodeResp success(String networkProxyCode) {
        BizDecisionNetworkProxyCodeResp resp = new BizDecisionNetworkProxyCodeResp();
        resp.setStatus(Status.SUCCESS);
        resp.setProxyCode(Objects.requireNonNull(networkProxyCode, "决策响应网络代理编码为空"));
        return resp;
    }

    public static BizDecisionNetworkProxyCodeResp failed(String desc) {
        BizDecisionNetworkProxyCodeResp resp = new BizDecisionNetworkProxyCodeResp();
        resp.setStatus(Status.FAILED);
        resp.setResultDesc(desc);
        return resp;
    }

    public enum Status {
        /**
         * 取值成功
         */
        SUCCESS,
        /**
         * 取值失败
         */
        FAILED,
        ;
    }
}
