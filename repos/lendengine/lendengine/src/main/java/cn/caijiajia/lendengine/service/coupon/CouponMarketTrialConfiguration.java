package cn.caijiajia.lendengine.service.coupon;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author 黄昊
 * @date 2024/6/18 3:18 PM
 */
@Configuration
public class CouponMarketTrialConfiguration {

    @Value("${coupon.trial.threadpool.core.size}")
    private Integer corePoolSize = 0;

    @Value("${coupon.trial.threadpool.max.size}")
    private Integer maxPoolSize = 100;

    @Value("${coupon.trial.threadpool.keep.alive.seconds}")
    private Integer keepAliveSeconds = 300;

    @Value("${coupon.trial.threadpool.queue.capacity}")
    private Integer queueCapacity = 1000;

    @Value("${coupon.trial.threadpool.await.seconds}")
    private Integer awaitSeconds = 10;

    @Bean("couponTrialExecutor")
    public ThreadPoolTaskExecutor getCouponTrialExecutorTreadPollTaskExecutor() {
        return getThreadPoolTaskExecutor(corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity, "couponMarketTrial-", awaitSeconds);
    }

    private ThreadPoolTaskExecutor getThreadPoolTaskExecutor(Integer coreLogPoolSize, Integer maxLogPoolSize, Integer keepLogAliveSeconds, Integer queueLogCapacity, String threadNamePrefix, Integer awaitLogSeconds) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreLogPoolSize);
        executor.setMaxPoolSize(maxLogPoolSize);
        executor.setKeepAliveSeconds(keepLogAliveSeconds);
        executor.setQueueCapacity(queueLogCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitLogSeconds);
        executor.initialize();
        return executor;
    }

}
