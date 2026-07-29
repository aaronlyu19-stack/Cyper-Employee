package cn.caijiajia.lendengine.lendapply.service.route.decision.service;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author limingliang
 */
@SuppressWarnings("DuplicatedCode")
@Slf4j
@Service
public class BizDecisionFactorySupport {

    @Autowired
    private ApplicationContext applicationContext;

    public <T extends IElementProvider> void assembleResolverMap(Class<T> clz, Map<String, T> resolverServiceMap, int resolverBeanCount) {
        applicationContext.getBeansOfType(clz).values().forEach(resolver -> {
            String key = resolver.elementProvided().getKey();
            if (resolverServiceMap.containsKey(key)) {
                LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.PARAM_RESOLVER_DEFINITION_DUPLICATE.getMsg(), key,
                        resolver.getClass().getSimpleName(), resolverServiceMap.get(key).getClass().getSimpleName()));
                throw ExceptionUtils.newClientException(ErrorRspCode.PARAM_RESOLVER_DEFINITION_DUPLICATE);
            }
            resolverServiceMap.put(key, resolver);
        });
        if (resolverServiceMap.size() < resolverBeanCount) {
            // 防止因为外部化的原因，导致相关bean未能正确加载
            throw ExceptionUtils.newClientException(ErrorRspCode.TARGET_BEAN_LOAD_ERROR, clz.getSimpleName());
        }
    }

    public void assembleGeneralResolverMap(Class<? extends IBizDecisionGeneralStrategyInputResolver<?>> clz, Map<String, IBizDecisionGeneralStrategyInputResolver<?>> resolverServiceMap, int resolverBeanCount) {
        applicationContext.getBeansOfType(clz).values().forEach(resolver -> {
            String key = resolver.elementProvided().getKey();
            if (resolverServiceMap.containsKey(key)) {
                LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.PARAM_RESOLVER_DEFINITION_DUPLICATE.getMsg(), key,
                        resolver.getClass().getSimpleName(), resolverServiceMap.get(key).getClass().getSimpleName()));
                throw ExceptionUtils.newClientException(ErrorRspCode.PARAM_RESOLVER_DEFINITION_DUPLICATE);
            }
            resolverServiceMap.put(key, resolver);
        });
        LELog.info(log, () -> "通用策略「" + clz.getSimpleName() + "」输入项处理器，已初始化数量：" + resolverServiceMap.size());
        if (resolverServiceMap.size() < resolverBeanCount) {
            // 防止因为外部化的原因，导致相关bean未能正确加载
            throw ExceptionUtils.newClientException(ErrorRspCode.TARGET_BEAN_LOAD_ERROR, clz.getSimpleName());
        }
    }

}
