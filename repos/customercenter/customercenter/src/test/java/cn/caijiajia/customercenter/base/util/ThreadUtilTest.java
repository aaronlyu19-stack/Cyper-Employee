package cn.caijiajia.customercenter.base.util;

import org.junit.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

public class ThreadUtilTest {

    @Test
    public void testExecute() {
        // Setup
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(10);
        executor.setKeepAliveSeconds(10);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("test");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();

        final Runnable runnable = () -> {
            throw new RuntimeException("test");
        };
        ThreadUtil.execute(executor, runnable, "scene");
    }
}
