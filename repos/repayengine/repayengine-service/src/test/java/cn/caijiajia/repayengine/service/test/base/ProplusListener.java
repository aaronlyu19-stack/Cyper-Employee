package cn.caijiajia.repayengine.service.test.base;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;

import java.util.Properties;

@Slf4j
public class ProplusListener implements Ordered, ApplicationContextAware, ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    private ApplicationContext applicationContext;

    /**
     */
    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        Properties properties = new Properties();
        properties.setProperty("caijiajia.host", "");
        properties.put("spring.cloud.service-registry.auto-registration.enabled", Boolean.FALSE);
        ConfigurableEnvironment configurableEnvironment = event.getEnvironment();
        configurableEnvironment.getPropertySources().addFirst(new PropertiesPropertySource("tradeTest", properties));
        log.info("on touch ApplicationEnvironmentPreparedEvent");
    }

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
