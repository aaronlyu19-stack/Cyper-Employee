package cn.caijiajia.lendengine.lendapply.service.middleware.async;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LeCommonThreadPoolExecutor {

    private final ThreadPerTaskExecutor threadPerTaskExecutor = new ThreadPerTaskExecutor();
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    /**
     * @return 获取可以立即执行任务的线程池
     */
    public Executor executorImmediate() {
        ThreadPoolExecutor threadPoolExecutor = taskExecutor.getThreadPoolExecutor();
        int count = threadPoolExecutor.getQueue().size();
        if (count > 0) {
            long completedTaskCount = threadPoolExecutor.getCompletedTaskCount();
            log.warn("公共线程池中有任务积压，创建新线程执行，已完成任务: {}，积压任务: {}", completedTaskCount, count);
            return threadPerTaskExecutor;
        }
        return taskExecutor;
    }

    public void execute(Runnable runnable) {
        ThreadPoolExecutor threadPoolExecutor = taskExecutor.getThreadPoolExecutor();
        printAlert(threadPoolExecutor);
        taskExecutor.execute(runnable);
    }

    private void printAlert(ThreadPoolExecutor threadPoolExecutor) {
        int count = threadPoolExecutor.getQueue().size();
        if (count > 0) {
            long completedTaskCount = threadPoolExecutor.getCompletedTaskCount();
            log.warn("公共线程池中有任务积压, 已完成任务: {}，积压任务: {}", completedTaskCount, count);
        }
    }

    public static final class ThreadPerTaskExecutor implements Executor {

        private final ThreadFactory threadFactory = createThreadFactory();

        private static ThreadFactory createThreadFactory() {
            ThreadFactoryBuilder builder = new ThreadFactoryBuilder();
            builder.setNameFormat("le-per-task-%d");
            return builder.build();
        }

        @SuppressWarnings("AlibabaAvoidManuallyCreateThread")
        @Override
        public void execute(Runnable r) {
            threadFactory.newThread(r).start();
        }
    }
}
