package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.api.IBizDecisionHoldFuseAutomaticInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.constants.BizDecisionHoldFuseAutomicElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * @author handian
 * @Date 2022/8/19 13:58
 * @Description:
 */
@Service
public class BizDecisionHoldFuseAutomaticInputResolver implements IBizDecisionHoldFuseAutomaticInputResolver {
    @Override
    public String resolve(BizDecisionHoldFuseAutomaticParamReq req) {
        return JSONObject.toJSONString(req.getFacts());
    }

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionHoldFuseAutomicElementEnum.METRIC_LABEL;
    }
}
