package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.constants.BizDecisionHoldFuseAutomicElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionMonitor;
import org.springframework.stereotype.Service;

/**
 * @author handian
 * @Date 2022/8/19 13:58
 * @Description:
 */
@Service
public class BizDecisionHoldFuseAutomaticOutputFlagResolver implements IBizDecisionElementOutputResolver<Boolean> {

    @Override
    public Boolean resolve(Object value) {
        if (value == null) {
            BizDecisionMonitor.elementParseError(this, null);
            return Boolean.FALSE;
        }
        String str = value.toString();
        if (Boolean.TRUE.toString().equals(str)) {
            return Boolean.TRUE;
        }
        if (Boolean.FALSE.toString().equals(str)) {
            return Boolean.FALSE;
        }
        BizDecisionMonitor.elementParseError(this, value);
        return Boolean.FALSE;
    }

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionHoldFuseAutomicElementEnum.DECISION_RESULT;
    }
}

