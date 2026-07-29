package cn.caijiajia.loancore.component.util;

import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.function.Consumer;

/**
 * 调度任务工具类
 *
 */
public class SchedulerUtils {

    /**
     * 通用异步处理方法
     *
     * @param dataList 要处理的数据列表（如文件路径列表）
     * @param nThread 线程数
     * @param maxThread 最大线程数
     * @param consumer 处理每个数据项的函数
     * @param <T> 数据项类型
     * @throws InterruptedException 线程中断异常
     */
    public static <T> void asyncExecute(List<T> dataList,
                                        Integer nThread,
                                        Integer maxThread,
                                        Consumer<T> consumer) throws InterruptedException {
        if (CollectionUtils.isEmpty(dataList)){
            return;
        }
        SchedulerExt scheduler = createSchedulerExt(nThread, maxThread);
        try {
            for (T data : dataList) {
                SchedulerUtils.scheduler(scheduler, data, consumer);
            }
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 调度执行job
     *
     * @param scheduler 调度器
     * @param t 待处理的数据
     * @param consumer 消费者
     * @param <T> 数据类型
     * @throws InterruptedException 中断异常
     */
    public static <T> void scheduler(SchedulerExt scheduler,
                                     T t,
                                     Consumer<T> consumer) throws InterruptedException {
        if (scheduler != null) {
            scheduler.shed(() -> consumer.accept(t));
        } else {
            consumer.accept(t);
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread 线程数
     * @param maxThread 最大线程数
     * @return 调度对象
     */
    private static SchedulerExt createSchedulerExt(Integer nThread, Integer maxThread) {
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, maxThread);
        }
        return scheduler;
    }

}
