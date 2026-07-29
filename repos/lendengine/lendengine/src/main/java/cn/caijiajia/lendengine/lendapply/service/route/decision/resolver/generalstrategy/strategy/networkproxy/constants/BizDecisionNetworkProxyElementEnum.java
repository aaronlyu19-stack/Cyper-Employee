package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizDecisionNetworkProxyElementEnum implements IElementProvided {

    /**
     * input
     */
    UID("decision_req_uid", "用户uid"),
    BANK("decision_req_bank", "资方"),
    ASSET_ID("decision_req_assetId", "资产包"),
    LEND_TYPE("decision_req_lendType", "借款类型"),

    /**
     * output
     */
    ENABLED("enabled", "是否启用网络代理"),
    PROXY_CODE("proxyCode", "网络代理码值"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizDecisionNetworkProxyElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
