package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 并行任务执行器
 *
 * <p>提供统一的并行任务执行能力，支持多个任务并行执行、超时控制、异常处理等功能</p>
 *
 * <h3>主要功能：</h3>
 * <ul>
 *   <li>并行执行多个任务，提升性能</li>
 *   <li>支持超时控制，防止任务执行时间过长</li>
 *   <li>统一的异常处理，单个任务失败不影响其他任务</li>
 *   <li>灵活的任务定义，支持任意返回类型</li>
 * </ul>
 *
 * <h3>使用示例：</h3>
 * <pre>{@code
 * // 示例1：执行多个独立任务
 * List<String> results = parallelTaskExecutor.executeParallel(
 *     Arrays.asList(
 *         () -> fetchUserInfo(uid),
 *         () -> fetchDeviceInfo(uid),
 *         () -> fetchCardInfo(uid)
 *     ),
 *     3000L,
 *     "获取用户数据"
 * );
 *
 * // 示例2：使用建造者模式
 * ParallelTaskExecutor.ParallelTaskBuilder<JSONObject> builder =
 *     parallelTaskExecutor.newBuilder();
 *
 * builder.addTask(() -> obtainData(...), "灰度内取数")
 *        .addTask(() -> featureQueryApiAdaptor.obtainData(...), "非灰度取数")
 *        .timeout(3000L)
 *        .execute();
 *
 * List<JSONObject> results = builder.getResults();
 * }</pre>
 *
 * @author 黄士民
 * @date 2025/11/13
 */
@Slf4j
@Component
public class ParallelTaskExecutor {

    /**
     * 并行调用专用线程池
     * 核心线程数10，最大线程数20，队列容量500
     */
    @Resource(name = "obtainParamsExecutor")
    private Executor obtainParamsExecutor;

    @Autowired
    private Configs configs;

    /**
     * 默认超时时间（毫秒）
     */
    private static final long DEFAULT_TIMEOUT_MILLIS = 5000L;


    /**
     * 并行执行多个任务（使用默认超时时间）
     *
     * @param tasks 任务列表
     * @param taskDescription 任务描述（用于日志）
     * @param <T> 任务返回类型
     * @param bank  银行
     * @return 任务结果列表，与任务列表顺序一致，失败的任务返回 null
     */
    public <T> List<T> executeParallel(List<Supplier<T>> tasks, String taskDescription, String bank) {
        long timeOut = configs.getQueryTimeOutConfig().getOrDefault(CommonConstant.OBTAIN_TIME_OUT_KEY, (int) DEFAULT_TIMEOUT_MILLIS);
        return executeParallel(tasks, timeOut, taskDescription, bank);
    }

    /**
     * 并行执行多个任务（指定超时时间和bank参数）
     *
     * <p>执行流程：</p>
     * <ol>
     *   <li>将所有任务提交到线程池并行执行</li>
     *   <li>在每个子线程执行前，显式设置bank到ThreadLocal</li>
     *   <li>等待所有任务完成或超时</li>
     *   <li>收集所有任务的结果（超时或失败的任务返回 null）</li>
     * </ol>
     *
     * @param tasks 任务列表
     * @param timeoutMillis 超时时间（毫秒）
     * @param taskDescription 任务描述（用于日志）
     * @param bank 资方标识（显式传入，设置到子线程ThreadLocal）
     * @param <T> 任务返回类型
     * @return 任务结果列表，与任务列表顺序一致，失败的任务返回 null
     */
    public <T> List<T> executeParallel(List<Supplier<T>> tasks, long timeoutMillis, String taskDescription, String bank) {
        long startTime = System.currentTimeMillis();

        if (tasks == null || tasks.isEmpty()) {
            log.warn("并行任务列表为空, taskDescription={}", taskDescription);
            return new ArrayList<>();
        }

        // 创建异步任务，包装原始任务以传递ThreadLocal上下文
        List<CompletableFuture<T>> futures = tasks.stream()
                .map(task -> CompletableFuture.supplyAsync(() -> {
                    // 在子线程中显式设置bank到ThreadLocal
                    DbKeyThreadlocalStore.setBankThreadLocal(bank);
                    try {
                        return task.get();
                    } finally {
                        // 清理子线程的ThreadLocal，避免线程池复用时的上下文污染
                        DbKeyThreadlocalStore.clearBankThreadLocal();
                    }
                }, obtainParamsExecutor))
                .toList();

        // 等待所有任务完成（带超时控制）
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );

        try {
            allFutures.get(timeoutMillis, TimeUnit.MILLISECONDS);
            log.info("并行任务全部完成, taskDescription={}, bank={}, 任务数={}, 总耗时={}ms",
                    taskDescription, bank, tasks.size(), System.currentTimeMillis() - startTime);
        } catch (TimeoutException e) {
            log.error("并行任务超时, taskDescription={}, bank={}, 任务数={}, 超时时间={}ms",
                    taskDescription, bank, tasks.size(), timeoutMillis);
        } catch (Exception e) {
            log.error("并行任务执行异常, taskDescription={}, bank={}, 任务数={}",
                    taskDescription, bank, tasks.size(), e);
        }

        // 收集结果（使用 getNow 避免阻塞，未完成的任务返回 null）
        List<T> results = futures.stream()
                .map(future -> future.getNow(null))
                .collect(Collectors.toList());

        long totalTime = System.currentTimeMillis() - startTime;
        long successCount = results.stream().filter(r -> r != null).count();
        log.info("并行任务结果收集完成, taskDescription={}, bank={}, 成功数={}/{}, 总耗时={}ms",
                taskDescription, bank, successCount, tasks.size(), totalTime);

        return results;
    }

    /**
     * 创建并行任务建造者
     *
     * @param <T> 任务返回类型
     * @return 建造者实例
     */
    public <T> ParallelTaskBuilder<T> newBuilder() {
        return new ParallelTaskBuilder<>(this);
    }

    /**
     * 并行任务建造者
     *
     * <p>提供更灵活的任务定义方式，支持链式调用</p>
     *
     * @param <T> 任务返回类型
     */
    public static class ParallelTaskBuilder<T> {
        private final ParallelTaskExecutor executor;
        private final List<TaskWrapper<T>> taskWrappers = new ArrayList<>();
        private long timeoutMillis = DEFAULT_TIMEOUT_MILLIS;
        private String taskDescription = "未命名任务组";
        private String bank;

        private ParallelTaskBuilder(ParallelTaskExecutor executor) {
            this.executor = executor;
        }

        /**
         * 添加一个任务
         *
         * @param task 任务
         * @param taskName 任务名称（用于日志）
         * @return 建造者实例
         */
        public ParallelTaskBuilder<T> addTask(Supplier<T> task, String taskName) {
            this.taskWrappers.add(new TaskWrapper<>(task, taskName, null));
            return this;
        }

        /**
         * 添加一个带标识的任务
         *
         * @param taskKey 任务标识（用于后续通过key获取结果）
         * @param task 任务
         * @param taskName 任务名称（用于日志）
         * @return 建造者实例
         */
        public ParallelTaskBuilder<T> addTask(String taskKey, Supplier<T> task, String taskName) {
            this.taskWrappers.add(new TaskWrapper<>(task, taskName, taskKey));
            return this;
        }

        /**
         * 设置超时时间
         *
         * @param timeoutMillis 超时时间（毫秒）
         * @return 建造者实例
         */
        public ParallelTaskBuilder<T> timeout(long timeoutMillis) {
            this.timeoutMillis = timeoutMillis;
            return this;
        }

        /**
         * 设置任务描述
         *
         * @param taskDescription 任务描述
         * @return 建造者实例
         */
        public ParallelTaskBuilder<T> description(String taskDescription) {
            this.taskDescription = taskDescription;
            return this;
        }

        /**
         * 设置资方标识
         *
         * @param bank 资方标识
         * @return 建造者实例
         */
        public ParallelTaskBuilder<T> bank(String bank) {
            this.bank = bank;
            return this;
        }

        /**
         * 执行所有任务
         *
         * @return 建造者实例（用于获取结果）
         */
        public ParallelTaskBuilder<T> execute() {
            long startTime = System.currentTimeMillis();

            if (taskWrappers.isEmpty()) {
                log.warn("并行任务列表为空, taskDescription={}", taskDescription);
                return this;
            }

            // 为每个任务包装日志（注意：ThreadLocal上下文传递在executeParallel中统一处理）
            List<Supplier<T>> tasks = taskWrappers.stream()
                    .map(wrapper -> (Supplier<T>) () -> {
                        long taskStartTime = System.currentTimeMillis();
                        try {
                            T result = wrapper.task.get();
                            log.info("并行子任务完成, taskName={}, 耗时={}ms",
                                    wrapper.taskName, System.currentTimeMillis() - taskStartTime);
                            return result;
                        } catch (Exception e) {
                            log.error("并行子任务失败, taskName={}, 耗时={}ms",
                                    wrapper.taskName, System.currentTimeMillis() - taskStartTime, e);
                            return null;
                        }
                    })
                    .collect(Collectors.toList());

            // 执行任务（如果设置了bank，则使用带bank参数的方法；否则使用父线程ThreadLocal的方法）
            List<T> results;
            if (bank == null) {
                log.warn("并行任务未指定bank, taskDescription={}", taskDescription);
                return this;
            }

            results = executor.executeParallel(tasks, timeoutMillis, taskDescription, bank);

            // 将结果存储到 taskWrappers 中
            for (int i = 0; i < results.size() && i < taskWrappers.size(); i++) {
                taskWrappers.get(i).result = results.get(i);
            }

            return this;
        }

        /**
         * 获取所有任务的结果
         *
         * @return 任务结果列表，与任务添加顺序一致
         */
        public List<T> getResults() {
            return taskWrappers.stream()
                    .map(wrapper -> wrapper.result)
                    .collect(Collectors.toList());
        }

        /**
         * 获取指定任务的结果
         *
         * @param index 任务索引（从0开始）
         * @return 任务结果，失败或超时返回 null
         */
        public T getResult(int index) {
            if (index < 0 || index >= taskWrappers.size()) {
                return null;
            }
            return taskWrappers.get(index).result;
        }

        /**
         * 根据任务标识获取结果
         *
         * @param taskKey 任务标识
         * @return 任务结果，失败或超时返回 null
         */
        public T getResult(String taskKey) {
            if (taskKey == null) {
                return null;
            }
            // 使用 Optional.ofNullable 而不是 findFirst，避免 result 为 null 时抛出 NPE
            TaskWrapper<T> wrapper = taskWrappers.stream()
                    .filter(w -> taskKey.equals(w.taskKey))
                    .findFirst()
                    .orElse(null);

            return wrapper != null ? wrapper.result : null;
        }

        /**
         * 获取所有任务结果的Map（仅包含有taskKey的任务）
         *
         * @return 任务key到结果的映射
         */
        public java.util.Map<String, T> getResultsMap() {
            java.util.Map<String, T> resultMap = new java.util.HashMap<>();
            for (TaskWrapper<T> wrapper : taskWrappers) {
                if (wrapper.taskKey != null) {
                    resultMap.put(wrapper.taskKey, wrapper.result);
                }
            }
            return resultMap;
        }

        /**
         * 任务包装器
         */
        private static class TaskWrapper<T> {
            private final Supplier<T> task;
            private final String taskName;
            private final String taskKey;
            private T result;

            private TaskWrapper(Supplier<T> task, String taskName, String taskKey) {
                this.task = task;
                this.taskName = taskName;
                this.taskKey = taskKey;
            }
        }
    }
}