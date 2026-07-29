package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionInputResolver;

/**
 * @author limingliang
 */
public interface IBizDecisionGeneralStrategyInputResolver<T extends IGeneralStrategyParamReq> extends IBizDecisionInputResolver<T, String> {

    @Override
    String resolve(T req);

}
