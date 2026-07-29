package cn.caijiajia.payment.service.common;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

/**
 * @author qmac
 * @date 18/1/29
 */
@Service
public class SpringContextWrapper implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public Object getBeanByName(String beanName) {
        return applicationContext.getBean(beanName);
    }

    public  <T> T getBean4NameClass(String beanName, Class<T> clazz) {
        return applicationContext.getBean(beanName, clazz);
    }
}
