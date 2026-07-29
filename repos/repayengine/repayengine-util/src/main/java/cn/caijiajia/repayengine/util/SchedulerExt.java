package cn.caijiajia.repayengine.util;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author houjun
 * @date 2018/6/5 13:45
 */
@Slf4j
public class SchedulerExt {
    private static final int MAX_WAIT_TASK_COUNT = 1000;

    private ThreadPoolExecutorExt executor;


    public SchedulerExt(int nThread, int maxWaitTaskCount) {
        executor = new ThreadPoolExecutorExt(nThread, Math.max(1, Math.min(maxWaitTaskCount, MAX_WAIT_TASK_COUNT)));
    }

    public void sched(Runnable task) throws InterruptedException {
        executor.semaphoreAcquire();
        executor.submit(task);
    }

    public void shutdown() {
        executor.shutdown();
    }

    public int getWaitingTaskCount() {
        return executor.getQueue().size();
    }

    public void awaitTermination() {
        try {
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.DAYS);
        } catch (InterruptedException e) { //NOSONAR
            log.error("", e);
        }
    }

    public int availableAddtions() {
        return executor.availableAddtions();
    }


    private class ThreadPoolExecutorExt extends ThreadPoolExecutor {
        private static final int MAX_WAIT_TASK_COUNT = 1000;
        private Semaphore semaphore;

        /**
         * @param nThread          线程池中的最大线程数，当小于等于0时，则取1
         * @param maxWaitTaskCount 允许的最大等待任务数[0,1000],当取0时，表示允许的最大等待任务数没有限制
         */
        ThreadPoolExecutorExt(int nThread, int maxWaitTaskCount) {
            super(Math.max(1, nThread), Math.max(1, nThread), 0L, TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>());
            if (maxWaitTaskCount < 0) {
                throw new IllegalArgumentException("maxWaitTaskCount不能小于0");
            }
            if (maxWaitTaskCount > 0) {
                semaphore = new Semaphore(Math.min(maxWaitTaskCount, MAX_WAIT_TASK_COUNT));
            }
        }

        @Override
        protected void afterExecute(Runnable r, Throwable t) {
            semaphoreRelease();
            super.afterExecute(r, t);
        }

        void semaphoreAcquire() throws InterruptedException {
            if (semaphore != null) {
                semaphore.acquire();
            }
        }

        void semaphoreRelease() {
            if (semaphore != null) {
                semaphore.release();
            }
        }

        int availableAddtions() {
            if (semaphore == null) {
                return Integer.MAX_VALUE;
            }
            return semaphore.availablePermits();
        }
    }
}
