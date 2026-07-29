package cn.caijiajia.paymentengine.service.factory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 15:18
 */
@Service
public class ThreadPoolTaskExecutorBeanFactory {

    @Value("${bizflowThreadPool.corePoolSize}")
    private Integer bizflowCorePoolSize;
    @Value("${bizflowThreadPool.maxPoolSize}")
    private Integer bizflowMaxPoolSize;
    @Value("${bizflowThreadPool.queueCapacity}")
    private Integer bizflowQueueCapacity;
    @Value("${bizflowThreadPool.keepAliveSeconds}")
    private Integer bizflowKeepAliveSeconds;
    @Bean(name = "bizflowThreadPoolExecutor")
    public ThreadPoolTaskExecutor createBizflowThreadPoolExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(bizflowCorePoolSize);
        executor.setMaxPoolSize(bizflowMaxPoolSize);
        executor.setQueueCapacity(bizflowQueueCapacity);
        executor.setKeepAliveSeconds(bizflowKeepAliveSeconds);
        return executor;
    }


    @Value("${oneClickBingCardThreadPool.corePoolSize}")
    private Integer oneClickCorePoolSize;
    @Value("${oneClickBingCardThreadPool.maxPoolSize}")
    private Integer oneClickMaxPoolSize;
    @Value("${oneClickBingCardThreadPool.queueCapacity}")
    private Integer oneClickQueueCapacity;
    @Value("${oneClickBingCardThreadPool.keepAliveSeconds}")
    private Integer oneClickKeepAliveSeconds;
    @Bean(name = "paymentengineOneClickBindCardExecutor")
    public ThreadPoolTaskExecutor createOneClickBindCardProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(oneClickCorePoolSize);
        executor.setMaxPoolSize(oneClickMaxPoolSize);
        executor.setQueueCapacity(oneClickQueueCapacity);
        executor.setKeepAliveSeconds(oneClickKeepAliveSeconds);
        return executor;
    }

    @Value("${commonAsyncBindCardThreadPool.corePoolSize}")
    private Integer commonAsyncCorePoolSize;
    @Value("${commonAsyncBindCardThreadPool.maxPoolSize}")
    private Integer commonAsyncMaxPoolSize;
    @Value("${commonAsyncBindCardThreadPool.queueCapacity}")
    private Integer commonAsyncQueueCapacity;
    @Value("${commonAsyncBindCardThreadPool.keepAliveSeconds}")
    private Integer commonAsyncKeepAliveSeconds;
    @Bean(name = "paymentengineCommonAsyncBindCardExecutor")
    public ThreadPoolTaskExecutor createCommonAsyncBindCardProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(commonAsyncCorePoolSize);
        executor.setMaxPoolSize(commonAsyncMaxPoolSize);
        executor.setQueueCapacity(commonAsyncQueueCapacity);
        executor.setKeepAliveSeconds(commonAsyncKeepAliveSeconds);
        return executor;
    }
}
