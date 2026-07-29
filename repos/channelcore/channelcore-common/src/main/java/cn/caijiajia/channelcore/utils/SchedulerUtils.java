package cn.caijiajia.channelcore.utils;


import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import org.apache.commons.lang3.ObjectUtils;

import java.util.function.Consumer;

/**
 * 调度任务工具类
 *
 * @author wangtaotao
 * @date 2020/11/25
 */
public class SchedulerUtils {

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
     * 调度执行job
     *
     * @param scheduler
     * @param runnable
     * @throws InterruptedException
     */
    public static void scheduler(SchedulerExt scheduler, Runnable runnable) throws InterruptedException {
        if (scheduler != null) {
            scheduler.sched(runnable);
        } else {
            runnable.run();
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread
     * @return
     */
    public static SchedulerExt getSchedulerExt(Integer nThread, Integer maxWaitTaskCount) {
        return new SchedulerExt(ObjectUtils.defaultIfNull(nThread, 10), ObjectUtils.defaultIfNull(maxWaitTaskCount, 500));
    }
}
