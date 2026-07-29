package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.service;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionFactorySupport;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionGeneralResolverFactory implements InitializingBean {

    /**
     * 开始时相关的 bean 的数量，此值没有特殊用途，无需特殊关注
     * 无意义
     */
    private static final int PARAM_RESOLVER_BEAN_INIT_COUNT = 1;
    private final Map<BizDecisionGeneralEnum, Map<String, ? extends IBizDecisionGeneralStrategyInputResolver<?>>> generalResolverMap = Maps.newHashMap();
    @Autowired
    private BizDecisionFactorySupport bizDecisionFactorySupport;

    public IBizDecisionGeneralStrategyInputResolver<?> resolve(BizDecisionGeneralEnum bizDecisionGeneralEnum, String paramKey) {
        Map<String, ? extends IBizDecisionGeneralStrategyInputResolver<?>> resolverServiceMap = generalResolverMap.get(bizDecisionGeneralEnum);
        return resolverServiceMap.get(paramKey);
    }

    @Override
    public void afterPropertiesSet() {
        for (BizDecisionGeneralEnum bizDecisionGeneralEnum : BizDecisionGeneralEnum.values()) {
            Map<String, IBizDecisionGeneralStrategyInputResolver<?>> resolverServiceMap = Maps.newHashMap();
            generalResolverMap.put(bizDecisionGeneralEnum, resolverServiceMap);
            Class<? extends IBizDecisionGeneralStrategyInputResolver<?>> resolverClz = bizDecisionGeneralEnum.getResolverClz();
            try {
                bizDecisionFactorySupport.assembleGeneralResolverMap(resolverClz, resolverServiceMap, PARAM_RESOLVER_BEAN_INIT_COUNT);
            } catch (Exception e) {
                LELog.error(log, e, () -> LogPayLoad.of("决策处理模块初始化发生异常", bizDecisionGeneralEnum, resolverClz.getSimpleName()));
                throw e;
            }
        }
    }
}
