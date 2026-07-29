package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamReq;

/**
 * @author handian
 * @Date 2022/8/19 13:58
 * @Description:
 */
public interface IBizDecisionHoldFuseAutomaticInputResolver extends IBizDecisionGeneralStrategyInputResolver<BizDecisionHoldFuseAutomaticParamReq> {
    @Override
    String resolve(BizDecisionHoldFuseAutomaticParamReq req);

}
