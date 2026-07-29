package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.bo.CommonReqParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * 异步任务执行器
 * 用于并行执行多个异步任务，并收集结果
 *
 * @author 张能华、林选伟
 * @date 2025/11/18
 */
@Slf4j
public class AsyncTaskExecutor<T> {

    /**
     * 默认超时时间（毫秒）5秒
     */
    private static final long DEFAULT_TIMEOUT_MS = 5000L;

    /**
     * 默认最大任务数
     */
    private static final int DEFAULT_MAX_TASKS = 100;

    /**
     * 任务列表
     */
    private final List<AsyncTask<T>> tasks = new ArrayList<>();

    /**
     * 最大任务数限制
     */
    private final int maxTasks;

    /**
     * 公共请求参数（用于线程上下文传递）
     */
    private final CommonReqParams commonReqParams;

    /**
     * 业务流水号（用于日志）
     */
    private final String bizSerial;

    /**
     * 自定义线程池执行器
     */
    private final Executor executor;

    /**
     * 超时时间（毫秒）
     */
    private final long timeoutMs;

    /**
     * 执行状态标记，防止重复执行
     */
    private final AtomicBoolean executed = new AtomicBoolean(false);

    /**
     * 私有构造函数
     */
    private AsyncTaskExecutor(String bizSerial, Executor executor, long timeoutMs, int maxTasks) {
        this.bizSerial = bizSerial;
        this.executor = executor;
        this.timeoutMs = timeoutMs;
        this.maxTasks = maxTasks;
        this.commonReqParams = CommonReqParams.newInstanceCurrentThread();
    }

    /**
     * 创建执行器实例（使用默认超时时间5秒）
     *
     * @param bizSerial 业务流水号
     * @param executor  自定义线程池执行器
     * @param <T>       结果类型
     * @return 执行器实例
     * @throws IllegalArgumentException 如果参数无效
     */
    public static <T> AsyncTaskExecutor<T> create(String bizSerial, Executor executor) {
        return create(bizSerial, executor, DEFAULT_TIMEOUT_MS, DEFAULT_MAX_TASKS);
    }

    /**
     * 创建执行器实例（自定义超时时间）
     *
     * @param bizSerial 业务流水号
     * @param executor  自定义线程池执行器
     * @param timeoutMs 超时时间（毫秒）
     * @param <T>       结果类型
     * @return 执行器实例
     * @throws IllegalArgumentException 如果参数无效
     */
    public static <T> AsyncTaskExecutor<T> create(String bizSerial, Executor executor, long timeoutMs) {
        return create(bizSerial, executor, timeoutMs, DEFAULT_MAX_TASKS);
    }

    /**
     * 创建执行器实例（自定义超时时间和最大任务数）
     *
     * @param bizSerial 业务流水号
     * @param executor  自定义线程池执行器
     * @param timeoutMs 超时时间（毫秒）
     * @param maxTasks  最大任务数
     * @param <T>       结果类型
     * @return 执行器实例
     * @throws IllegalArgumentException 如果参数无效
     */
    public static <T> AsyncTaskExecutor<T> create(String bizSerial, Executor executor, long timeoutMs, int maxTasks) {
        validateCreateParams(bizSerial, executor, timeoutMs, maxTasks);
        return new AsyncTaskExecutor<>(bizSerial, executor, timeoutMs, maxTasks);
    }

    /**
     * 添加异步任务
     *
     * @param taskName 任务名称（用于日志和结果映射）
     * @param supplier 任务执行逻辑
     * @return 当前执行器实例（支持链式调用）
     * @throws IllegalArgumentException 如果参数无效
     * @throws IllegalStateException    如果执行器已执行过或任务数超过限制
     */
    public AsyncTaskExecutor<T> addTask(String taskName, Supplier<T> supplier) {
        validateAddTaskParams(taskName, supplier);
        checkNotExecuted();
        checkTaskLimit();
        tasks.add(new AsyncTask<>(taskName, supplier));
        return this;
    }

    /**
     * 执行所有任务并返回结果 Map
     * 此方法负责协调整个执行流程：
     * 1. 检查执行状态
     * 2. 创建异步任务
     * 3. 等待任务完成
     * 4. 收集并返回结果
     *
     * @return 任务名称到结果的映射（不可变Map）
     * @throws AsyncTaskExecutionException 如果任务执行过程中发生异常
     * @throws IllegalStateException       如果执行器已执行过
     */
    public Map<String, T> executeAndGetResults() {
        checkNotExecuted();
        markAsExecuted();

        try {
            return doExecute();
        } finally {
            clearTasks();
        }
    }

    /**
     * 执行核心逻辑
     */
    private Map<String, T> doExecute() {
        if (tasks.isEmpty()) {
            log.error("【AsyncTaskExecutor】没有任务需要执行, bizSerial-{}", bizSerial);
            return Collections.emptyMap();
        }

        List<CompletableFuture<TaskResult<T>>> futures = createFutures();
        List<TaskResult<T>> taskResults = waitForCompletion(futures);
        return collectResults(taskResults);
    }

    /**
     * 创建所有异步任务的 Future
     */
    private List<CompletableFuture<TaskResult<T>>> createFutures() {
        List<CompletableFuture<TaskResult<T>>> futures = new ArrayList<>(tasks.size());
        for (AsyncTask<T> task : tasks) {
            CompletableFuture<TaskResult<T>> future = createSingleFuture(task);
            futures.add(future);
        }
        return futures;
    }

    /**
     * 创建单个任务的 Future
     */
    private CompletableFuture<TaskResult<T>> createSingleFuture(AsyncTask<T> task) {
        return CompletableFuture.supplyAsync(() -> executeTask(task), executor);
    }

    /**
     * 执行单个任务（在异步线程中执行）
     */
    private TaskResult<T> executeTask(AsyncTask<T> task) {
        applyThreadContext();

        long startTime = System.currentTimeMillis();
        try {
            log.debug("【AsyncTaskExecutor】开始执行任务: {}, bizSerial-{}", task.getName(), bizSerial);

            T result = task.getSupplier().get();

            long duration = System.currentTimeMillis() - startTime;
            log.debug("【AsyncTaskExecutor】任务执行成功: {}, 耗时-{}ms, bizSerial-{}",
                    task.getName(), duration, bizSerial);

            return new TaskResult<>(task.getName(), result, null);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("【AsyncTaskExecutor】任务执行失败: {}, 耗时-{}ms, bizSerial-{}",
                    task.getName(), duration, bizSerial, e);
            return new TaskResult<>(task.getName(), null, e);
        }
    }

    /**
     * 应用线程上下文
     */
    private void applyThreadContext() {
        if (commonReqParams != null) {
            commonReqParams.applyToCurrentThread();
        }
    }

    /**
     * 等待所有任务完成
     */
    private List<TaskResult<T>> waitForCompletion(List<CompletableFuture<TaskResult<T>>> futures) {
        CompletableFuture<Void> allFuture = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );

        long startTime = System.currentTimeMillis();
        try {
            allFuture.get(timeoutMs, TimeUnit.MILLISECONDS);
            long duration = System.currentTimeMillis() - startTime;
            log.debug("【AsyncTaskExecutor】所有任务执行完成, 任务数-{}, 总耗时-{}ms, bizSerial-{}",
                    tasks.size(), duration, bizSerial);
        } catch (TimeoutException e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("【AsyncTaskExecutor】任务执行超时, 超时时间-{}ms, 已耗时-{}ms, bizSerial-{}",
                    timeoutMs, duration, bizSerial);
            cancelRemainingFutures(futures);
            //超时不影响其他任务结果获取
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("【AsyncTaskExecutor】任务执行被中断, bizSerial-{}", bizSerial, e);
            throw new AsyncTaskExecutionException("任务执行被中断, bizSerial=" + bizSerial, e);
        } catch (Exception e) {
            log.error("【AsyncTaskExecutor】等待任务完成时发生异常, bizSerial-{}", bizSerial, e);
            throw new AsyncTaskExecutionException("等待任务完成时发生异常, bizSerial=" + bizSerial, e);
        }

        return extractResults(futures);
    }

    /**
     * 取消剩余未完成的 Future
     */
    private void cancelRemainingFutures(List<CompletableFuture<TaskResult<T>>> futures) {
        for (CompletableFuture<TaskResult<T>> future : futures) {
            if (!future.isDone()) {
                future.cancel(true);
            }
        }
    }

    /**
     * 从 Future 列表中提取结果
     */
    private List<TaskResult<T>> extractResults(List<CompletableFuture<TaskResult<T>>> futures) {
        List<TaskResult<T>> results = new ArrayList<>(futures.size());
        for (CompletableFuture<TaskResult<T>> future : futures) {
            if (future.isDone() && !future.isCancelled()) {
                try {
                    results.add(future.join());
                } catch (Exception e) {
                    log.error("【AsyncTaskExecutor】获取任务结果失败, bizSerial-{}", bizSerial, e);
                }
            }
        }
        return results;
    }

    /**
     * 收集并组装结果 Map
     */
    private Map<String, T> collectResults(List<TaskResult<T>> taskResults) {
        Map<String, T> results = new HashMap<>(taskResults.size());
        List<String> failedTasks = new ArrayList<>();

        for (TaskResult<T> taskResult : taskResults) {
            if (taskResult.getException() == null) {
                results.put(taskResult.getTaskName(), taskResult.getResult());
            } else {
                failedTasks.add(taskResult.getTaskName());
                results.put(taskResult.getTaskName(), null);
            }
        }

        if (!failedTasks.isEmpty()) {
            log.error("【AsyncTaskExecutor】部分任务执行失败: {}, bizSerial-{}", failedTasks, bizSerial);
        }

        return Collections.unmodifiableMap(results);
    }

    /**
     * 清理任务列表，防止内存泄漏
     */
    private void clearTasks() {
        tasks.clear();
    }

    // ==================== 状态检查方法 ====================

    /**
     * 检查执行器是否已执行过
     */
    private void checkNotExecuted() {
        if (executed.get()) {
            throw new IllegalStateException("AsyncTaskExecutor已执行过，不能重复使用, bizSerial=" + bizSerial);
        }
    }

    /**
     * 检查任务数是否超过限制
     */
    private void checkTaskLimit() {
        if (tasks.size() >= maxTasks) {
            throw new IllegalStateException("任务数超过限制, 最大任务数=" + maxTasks + ", bizSerial=" + bizSerial);
        }
    }

    /**
     * 标记为已执行
     */
    private void markAsExecuted() {
        if (!executed.compareAndSet(false, true)) {
            throw new IllegalStateException("AsyncTaskExecutor已执行过，不能重复使用, bizSerial=" + bizSerial);
        }
    }

    // ==================== 参数校验方法 ====================

    /**
     * 校验创建参数
     */
    private static void validateCreateParams(String bizSerial, Executor executor, long timeoutMs, int maxTasks) {
        if (StringUtils.isBlank(bizSerial)) {
            throw new IllegalArgumentException("bizSerial不能为空");
        }
        if (executor == null) {
            throw new IllegalArgumentException("executor不能为null");
        }
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("timeoutMs必须大于0");
        }
        if (maxTasks <= 0) {
            throw new IllegalArgumentException("maxTasks必须大于0");
        }
    }

    /**
     * 校验添加任务参数
     */
    private void validateAddTaskParams(String taskName, Supplier<T> supplier) {
        if (StringUtils.isBlank(taskName)) {
            throw new IllegalArgumentException("taskName不能为空");
        }
        if (supplier == null) {
            throw new IllegalArgumentException("supplier不能为null");
        }
    }

    // ==================== 内部类 ====================

    /**
     * 异步任务定义
     */
    private static class AsyncTask<T> {
        private final String name;
        private final Supplier<T> supplier;

        public AsyncTask(String name, Supplier<T> supplier) {
            this.name = name;
            this.supplier = supplier;
        }

        public String getName() {
            return name;
        }

        public Supplier<T> getSupplier() {
            return supplier;
        }
    }

    /**
     * 任务执行结果
     */
    private static class TaskResult<T> {
        private final String taskName;
        private final T result;
        private final Exception exception;

        public TaskResult(String taskName, T result, Exception exception) {
            this.taskName = taskName;
            this.result = result;
            this.exception = exception;
        }

        public String getTaskName() {
            return taskName;
        }

        public T getResult() {
            return result;
        }

        public Exception getException() {
            return exception;
        }
    }

    /**
     * 异步任务执行异常
     */
    public static class AsyncTaskExecutionException extends RuntimeException {
        public AsyncTaskExecutionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
