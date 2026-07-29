package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyParamReq;

/**
 * @author limingliang
 */
public interface IBizDecisionNetworkProxyInputResolver extends IBizDecisionGeneralStrategyInputResolver<BizDecisionNetworkProxyParamReq> {

    @Override
    String resolve(BizDecisionNetworkProxyParamReq req);

}
