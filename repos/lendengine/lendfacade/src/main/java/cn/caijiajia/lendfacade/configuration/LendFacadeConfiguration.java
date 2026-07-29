package cn.caijiajia.lendfacade.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author zengxiaojie
 * @date 2019/11/29
 */
@Configuration
public class LendFacadeConfiguration {

    @Value("${lendfacade.match.threadpool.core.size}")
    private Integer corePoolSize = 20;

    @Value("${lendfacade.match.threadpool.max.size}")
    private Integer maxPoolSize = 50;

    @Value("${lendfacade.match.threadpool.keep.alive.seconds}")
    private Integer keepAliveSeconds = 60;

    @Value("${lendfacade.match.threadpool.queue.capacity}")
    private Integer queueCapacity = 50;

    @Value("${lendfacade.match.threadpool.await.seconds}")
    private Integer awaitSeconds = 10;


    @Bean("asyncSaveMatchLogThreadPoolExecutor")
    public ThreadPoolTaskExecutor getAsyncTreadPollTaskExecutor() {
        return getThreadPoolTaskExecutor(corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity, "lendMatch-", awaitSeconds);
    }

    private ThreadPoolTaskExecutor getThreadPoolTaskExecutor(Integer coreLogPoolSize, Integer maxLogPoolSize, Integer keepLogAliveSeconds, Integer queueLogCapacity, String s, Integer awaitLogSeconds) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreLogPoolSize);
        executor.setMaxPoolSize(maxLogPoolSize);
        executor.setKeepAliveSeconds(keepLogAliveSeconds);
        executor.setQueueCapacity(queueLogCapacity);
        executor.setThreadNamePrefix(s);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitLogSeconds);
        executor.initialize();
        return executor;
    }

}
