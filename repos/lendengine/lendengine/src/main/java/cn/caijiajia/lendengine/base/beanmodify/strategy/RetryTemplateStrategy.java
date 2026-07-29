package cn.caijiajia.lendengine.base.beanmodify.strategy;

import cn.caijiajia.lendengine.base.beanmodify.api.IBeanModifyStrategy;
import cn.caijiajia.lendengine.base.beanmodify.constants.BeanModifyElementEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Service
public class RetryTemplateStrategy implements IBeanModifyStrategy {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof RetryTemplate) {
            ((RetryTemplate) bean).setRetryPolicy(new SimpleRetryPolicy(5));
        }
        return bean;
    }

    @Override
    public IElementProvided elementProvided() {
        return BeanModifyElementEnum.RETRY_TEMPLATE;
    }
}
