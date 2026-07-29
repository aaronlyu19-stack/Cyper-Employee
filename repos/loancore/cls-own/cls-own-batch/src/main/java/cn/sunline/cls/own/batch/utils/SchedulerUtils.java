package cn.sunline.cls.own.batch.utils;


import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;

import java.util.function.Consumer;

/**
 * 调度任务工具类
 *
 * @author wangtaotao
 * @date 2020/11/25
 */
public class SchedulerUtils {

    public static final int MAX_WAIT_TASK_COUNT = 500;

    /**
     * 调度执行job
     *
     * @param scheduler
     * @param t
     * @param consumer
     * @param <T>
     * @throws InterruptedException
     */
    public static <T> void scheduler(SchedulerExt scheduler, T t, Consumer<T> consumer) throws InterruptedException {
        if (scheduler != null) {
            scheduler.sched(() -> {
                consumer.accept(t);
            });
        } else {
            consumer.accept(t);
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread 线程数量
     * @return SchedulerExt
     */
    public static SchedulerExt getSchedulerExt(int nThread) {
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        return scheduler;
    }
}
