package cn.caijiajia.lendengine.base.beanmodify.service;

import cn.caijiajia.lendengine.base.beanmodify.api.IBeanModifyStrategy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class BeanModifyPerformer {

    @Autowired
    private BeanModifyResolverFactory beanModifyResolverFactory;

    public Object simpleResolve(Object bean, String beanName) {
        if (StringUtils.isBlank(beanName)) {
            return bean;
        }
        IBeanModifyStrategy strategy = beanModifyResolverFactory.resolve(beanName);
        if (strategy == null) {
            return bean;
        }
        Object result = strategy.postProcessAfterInitialization(bean, beanName);
        if (result == null) {
            return bean;
        }
        return result;
    }
}
