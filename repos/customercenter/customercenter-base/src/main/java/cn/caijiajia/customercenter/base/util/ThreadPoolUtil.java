package cn.caijiajia.customercenter.base.util;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.concurrent.*;

/**
 * @author 黄昊
 * @description: 线程工具
 * @date 2024/5/15 3:05 PM
 * ThreadPoolExecutor参数解释
 * 1.corePoolSize 核心线程池大小
 * 2.maximumPoolSize 线程池最大容量大小
 * 3.keepAliveTime 线程池空闲时，线程存活的时间
 * 4.TimeUnit 时间单位
 * 5.ThreadFactory 线程工厂
 * 6.BlockingQueue任务队列
 * 7.RejectedExecutionHandler 线程拒绝策略
 */
public class ThreadPoolUtil {

    /**
     * 创建一个单线程的ExecutorService实例。
     * 如果有新的任务提交，且队列已满，那么任务将被拒绝执行。
     *
     * @return ExecutorService 单线程的ExecutorService实例
     */
    public static ExecutorService newSingleThreadExecutor() {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("customercenter-pool-%d").build();
        return new ThreadPoolExecutor(1, 1,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(51200),
                namedThreadFactory,
                new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * 创建一个固定线程数的线程池。
     *
     * @param nThreads           线程池中的线程数。一旦被创建，线程数将固定不变。
     * @param threadPoolCapacity 线程池所使用的队列容量。如果为null，则队列容量无限制。
     * @return ExecutorService 线程池对象
     */
    public static ExecutorService newFixedThreadExecutor(int nThreads, Integer threadPoolCapacity) {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("customercenter-pool-%d").build();
        return new ThreadPoolExecutor(nThreads, nThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(threadPoolCapacity), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * 创建一个固定线程数的线程池。
     * 参数:
     * nThreads - 线程池中的线程数量。
     * 返回值:
     * ExecutorService - 返回一个固定线程数的线程池对象。
     */
    public static ExecutorService newFixedThreadExecutor(int nThreads) {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("customercenter-pool-%d").build();
        return new ThreadPoolExecutor(nThreads, nThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(51200), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * 创建一个缓存线程池。
     * <p>此线程池的核心线程数为0，最大线程数为51200。如果线程空闲时间超过60秒，线程将被终止并从池中移除。
     * 使用的队列为SynchronousQueue，即直接提交到执行线程而没有队列容量。
     * 拒绝策略为AbortPolicy，当线程池无法执行任务时，将抛出RejectedExecutionException异常。
     *
     * @return ExecutorService 线程池对象
     */
    public static ExecutorService newCachedThreadExecutor() {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("customercenter-pool-%d").build();
        return new ThreadPoolExecutor(0, 51200,
                60L, TimeUnit.SECONDS,
                new SynchronousQueue<>(), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }
}
