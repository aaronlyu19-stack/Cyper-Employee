package cn.caijiajia.customercenter.common.bizflow;

import cn.caijiajia.tp.starter.core.Dtp;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * bizflow配置
 *
 * @author 付晓飞
 * @date 2025/5/20 19:13
 */
@Configuration
public class BizFlowConfiguration {

    private final Integer corePoolSize = 20;

    private final Integer maxPoolSize = 50;

    private final Integer queueCapacity = 1000;

    private final Integer keepAliveSeconds = 300;

    private final Integer awaitSeconds = 10;

    /**
     * 执行或重试线程池 需要应用方根据自己实际业务数量灵活配置
     */
    @Bean(name = "bizflowThreadPoolExecutor")
    @Dtp(name = "bizflow线程池")
    public ThreadPoolTaskExecutor executorForBizFlow() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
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

}
