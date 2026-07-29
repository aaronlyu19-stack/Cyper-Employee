package cn.caijiajia.fundcore.util;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class ExecutorServiceUtil {

    private static final ListeningExecutorService EXECUTOR_SERVICE;

    static {
        final ThreadFactory threadFactory = new ThreadFactoryBuilder()
                .setNameFormat("ExecutorServiceUtil-%d")
                .setDaemon(true)
                .build();
//        EXECUTOR_SERVICE = MoreExecutors
//                .listeningDecorator(Executors.newFixedThreadPool(2 * Runtime.getRuntime().availableProcessors() + 1, threadFactory));
        EXECUTOR_SERVICE = MoreExecutors
                .listeningDecorator(Executors.newFixedThreadPool(5, threadFactory));
    }

    /**
     * 先清线程（ThreadLocal）的缓存，避免线程池缓存的问题
     */
    public static void execute(Runnable cmd) {
        EXECUTOR_SERVICE.execute(cmd);
    }

    public static ListenableFuture<Object> submit(Callable<Object> cmd) {
        return EXECUTOR_SERVICE.submit(cmd);
    }

    public static Executor getExecutor() {
        return EXECUTOR_SERVICE;
    }

}
