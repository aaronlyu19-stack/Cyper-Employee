package cn.caijiajia.repayengine.service.test.base;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.confplus.starter.feignclient.AppConfigClient;
import cn.caijiajia.feign.client.CjjFeignClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.service.producer.RabbitTemplate;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.test.mock.config.AppConfigClientMock;
import cn.caijiajia.repayengine.service.test.mock.repayengine.process.P025004Mock;
import cn.caijiajia.schedulerplus.client.JobDispatcher;
import cn.caijiajia.schedulerplus.client.JobExecutorRegister;
import cn.caijiajia.schedulerplus.client.JobManager;
import cn.caijiajia.schedulerplus.client.JobZkClient;
//import cn.caijiajia.zookeeper.client.ZooKeeperTemplate;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mockito.Mockito;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.InstantiationAwareBeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.PriorityOrdered;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/7/7
 */
@Slf4j
@Component
public class BeanPostProcessor implements ApplicationContextAware, InstantiationAwareBeanPostProcessor, PriorityOrdered {

    @Autowired
    private P025004Mock replaceRepayApplyBizFlowP025004Service;

    private ApplicationContext applicationContext;

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (beanName.equals(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004)) {
            // 如果遇到需要替换的Bean，我们直接换成自己实现的bean
            // 这里的myConfig要继承自defaultConfig，否则引用的地方会报错
            return replaceRepayApplyBizFlowP025004Service;
        }
        if (bean instanceof AppConfigClient) {
            return new AppConfigClientMock(applicationContext);
        }
        if (StringUtils.equals(StringUtils.lowerCase(beanName), "AppConfigFeignClient".toLowerCase())) {
            return new AppConfigClientMock(applicationContext);
        }
        return bean;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    List<Class<?>> clzList = Lists.newArrayList(
            RabbitTemplate.class,
            RepayEngineProducer.class,
            S3Service.class,
            RedisService.class,
            JobDispatcher.class,
            JobExecutorRegister.class,
            JobZkClient.class,
            JobManager.class,
            //ZooKeeperTemplate.class,
            CjjFeignClient.class
    );


    @Override
    public Object postProcessBeforeInstantiation(Class<?> beanClass, String beanName) throws BeansException {
        if (clzList.stream().anyMatch(clz -> clz.equals(beanClass))) {
            return Mockito.mock(beanClass);
        }
        return null;
    }

    @Override
    public int getOrder() {
        return PriorityOrdered.HIGHEST_PRECEDENCE;
    }
}
