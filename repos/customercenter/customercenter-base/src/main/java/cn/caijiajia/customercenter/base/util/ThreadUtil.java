package cn.caijiajia.customercenter.base.util;

import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

/**
 * 线程工具类
 *
 * @author 付晓飞
 * @date 2024/5/24 11:46 上午
 */
@Slf4j
public final class ThreadUtil {

    /**
     * 异步线程执行，执行异常时打印 warn 日志
     *
     * @param executor 线程池
     * @param runnable 线程任务
     * @param scene    场景
     */
    public static void execute(ThreadPoolTaskExecutor executor, Runnable runnable, String scene) {
        executor.execute(() -> {
            try {
                runnable.run();
            } catch (NullPointerException npe) {
                LogUtil.warn("异步线程执行异常：提交任务为空", scene, log, npe);
            } catch (RejectedExecutionException ree) {
                LogUtil.warn("异步线程执行异常：任务提交被拒", scene, log, executor.getThreadNamePrefix());
                throw ree;
            } catch (Exception e) {
                LogUtil.error("异步线程执行异常", scene, e);
                throw e;
            }
        });
    }

    /**
     * 异步线程执行，执行异常时打印 warn 日志，并且按照重试次数进行重试
     *
     * @param executor   线程池
     * @param runnable   线程任务
     * @param scene      场景
     * @param retryTimes 重试次数
     */
    public static void executeWithRetry(ThreadPoolTaskExecutor executor, Runnable runnable, String scene, int retryTimes) {
        executor.execute(() -> {
            int retryCount = 0;
            boolean success = false;
            while (retryCount < retryTimes && !success) {
                if (retryCount > 0) {
                    LogUtil.warn("异步线程执行异常：重试第" + retryCount + "次", scene);
                    try {
                        // 重试时随机休眠 0-500ms
                        Thread.sleep(RandomUtil.randomInt(0, 500));
                    } catch (InterruptedException e) {
                        // 线程中断时设置中断信息并退出
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                try {
                    runnable.run();
                    success = true;
                } catch (NullPointerException npe) {
                    LogUtil.warn("异步线程执行异常：提交任务为空", scene, npe);
                } catch (RejectedExecutionException ree) {
                    LogUtil.warn("异步线程执行异常：任务提交被拒", scene, executor.getThreadNamePrefix());
                    throw ree;
                } catch (Exception e) {
                    LogUtil.error("异步线程执行异常", scene, e);
                    throw e;
                }
                retryCount++;
            }
        });
    }

    /**
     * 异步线程提交，执行异常时打印 warn 日志
     *
     * @param <V> 泛型
     * @param executor 线程池
     * @param callable 线程任务
     * @param scene    场景
     * @param defaultValue 默认值
     */
    public static <V> Future<V> submit(ThreadPoolTaskExecutor executor, Callable<V> callable, String scene, V defaultValue) {
        return executor.submit(() -> {
            if (callable == null) {
                LogUtil.warn("异步Callable提交执行异常：提交任务为空", scene, log);
                return defaultValue;
            }
            try {
                return callable.call();
            } catch (RejectedExecutionException ree) {
                LogUtil.warn("异步Callable提交执行异常：任务提交被拒", scene, log, executor.getThreadNamePrefix());
                throw ree;
            } catch (Exception e) {
                LogUtil.error("异步Callable提交执行异常", scene, e);
            }
            return defaultValue;
        });
    }

    /**
     * 异步线程提交，执行异常时打印 warn 日志
     *
     * @param <V> 泛型
     * @param executor 线程池
     * @param runnable 线程任务
     * @param scene    场景
     * @param defaultValue 默认值
     */
    public static <V> Future<V> submit(ThreadPoolTaskExecutor executor, Runnable runnable, String scene, V defaultValue) {
        return executor.submit(() -> {
            if (runnable == null) {
                LogUtil.warn("异步Callable提交执行异常：提交任务为空", scene, log);
                return defaultValue;
            }
            try {
                runnable.run();
            } catch (RejectedExecutionException ree) {
                LogUtil.warn("异步线程提交执行异常：任务提交被拒", scene, log, executor.getThreadNamePrefix());
                throw ree;
            } catch (Exception e) {
                LogUtil.error("异步线程提交执行异常", scene, e);
                throw e;
            }
            return defaultValue;
        });
    }


    /**
     * 异步线程提交，执行异常时打印 warn 日志
     *
     * @param executor 线程池
     * @param runnable 线程任务
     * @param scene    场景
     */
    public static Future<?> submit(ThreadPoolTaskExecutor executor, Runnable runnable, String scene) {
        return executor.submit(() -> {
            if (runnable == null) {
                LogUtil.warn("异步Callable提交执行异常：提交任务为空", scene, log);
                return;
            }
            try {
                runnable.run();
            } catch (RejectedExecutionException ree) {
                LogUtil.warn("异步线程提交执行异常：任务提交被拒", scene, log, executor.getThreadNamePrefix());
                throw ree;
            } catch (Exception e) {
                LogUtil.error("异步线程提交执行异常", scene, e);
            }
        });
    }

}
