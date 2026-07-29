package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.resolver.output;

import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedActionEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionMonitor;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BizDecisionDoLendFailedOutputActionResolver implements IBizDecisionElementOutputResolver<ValueExtend<BizDecisionDoLendFailedActionEnum>> {

    @Override
    @SuppressWarnings("java:S2447")
    public ValueExtend<BizDecisionDoLendFailedActionEnum> resolve(Object value) {
        if (value == null) {
            BizDecisionMonitor.elementParseError(this, null);
            return null;
        }
        String str = value.toString();
        ValueExtend<BizDecisionDoLendFailedActionEnum> rtn = ValueExtend.parse(str, BizDecisionDoLendFailedActionEnum.class);
        if (!rtn.fetchVal().isPresent()) {
            BizDecisionMonitor.elementParseError(this, str);
        }
        return rtn;
    }

    @Override
    public BizDecisionDoLendFailedElementEnum elementProvided() {
        return BizDecisionDoLendFailedElementEnum.DO_LEND_FAILED_ACTION;
    }
}
