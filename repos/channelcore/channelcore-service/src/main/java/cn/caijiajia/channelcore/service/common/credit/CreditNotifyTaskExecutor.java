package cn.caijiajia.channelcore.service.common.credit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * <pre>
 * 授信回调异步执行
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/14
 */
@Slf4j
@Component
public class CreditNotifyTaskExecutor implements InitializingBean, DisposableBean {

    @Value("${channelcore.credit.notify.pool.task.executor.corePoolSize:10}")
    private Integer corePoolSize;
    @Value("${channelcore.credit.notify.task.executor.maxPoolSize:20}")
    private Integer maxPoolSize;
    @Value("${channelcore.credit.notify.task.executor.queueCapacity:1000}")
    private Integer queueCapacity;
    @Value("${channelcore.credit.notify.task.executor.keepAliveSeconds:300}")
    private Integer keepAliveSeconds;

    private ThreadPoolTaskExecutor taskExecutor;

    /**
     * 异步回调
     *
     * @param task
     */
    public void asyncNotify(Runnable task) {
        log.info("CreditNotify async");
        taskExecutor.submit(task);
    }

    @Override
    public void afterPropertiesSet() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setQueueCapacity(queueCapacity);
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("CreditNotify-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        log.info("CreditNotify taskExecutor initialize");
        this.taskExecutor = executor;
    }

    @Override
    public void destroy() {
        this.taskExecutor.shutdown();
        log.info("CreditNotify taskExecutor shutdown");
    }
}
