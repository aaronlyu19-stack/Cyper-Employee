package cn.caijiajia.lendengine.lendapply.service.route.decision.api;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * @author limingliang
 */
public interface IBizDecisionElementOutputResolver<T> extends IElementProvider {

    default Object resolveObj(Map<String, Object> facts) {
        return MapUtils.getObject(facts, elementProvided().getKey());
    }

    default T resolve(Map<String, Object> facts) {
        Object obj = resolveObj(facts);
        return resolve(obj);
    }

    T resolve(Object value);
}
