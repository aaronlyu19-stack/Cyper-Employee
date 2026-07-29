package cn.caijiajia.loancore.component.util;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SchedulerExt
 *
 * @author wangzhicheng
 **/
public class SchedulerExt {
    private static final Logger log = LoggerFactory.getLogger(SchedulerExt.class);
    private static final int MAX_WAIT_TASK_COUNT = 1000;
    private SchedulerExt.ThreadPoolExecutorExt executor;

    /**
     * 构造函数
     *
     * @param nThread 线程数
     * @param maxWaitTaskCount 最大等待任务数
     */
    public SchedulerExt(int nThread, int maxWaitTaskCount) {
        this.executor = new SchedulerExt.ThreadPoolExecutorExt(nThread, Math.max(1, Math.min(maxWaitTaskCount, MAX_WAIT_TASK_COUNT)));
    }

    /**
     * 添加任务
     *
     * @param task 任务
     * @throws InterruptedException 中断异常
     */
    public void shed(Runnable task) throws InterruptedException {
        this.executor.semaphoreAcquire();
        this.executor.submit(task);
    }

    /**
     * shutdown
     *
     */
    public void shutdown() {
        this.executor.shutdown();
    }

    /**
     * getWaitingTaskCount
     *
     * @return 等待中的任务数
     */
    public int getWaitingTaskCount() {
        return this.executor.getQueue().size();
    }

    /**
     * awaitTermination
     *
     */
    public void awaitTermination() {
        try {
            this.executor.awaitTermination(9223372036854775807L, TimeUnit.DAYS);
        } catch (InterruptedException var2) {
            log.error("", var2);
        }

    }

    /**
     * availableAddtions
     *
     * @return 剩余可用的添加数
     */
    public int availableAddtions() {
        return this.executor.availableAddtions();
    }

    /**
     * ThreadPoolExecutorExt
     *
     */
    private class ThreadPoolExecutorExt extends ThreadPoolExecutor {
        private Semaphore semaphore;

        public ThreadPoolExecutorExt(int nThread, int maxWaitTaskCount) {
            super(Math.max(1, nThread), Math.max(1, nThread), 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue());
            if (maxWaitTaskCount < 0) {
                throw new IllegalArgumentException("maxWaitTaskCount不能小于0");
            } else {
                if (maxWaitTaskCount > 0) {
                    this.semaphore = new Semaphore(Math.min(maxWaitTaskCount, 1000));
                }

            }
        }

        @Override
        protected void afterExecute(Runnable r, Throwable t) {
            this.semaphoreRelease();
            super.afterExecute(r, t);
        }

        /**
         * semaphoreAcquire
         *
         * @throws InterruptedException 中断异常
         */
        public void semaphoreAcquire() throws InterruptedException {
            if (this.semaphore != null) {
                this.semaphore.acquire();
            }
        }

        /**
         * semaphoreRelease
         *
         */
        public void semaphoreRelease() {
            if (this.semaphore != null) {
                this.semaphore.release();
            }
        }

        /**
         * availableAddtions
         *
         * @return result
         */
        public int availableAddtions() {
            return this.semaphore == null ? 2147483647 : this.semaphore.availablePermits();
        }
    }
}
