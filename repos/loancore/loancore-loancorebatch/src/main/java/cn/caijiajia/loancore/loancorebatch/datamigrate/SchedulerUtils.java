package cn.caijiajia.loancore.loancorebatch.datamigrate;


import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;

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
}
