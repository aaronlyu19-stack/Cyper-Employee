package cn.caijiajia.lendengine.base;

import cn.caijiajia.lendengine.base.beanmodify.service.BeanModifyPerformer;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class LeCommonBeanPostProcessor implements BeanPostProcessor {

    @Autowired
    private BeanModifyPerformer beanModifyPerformer;

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return beanModifyPerformer.simpleResolve(bean, beanName);
    }
}
