package cn.caijiajia.paymentengine.service.factory;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/02/22 10:38
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ThreadPoolTaskExecutorBeanFactoryTest {

    @InjectMocks
    private ThreadPoolTaskExecutorBeanFactory threadPoolTaskExecutorBeanFactory;

//    @Test
    public void test(){
//        threadPoolTaskExecutorBeanFactory.setBizflowCorePoolSize(20);
//        threadPoolTaskExecutorBeanFactory.setBizflowMaxPoolSize(20);
//        threadPoolTaskExecutorBeanFactory.setBizflowQueueCapacity(20);
//        threadPoolTaskExecutorBeanFactory.setBizflowKeepAliveSeconds(20);
//        threadPoolTaskExecutorBeanFactory.setOneClickCorePoolSize(20);
//        threadPoolTaskExecutorBeanFactory.setOneClickMaxPoolSize(20);
//        threadPoolTaskExecutorBeanFactory.setOneClickQueueCapacity(20);
//        threadPoolTaskExecutorBeanFactory.setOneClickKeepAliveSeconds(20);

        threadPoolTaskExecutorBeanFactory.createBizflowThreadPoolExecutor();
        threadPoolTaskExecutorBeanFactory.createOneClickBindCardProcessExecutor();
    }
}
