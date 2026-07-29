package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto.BizDecisionCommonLendRouteReq;

/**
 * @author limingliang
 */
public interface IBizDecisionCommonLendRouteInputResolver extends IBizDecisionInputResolver<BizDecisionCommonLendRouteReq, String> {

    @Override
    String resolve(BizDecisionCommonLendRouteReq req);

}
