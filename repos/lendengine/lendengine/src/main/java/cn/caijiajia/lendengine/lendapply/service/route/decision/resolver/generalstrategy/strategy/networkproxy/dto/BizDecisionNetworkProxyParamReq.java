package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto;

import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IGeneralStrategyParamReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class BizDecisionNetworkProxyParamReq implements IGeneralStrategyParamReq {

    private String uid;

    private String bank;

    private String assetId;

    private LendTypeCode lendType;

    public static BizDecisionNetworkProxyParamReq of(NetworkProxyCodeReq networkProxyCodeReq) {
        BizDecisionNetworkProxyParamReq req = new BizDecisionNetworkProxyParamReq();
        req.setUid(networkProxyCodeReq.getUid());
        req.setBank(networkProxyCodeReq.getBank());
        req.setAssetId(networkProxyCodeReq.getAssetId());
        req.setLendType(networkProxyCodeReq.getLendType());
        return req;
    }
}
