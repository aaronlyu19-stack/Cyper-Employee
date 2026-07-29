package cn.caijiajia.repayfront.util;

import brave.Tracing;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * <pre>
 * 线程池工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Slf4j
public class ThreadPoolUtil {

    /**
     * 多任务并发执行
     *
     * @param executor
     * @param supplierList
     * @param <T>
     * @return
     */
    public static <T> List<T> supplyAsync(ThreadPoolTaskExecutor executor, List<Supplier<T>> supplierList) {
        try {
            List<CompletableFuture<T>> taskList = supplierList.stream()
                    .map(supplier -> CompletableFuture.supplyAsync(supplier, executor)).collect(Collectors.toList());
            CompletableFuture.allOf(taskList.toArray(new CompletableFuture[0])).join();
            return taskList.stream().map(CompletableFuture::join).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("线程池执行异常", e);
            throw new RuntimeException("线程池执行异常");
        }
    }

    /**
     * 异步采样执行
     *
     * @param executor 线程池
     * @param runnable 线程
     */
    public static void samplingExecute(ThreadPoolTaskExecutor executor, int probability, int weight, Runnable runnable) {
        if (hitSample(probability, weight)) {
            executor.submit(Tracing.current().currentTraceContext().wrap(runnable));
        }
    }

    /**
     * 是否采样
     *
     * @param probability 分布概率
     * @param weight      权重总数
     * @return
     */
    private static boolean hitSample(int probability, int weight) {
        try {
            //在总权重中抽取随机样本
            int random = (int) Math.floor(Math.random() * weight);
            return random <= probability;
        } catch (Exception e) {
            return true;
        }
    }

}
