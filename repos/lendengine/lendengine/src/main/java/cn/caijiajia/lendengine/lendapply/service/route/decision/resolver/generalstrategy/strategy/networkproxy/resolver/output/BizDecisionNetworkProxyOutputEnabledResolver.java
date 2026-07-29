package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.output;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.constants.BizDecisionNetworkProxyElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionMonitor;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionNetworkProxyOutputEnabledResolver implements IBizDecisionElementOutputResolver<Boolean> {

    @Override
    public Boolean resolve(Object value) {
        if (value == null) {
            BizDecisionMonitor.elementParseError(this, null);
            return false;
        }
        String str = value.toString();
        if ("true".equals(str)) {
            return true;
        }
        if ("false".equals(str)) {
            return false;
        }
        BizDecisionMonitor.elementParseError(this, value);
        return false;
    }

    @Override
    public BizDecisionNetworkProxyElementEnum elementProvided() {
        return BizDecisionNetworkProxyElementEnum.ENABLED;
    }
}
