package cn.caijiajia.repayengine.service.util;

import brave.Tracing;
import brave.propagation.CurrentTraceContext;
import brave.propagation.TraceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Supplier;

/**
 * 线程处理工具类
 *
 * @author wangtaotao
 * @date 2025/1/8 17:33
 */
@Slf4j
public class ThreadUtil {


    /**
     * 异步线程执行，执行异常时打印 warn 日志
     *
     * @param executor 线程池
     * @param runnable 线程任务
     */
    public static void execute(ThreadPoolTaskExecutor executor, Runnable runnable) {
        try {
            executor.submit(Tracing.current().currentTraceContext().wrap(runnable));
        } catch (NullPointerException npe) {
            log.warn("异步线程执行异常:提交任务为空", npe);
        } catch (RejectedExecutionException ree) {
            log.warn("异步线程执行异常:任务提交被拒");
            throw ree;
        } catch (Exception e) {
            log.error("异步线程执行异常", e);
            throw e;
        }
    }

    /**
     * 异步线程提交，执行异常时打印 warn 日志
     *
     * @param <V>          泛型
     * @param executor     线程池
     * @param callable     线程任务
     * @param defaultValue 默认值
     */
    public static <V> Future<V> submit(ThreadPoolTaskExecutor executor, Callable<V> callable, V defaultValue) {
        return executor.submit(() -> {
            if (callable == null) {
                log.warn("异步Callable提交执行异常：提交任务为空");
                return defaultValue;
            }
            try {
                return Tracing.current().currentTraceContext().wrap(callable).call();
            } catch (RejectedExecutionException ree) {
                log.warn("异步Callable提交执行异常：任务提交被拒");
                throw ree;
            } catch (Exception e) {
                log.error("异步Callable提交执行异常", e);
            }
            return defaultValue;
        });
    }

    /**
     * 在当前 Brave TraceContext 下包装 Supplier,供 CompletableFuture.supplyAsync 使用,
     * 避免跨线程执行时 ThreadLocal(traceId/spanId/MDC) 丢失。
     *
     * @param supplier 原始 Supplier
     * @param <V>      返回值泛型
     * @return 绑定了当前 TraceContext 的 Supplier
     */
    public static <V> Supplier<V> wrapSupplier(Supplier<V> supplier) {
        Tracing tracing = Tracing.current();
        if (tracing == null) {
            return supplier;
        }
        CurrentTraceContext currentTraceContext = tracing.currentTraceContext();
        TraceContext context = currentTraceContext.get();
        return () -> {
            try (CurrentTraceContext.Scope ignored = currentTraceContext.maybeScope(context)) {
                return supplier.get();
            }
        };
    }

}
