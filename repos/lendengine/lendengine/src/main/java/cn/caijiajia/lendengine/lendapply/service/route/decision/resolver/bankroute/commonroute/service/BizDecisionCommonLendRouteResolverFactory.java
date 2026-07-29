package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.service;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.api.IBizDecisionCommonLendRouteInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionFactorySupport;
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
public class BizDecisionCommonLendRouteResolverFactory implements InitializingBean {

    /**
     * 开始时相关的 bean 的数量，此值没有特殊用途，无需特殊关注
     */
    private static final int PARAM_RESOLVER_BEAN_INIT_COUNT = 1;
    private final Map<String, IBizDecisionCommonLendRouteInputResolver> resolverServiceMap = Maps.newHashMap();
    @Autowired
    private BizDecisionFactorySupport bizDecisionFactorySupport;

    public IBizDecisionCommonLendRouteInputResolver resolve(String paramKey) {
        return resolverServiceMap.get(paramKey);
    }

    @Override
    public void afterPropertiesSet() {
        bizDecisionFactorySupport.assembleResolverMap(IBizDecisionCommonLendRouteInputResolver.class, resolverServiceMap, PARAM_RESOLVER_BEAN_INIT_COUNT);
    }
}
