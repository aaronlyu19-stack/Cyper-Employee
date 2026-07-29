package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.api;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto.BizDecisionPushHoldReq;

/**
 * 放款前hold单输入项接口
 *
 * @author 付晓飞
 * @date 2025/9/2 14:25
 */
public interface IBizDecisionPushHoldInputResolver extends IBizDecisionGeneralStrategyInputResolver<BizDecisionPushHoldReq> {
    @Override
    String resolve(BizDecisionPushHoldReq req);

}
