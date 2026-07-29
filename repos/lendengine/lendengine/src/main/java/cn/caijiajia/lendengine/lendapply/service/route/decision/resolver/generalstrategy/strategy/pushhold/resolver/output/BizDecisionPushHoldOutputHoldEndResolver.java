package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.resolver.output;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants.BizDecisionPushHoldElementEnum;
import org.springframework.stereotype.Service;

/**
 * push hold决策输出解析
 * 
 * @author 付晓飞
 * @date 2025/8/21 17:36
 */
@Service
public class BizDecisionPushHoldOutputHoldEndResolver  implements IBizDecisionElementOutputResolver<Boolean> {

    @Override
    public Boolean resolve(Object value) {
        return value != null && Boolean.parseBoolean(String.valueOf(value));
    }

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionPushHoldElementEnum.PUSH_HOLD;
    }
}
