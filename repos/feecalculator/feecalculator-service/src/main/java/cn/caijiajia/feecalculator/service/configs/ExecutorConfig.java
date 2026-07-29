package cn.caijiajia.feecalculator.service.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;


/**
 * @author zhangxin
 * @date 2021-03-11 10:00
 */
@Configuration
public class ExecutorConfig {

    @Value("${thread.pool.task.executor.corePoolSize:20}")
    private Integer corePoolSize;

    @Value("${thread.pool.task.executor.maxPoolSize:50}")
    private Integer maxPoolSize;

    @Value("${thread.pool.task.executor.queueCapacity:1000}")
    private Integer queueCapacity;

    @Value("${thread.pool.task.executor.keepAliveSeconds:300}")
    private Integer keepAliveSeconds;

    @Bean("taskExecutor")
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setRejectedExecutionHandler(new TaskExecutorRejectedHandler());
        return executor;
    }
}
