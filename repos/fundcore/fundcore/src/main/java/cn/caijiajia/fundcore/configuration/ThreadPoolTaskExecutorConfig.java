package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.tp.starter.core.Dtp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author liangboran
 */
@Slf4j
@EnableAsync
@Configuration
public class ThreadPoolTaskExecutorConfig {

    public static final String UPLOAD_TASK_EXECUTOR = "uploadTaskExecutor";
    public static final String SYNC_LIMIT_TASK_EXECUTOR = "syncLimitTaskExecutor";
    public static final String SYNC_LOAN_LOCK_STAGE_TASK_EXECUTOR = "syncLoanLockStageTaskExecutor";

    /**
     * 线程池配置
     * @return
     */
    @Bean(name = UPLOAD_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor threadPoolTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("fund-upload-");
        executor.setCorePoolSize(10);
        executor.setQueueCapacity(1000);
        executor.setMaxPoolSize(100);
        executor.setAllowCoreThreadTimeOut(true);
        executor.setKeepAliveSeconds(60);
        // 该方法用来设置 线程池关闭 的时候 等待 所有任务都完成后，再继续 销毁 其他的 Bean，这样这些 异步任务 的 销毁 就会先于 数据库连接池对象 的销毁
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 同步额度任务执行器
     *
     * @return {@link ThreadPoolTaskExecutor }
     */
    @Bean(name = SYNC_LIMIT_TASK_EXECUTOR)
    @Dtp(name = SYNC_LIMIT_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor syncLimitTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setThreadNamePrefix("fundcore-sync-limit-");
        executor.setAllowCoreThreadTimeOut(true);
        executor.setKeepAliveSeconds(60);
        // 有界队列
        executor.setQueueCapacity(1000);
        // 该方法用来设置 线程池关闭 的时候 等待 所有任务都完成后，再继续 销毁 其他的 Bean，这样这些 异步任务 的 销毁 就会先于 数据库连接池对象 的销毁
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 修改拒绝策略为使用当前线程执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 初始化线程池
        executor.initialize();
        return executor;
    }

    /**
     * 轻资产异步同步还款计划任务执行器
     * @return {@link ThreadPoolTaskExecutor }
     */
    @Bean(name = SYNC_LOAN_LOCK_STAGE_TASK_EXECUTOR)
    @Dtp(name = SYNC_LOAN_LOCK_STAGE_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor syncLoanLockStageTaskExecutor() {
        ThreadPoolTaskExecutor result = new ThreadPoolTaskExecutor();
        result.setCorePoolSize(10);
        result.setMaxPoolSize(20);
        result.setThreadNamePrefix("fundcore-sync-loan-lock-stage-");
        result.setAllowCoreThreadTimeOut(true);
        result.setKeepAliveSeconds(60);
        result.setQueueCapacity(1000);
        // 该方法用来设置线程池关闭的时候，等待所有任务都完成后，再继续销毁其他的Bean，这样这些异步任务的销毁就会先于数据库连接池对象的销毁
        result.setWaitForTasksToCompleteOnShutdown(true);
        result.setRejectedExecutionHandler((runnable, executor) -> {
            // 抛出异常，让调用方知道任务被拒绝
            throw new java.util.concurrent.RejectedExecutionException("线程池拒绝任务，任务信息：" + runnable + "，线程池信息：" + executor);
        });
        // 初始化线程池
        result.initialize();
        return result;
    }
}
