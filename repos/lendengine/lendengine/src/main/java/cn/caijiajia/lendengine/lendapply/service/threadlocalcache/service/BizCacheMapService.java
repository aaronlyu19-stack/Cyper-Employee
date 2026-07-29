package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import com.google.common.collect.Maps;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 */
@Service
@SuppressWarnings({"rawtypes", "NullableProblems", "java:S1452"})
public class BizCacheMapService implements InitializingBean, ApplicationContextAware {

    private final Map<LendBizCacheEnum, IBizCacheService<?, ?>> serviceMap = Maps.newHashMap();
    private ApplicationContext applicationContext;

    public IBizCacheService<?, ?> service(LendBizCacheEnum lendBizCacheEnum) {
        return serviceMap.get(lendBizCacheEnum);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, IBizCacheService> map = applicationContext.getBeansOfType(IBizCacheService.class);
        map.forEach((name, bizCacheService) -> serviceMap.put(bizCacheService.cacheEnum(), bizCacheService));
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
