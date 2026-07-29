package cn.caijiajia.lendengine.lendfront.configuration;

import cn.caijiajia.tp.starter.core.Dtp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * Created by zengxiaojie on 2019/11/29.
 */
@Configuration
public class LFConfigurations {

    @Value("${le.front.threadpool.core.size}")
    private Integer corePoolSize = 20;

    @Value("${le.front.threadpool.max.size}")
    private Integer maxPoolSize = 50;

    @Value("${le.front.threadpool.keep.alive.seconds}")
    private Integer keepAliveSeconds = 60;

    @Value("${le.front.threadpool.queue.capacity}")
    private Integer queueCapacity = 50;

    @Value("${le.front.threadpool.await.seconds}")
    private Integer awaitSeconds = 10;

    @Value("${le.front.log.threadpool.core.size}")
    private Integer coreLogPoolSize = 50;

    @Value("${le.front.log.threadpool.max.size}")
    private Integer maxLogPoolSize = 80;

    @Value("${le.front.log.threadpool.keep.alive.seconds}")
    private Integer keepLogAliveSeconds = 60;

    @Value("${le.front.log.threadpool.queue.capacity}")
    private Integer queueLogCapacity = 60;

    @Value("${le.front.log.threadpool.await.seconds}")
    private Integer awaitLogSeconds = 10;

    /** 试算专用线程池配置参数 以下  **/
    @Value("${le.trialscheme.threadpool.core.size}")
    private Integer trialSchemeCorePoolSize = 10;

    @Value("${le.trialscheme.threadpool.max.size}")
    private Integer trialSchemeMaxSize = 50;

    @Value("${le.trialscheme.threadpool.keep.alive.seconds}")
    private Integer trialSchemeKeepAliveSeconds = 60;

    @Value("${le.trialscheme.threadpool.queue.capacity}")
    private Integer trialSchemeQueueCapacity = 50;

    @Value("${le.trialscheme.threadpool.await.seconds}")
    private Integer trialSchemeAwaitSeconds = 10;
    /** 试算专用线程池配置参数 以上  **/

    @Bean("asyncThreadPoolTaskExecutor")
    @Dtp(name = "LE异步执行线程池")
    public ThreadPoolTaskExecutor getAsyncTreadPollTaskExecutor() {
        return getThreadPoolTaskExecutor(corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity, "frontSync-", awaitSeconds);
    }

    @Bean("asyncLogThreadPoolTaskExecutor")
    @Dtp(name = "输入项获取线程池")
    public ThreadPoolTaskExecutor getAsyncLogTreadPollTaskExecutor() {
        return getThreadPoolTaskExecutor(coreLogPoolSize, maxLogPoolSize, keepLogAliveSeconds, queueLogCapacity, "frontLogSync-", awaitLogSeconds);
    }

    @Bean("trialSchemeThreadPoolTaskExecutor")
    @Dtp(name = "试算专用线程池")
    public ThreadPoolTaskExecutor getTrialSchemeThreadPoolTaskExecutor() {
        return getThreadPoolTaskExecutor(trialSchemeCorePoolSize, trialSchemeMaxSize, trialSchemeKeepAliveSeconds, trialSchemeQueueCapacity, "trialScheme-", trialSchemeAwaitSeconds);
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
