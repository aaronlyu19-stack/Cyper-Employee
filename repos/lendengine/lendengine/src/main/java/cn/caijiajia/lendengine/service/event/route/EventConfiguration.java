package cn.caijiajia.lendengine.service.event.route;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.SimpleApplicationEventMulticaster;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;


import java.util.concurrent.ThreadPoolExecutor;

@Configuration(value = "leEventConfiguration")
public class EventConfiguration {
    private final Integer coreLogPoolSize = 5;
    private final Integer maxLogPoolSize = 80;
    private final Integer keepLogAliveSeconds = 60;
    private final Integer queueLogCapacity = 1000;
    private final Integer awaitLogSeconds = 10;

    @Bean("asyncEventThreadPoolTaskExecutor")
    public ThreadPoolTaskExecutor getThreadPoolTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreLogPoolSize);
        executor.setMaxPoolSize(maxLogPoolSize);
        executor.setKeepAliveSeconds(keepLogAliveSeconds);
        executor.setQueueCapacity(queueLogCapacity);
        executor.setThreadNamePrefix("event-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitLogSeconds);
        executor.initialize();
        return executor;
    }


    @Bean
    public SimpleApplicationEventMulticaster applicationEventMulticaster(
            @Qualifier("asyncEventThreadPoolTaskExecutor") ThreadPoolTaskExecutor threadPoolTaskExecutor,
            @Qualifier("eventErrorHandler") EventErrorHandler eventErrorHandler) {
        final SimpleApplicationEventMulticaster simpleApplicationEventMulticaster =
                new SimpleApplicationEventMulticaster();
        simpleApplicationEventMulticaster.setTaskExecutor(threadPoolTaskExecutor);
        simpleApplicationEventMulticaster.setErrorHandler(eventErrorHandler);
        return simpleApplicationEventMulticaster;
    }


}
