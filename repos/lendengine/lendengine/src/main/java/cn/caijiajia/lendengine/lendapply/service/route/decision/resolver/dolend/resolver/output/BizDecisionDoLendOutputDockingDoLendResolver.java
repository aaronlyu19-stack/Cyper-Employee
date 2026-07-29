package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionMonitor;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionDoLendOutputDockingDoLendResolver implements IBizDecisionElementOutputResolver<Boolean> {

    @Override
    @SuppressWarnings("java:S2447")
    public Boolean resolve(Object value) {
        if (value == null) {
            BizDecisionMonitor.elementParseError(this, value);
            return null;
        }
        String str = value.toString();
        if ("T".equals(str)) {
            return true;
        }
        if ("F".equals(str)) {
            return false;
        }
        BizDecisionMonitor.elementParseError(this, value);
        return null;
    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.DOCKING_DO_LEND;
    }
}
