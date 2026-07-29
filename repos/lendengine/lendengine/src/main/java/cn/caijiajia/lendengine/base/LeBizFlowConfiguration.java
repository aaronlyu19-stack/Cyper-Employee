package cn.caijiajia.lendengine.base;

import cn.caijiajia.lendengine.base.bizflow.ThreadPoolTaskExecutorForBizFlow;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class LeBizFlowConfiguration {

    private final Integer corePoolSize = 20;

    private final Integer maxPoolSize = 50;

    private final Integer queueCapacity = 1000;

    private final Integer keepAliveSeconds = 300;

    private final Integer awaitSeconds = 10;

    /**
     * 执行或重试线程池 需要应用方根据自己实际业务数量灵活配置
     */
    @Bean(name = "bizflowThreadPoolExecutor")
    public ThreadPoolTaskExecutorForBizFlow executorForBizFlow() {
        ThreadPoolTaskExecutorForBizFlow executor = new ThreadPoolTaskExecutorForBizFlow();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("bizflow-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitSeconds);
        //修改拒绝策略为使用当前线程执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        //初始化线程池
        executor.initialize();
        return executor;
    }

    /**
     * 执行或重试线程池 需要应用方根据自己实际业务数量灵活配置
     */
    @Bean(name = "featureThreadPoolExecutor")
    public ThreadPoolTaskExecutorForBizFlow executorForFeatureHub() {
        ThreadPoolTaskExecutorForBizFlow executor = new ThreadPoolTaskExecutorForBizFlow();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("feature-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitSeconds);
        //修改拒绝策略为使用当前线程执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setAllowCoreThreadTimeOut(true);
        //初始化线程池
        executor.initialize();
        return executor;
    }
}
