package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.dto.DecisonHeavyToLightResult;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionMonitor;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author handian
 * @Date 2022/4/26 17:45
 * @Description:
 */
@Service
public class BizDecisionDoLendOutputHeavyToLightResolver implements IBizDecisionElementOutputResolver<DecisonHeavyToLightResult> {

    @Override
    @SuppressWarnings("java:S2447")
    public DecisonHeavyToLightResult resolve(Object value) {
        if (value == null) {
            BizDecisionMonitor.elementParseError(this, value);
            return null;
        }
        DecisonHeavyToLightResult result = (DecisonHeavyToLightResult) value;
        if ("T".equals(result.getDecisionResult())) {
            return result;
        }
        if ("F".equals(result.getDecisionResult())) {
            return null;
        }
        BizDecisionMonitor.elementParseError(this, value);
        return null;
    }

    @Override
    public DecisonHeavyToLightResult resolve(Map<String, Object> facts) {
        Object obj = MapUtils.isNotEmpty(facts) ? JSONObject.parseObject(JSONObject.toJSONString(facts), DecisonHeavyToLightResult.class) : null;
        return resolve(obj);

    }

    @Override
    public BizDecisionDoLendElementEnum elementProvided() {
        return BizDecisionDoLendElementEnum.DOCKING_DO_LEND;
    }
}
