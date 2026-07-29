package cn.caijiajia.channelcoreapi.util;

import brave.Tracing;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

/**
 * 线程处理工具类
 *
 * @author 黄士民
 * @date 2025/1/8 17:33
 */
@Slf4j
public class ThreadUtil {


    /**
     * 异步线程执行，执行异常时打印 warn 日志
     *
     * @param executor 线程池
     * @param runnable 线程任务
     * @param scene    场景
     */
    public static void execute(ThreadPoolTaskExecutor executor, Runnable runnable, String scene) {
        try {
            executor.submit(Tracing.current().currentTraceContext().wrap(runnable));
        } catch (NullPointerException npe) {
            LoggerUtil.warn("异步线程执行异常:提交任务为空", scene, log, npe);
        } catch (RejectedExecutionException ree) {
            LoggerUtil.warn("异步线程执行异常:任务提交被拒", scene, log, executor.getThreadNamePrefix());
            throw ree;
        } catch (Exception e) {
            LoggerUtil.error("异步线程执行异常", scene, e);
            throw e;
        }
    }

    /**
     * 异步线程提交，执行异常时打印 warn 日志
     *
     * @param <V>          泛型
     * @param executor     线程池
     * @param callable     线程任务
     * @param scene        场景
     * @param defaultValue 默认值
     */
    public static <V> Future<V> submit(ThreadPoolTaskExecutor executor, Callable<V> callable, String scene, V defaultValue) {
        return executor.submit(() -> {
            if (callable == null) {
                LoggerUtil.warn("异步Callable提交执行异常：提交任务为空", scene, log);
                return defaultValue;
            }
            try {
                return Tracing.current().currentTraceContext().wrap(callable).call();
            } catch (RejectedExecutionException ree) {
                LoggerUtil.warn("异步Callable提交执行异常：任务提交被拒", scene, log, executor.getThreadNamePrefix());
                throw ree;
            } catch (Exception e) {
                LoggerUtil.error("异步Callable提交执行异常", scene, e);
            }
            return defaultValue;
        });
    }

}
