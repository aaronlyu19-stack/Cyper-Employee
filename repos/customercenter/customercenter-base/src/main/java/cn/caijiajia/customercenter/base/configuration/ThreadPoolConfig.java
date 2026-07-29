package cn.caijiajia.customercenter.base.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置
 *  配置全局通用的默认线程池，非重要场景的任务可以提交执行
 *
 * @author 付晓飞
 * @date 2024/5/24 11:30 上午
 */
@Configuration
public class ThreadPoolConfig {

    @Value("${cc.common.threadpool.core.size}")
    private Integer corePoolSize = 10;

    @Value("${cc.common.threadpool.max.size}")
    private Integer maxPoolSize = 50;

    @Value("${cc.common.threadpool.keep.alive.seconds}")
    private Integer keepAliveSeconds = 60;

    @Value("${cc.common.threadpool.queue.capacity}")
    private Integer queueCapacity = 100;

    @Value("${cc.common.threadpool.await.seconds}")
    private Integer awaitSeconds = 10;

    @Value("${cc.main.threadpool.core.size}")
    private Integer corePoolSizeMain = 20;

    @Value("${cc.main.threadpool.max.size}")
    private Integer maxPoolSizeMain = 100;

    @Value("${cc.main.threadpool.keep.alive.seconds}")
    private Integer keepAliveSecondsMain = 60;

    @Value("${cc.main.threadpool.queue.capacity}")
    private Integer queueCapacityMain = 20;

    @Value("${cc.main.threadpool.await.seconds}")
    private Integer awaitSecondsMain = 10;

    /**
     * 默认线程池: 核心线程数10，最大线程数50，队列长度50，线程存活时间60秒，线程名称前缀common-
     *      任务拒绝执行策略：丢弃
     *
     * @return 线程池
     */
    @Bean("commonThreadPoolTaskExecutor")
    public ThreadPoolTaskExecutor commonThreadPoolTaskExecutor() {
        return getThreadPoolTaskExecutor(corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity, "common-",
                awaitSeconds, new ThreadPoolExecutor.DiscardPolicy());
    }

    /**
     * 查询图片线程池: 核心线程数10，最大线程数50，队列长度50，线程存活时间60秒，线程名称前缀common-
     *      任务拒绝执行策略：丢弃
     *
     * @return 线程池
     */
    @Bean("taskExecutorForQueryImage")
    public ThreadPoolTaskExecutor taskExecutorForQueryImage() {
        return getThreadPoolTaskExecutor(corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity, "common-",
                awaitSeconds, new ThreadPoolExecutor.DiscardPolicy());
    }


    /**
     * 主要线程池: 核心线程数20，最大线程数50，队列长度50，线程存活时间60秒，线程名称前缀common-
     *      任务拒绝执行策略：当前线程执行
     * @return  线程池
     */
    @Bean("mainThreadPoolTaskExecutor")
    public ThreadPoolTaskExecutor mainThreadPoolTaskExecutor() {
        return getThreadPoolTaskExecutor(corePoolSizeMain, maxPoolSizeMain, keepAliveSecondsMain, queueCapacityMain, "main-",
                awaitSecondsMain, new ThreadPoolExecutor.CallerRunsPolicy());
    }

    private ThreadPoolTaskExecutor getThreadPoolTaskExecutor(Integer coreLogPoolSize,
                                                             Integer maxLogPoolSize,
                                                             Integer keepLogAliveSeconds,
                                                             Integer queueLogCapacity,
                                                             String prefix,
                                                             Integer awaitLogSeconds,
                                                             RejectedExecutionHandler handler) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreLogPoolSize);
        executor.setMaxPoolSize(maxLogPoolSize);
        executor.setKeepAliveSeconds(keepLogAliveSeconds);
        executor.setQueueCapacity(queueLogCapacity);
        executor.setThreadNamePrefix(prefix);
        executor.setRejectedExecutionHandler(handler);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitLogSeconds);
        executor.initialize();
        return executor;
    }

}
