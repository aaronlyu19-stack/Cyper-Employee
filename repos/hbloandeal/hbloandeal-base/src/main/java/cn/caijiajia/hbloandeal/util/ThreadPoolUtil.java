package cn.caijiajia.hbloandeal.util;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.concurrent.*;

/**
 * @program: hbloandeal
 * @description: 线程工具
 * @author: chenxinxin
 * @create: 2020-01-08 10:39
 * 使用谷歌的guava框架
 * ThreadPoolExecutor参数解释
 * 1.corePoolSize 核心线程池大小
 * 2.maximumPoolSize 线程池最大容量大小
 * 3.keepAliveTime 线程池空闲时，线程存活的时间
 * 4.TimeUnit 时间单位
 * 5.ThreadFactory 线程工厂
 * 6.BlockingQueue任务队列
 * 7.RejectedExecutionHandler 线程拒绝策略
 **/
public class ThreadPoolUtil {

    public static ExecutorService newSingleThreadExecutor() {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("vipship-pool-%d").build();
        return new ThreadPoolExecutor(1, 1,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(51200), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    public static ExecutorService newFixedThreadExecutor(int nThreads, Integer threadPoolCapacity) {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("vipship-pool-%d").build();
        return new ThreadPoolExecutor(nThreads, nThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(threadPoolCapacity), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    public static ExecutorService newFixedThreadExecutor(int nThreads) {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("vipship-pool-%d").build();
        return new ThreadPoolExecutor(nThreads, nThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(51200), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    public static ExecutorService newCachedThreadExecutor() {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("vipship-pool-%d").build();
        return new ThreadPoolExecutor(0, 51200,
                60L, TimeUnit.MILLISECONDS,
                new SynchronousQueue<>(), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * 创建一个动态线程池。
     * 这个线程池的特点是它具有一定的弹性，可以根据需要动态调整线程的数量。
     * 线程池的参数配置如下：
     * 最小线程数为100，最大线程数为500，线程保持活跃的时间为1分钟。
     * 线程池使用的队列是 LinkedBlockingQueue，容量为50。
     * 如果线程池达到最大容量，新提交的任务将被拒绝，此时会抛出RejectedExecutionException。
     *
     * @return 返回创建的动态线程池实例。
     */
    public static ExecutorService newDynamicThreadExecutor() {
        // 创建一个命名线程工厂，用于生成具有特定名称格式的线程
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("trialscheme-pool-%d").build();
        // 使用指定的参数创建ThreadPoolExecutor实例
        return new ThreadPoolExecutor(100, 500,
                1L, TimeUnit.MINUTES,
                new LinkedBlockingQueue<>(50), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

}