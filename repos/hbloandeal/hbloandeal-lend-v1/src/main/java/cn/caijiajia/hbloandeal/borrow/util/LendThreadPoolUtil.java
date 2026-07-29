package cn.caijiajia.hbloandeal.borrow.util;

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
public class LendThreadPoolUtil {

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
}