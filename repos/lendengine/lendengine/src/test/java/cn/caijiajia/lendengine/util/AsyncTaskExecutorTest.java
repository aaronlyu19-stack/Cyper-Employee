package cn.caijiajia.lendengine.util;

import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * AsyncTaskExecutor 单元测试
 *
 * @author 张能华
 * @date 2025/11/21
 */
public class AsyncTaskExecutorTest {

    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    // ==================== create 方法测试 ====================

    @Test
    public void testCreate_ValidParams_Success() {
        AsyncTaskExecutor<String> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor);
        assertNotNull(taskExecutor);
    }

    @Test
    public void testCreate_WithCustomTimeout_Success() {
        AsyncTaskExecutor<String> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor, 5000L);
        assertNotNull(taskExecutor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_NullBizSerial_ThrowsException() {
        AsyncTaskExecutor.create(null, executor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_EmptyBizSerial_ThrowsException() {
        AsyncTaskExecutor.create("", executor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_BlankBizSerial_ThrowsException() {
        AsyncTaskExecutor.create("   ", executor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_NullExecutor_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_ZeroTimeout_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor, 0L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_NegativeTimeout_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor, -1L);
    }

    @Test
    public void testCreate_WithCustomMaxTasks_Success() {
        AsyncTaskExecutor<String> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor, 5000L, 50);
        assertNotNull(taskExecutor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_ZeroMaxTasks_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor, 5000L, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreate_NegativeMaxTasks_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor, 5000L, -1);
    }

    // ==================== addTask 方法测试 ====================

    @Test
    public void testAddTask_ValidParams_Success() {
        AsyncTaskExecutor<String> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor);
        AsyncTaskExecutor<String> result = taskExecutor.addTask("task1", () -> "result1");

        assertSame(taskExecutor, result); // 验证链式调用返回同一实例
    }

    @Test
    public void testAddTask_ChainedCalls_Success() {
        AsyncTaskExecutor<Object> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor)
                .addTask("task1", () -> "result1")
                .addTask("task2", () -> "result2")
                .addTask("task3", () -> "result3");

        assertNotNull(taskExecutor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTask_NullTaskName_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor)
                .addTask(null, () -> "result");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTask_EmptyTaskName_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor)
                .addTask("", () -> "result");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTask_NullSupplier_ThrowsException() {
        AsyncTaskExecutor.create("bizSerial123", executor)
                .addTask("task1", null);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddTask_AfterExecution_ThrowsException() {
        AsyncTaskExecutor<Object> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor)
                .addTask("task1", () -> "result1");

        taskExecutor.executeAndGetResults();

        // 执行后再添加任务应抛出异常
        taskExecutor.addTask("task2", () -> "result2");
    }

    @Test(expected = IllegalStateException.class)
    public void testAddTask_ExceedsMaxTasks_ThrowsException() {
        AsyncTaskExecutor<String> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor, 5000L, 3);

        // 添加3个任务（达到限制）
        taskExecutor.addTask("task1", () -> "result1");
        taskExecutor.addTask("task2", () -> "result2");
        taskExecutor.addTask("task3", () -> "result3");

        // 添加第4个任务应抛出异常
        taskExecutor.addTask("task4", () -> "result4");
    }

    @Test
    public void testAddTask_AtMaxTasksLimit_Success() {
        int maxTasks = 5;
        AsyncTaskExecutor<String> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor, 5000L, maxTasks);

        // 添加到最大限制数量应该成功
        for (int i = 0; i < maxTasks; i++) {
            taskExecutor.addTask("task" + i, () -> "result");
        }

        Map<String, String> results = taskExecutor.executeAndGetResults();
        assertEquals(maxTasks, results.size());
    }

    // ==================== executeAndGetResults 方法测试 ====================

    @Test
    public void testExecuteAndGetResults_SingleTask_Success() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("task1", () -> "result1")
                .executeAndGetResults();

        assertEquals(1, results.size());
        assertEquals("result1", results.get("task1"));
    }

    @Test
    public void testExecuteAndGetResults_MultipleTasks_Success() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("task1", () -> "result1")
                .addTask("task2", () -> "result2")
                .addTask("task3", () -> "result3")
                .executeAndGetResults();

        assertEquals(3, results.size());
        assertEquals("result1", results.get("task1"));
        assertEquals("result2", results.get("task2"));
        assertEquals("result3", results.get("task3"));
    }

    @Test
    public void testExecuteAndGetResults_NoTasks_ReturnsEmptyMap() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .executeAndGetResults();

        assertTrue(results.isEmpty());
    }

    @Test
    public void testExecuteAndGetResults_TaskReturnsNull_Success() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("task1", () -> null)
                .executeAndGetResults();

        assertEquals(1, results.size());
        assertNull(results.get("task1"));
    }

    @Test
    public void testExecuteAndGetResults_TaskThrowsException_ReturnsNullForFailedTask() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("task1", () -> "result1")
                .addTask("task2", () -> {
                    throw new RuntimeException("Task failed");
                })
                .addTask("task3", () -> "result3")
                .executeAndGetResults();

        assertEquals(3, results.size());
        assertEquals("result1", results.get("task1"));
        assertNull(results.get("task2")); // 失败的任务返回null
        assertEquals("result3", results.get("task3"));
    }

    @Test
    public void testExecuteAndGetResults_ParallelExecution_Faster() {
        long startTime = System.currentTimeMillis();

        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("task1", () -> {
                    sleep(100);
                    return "result1";
                })
                .addTask("task2", () -> {
                    sleep(100);
                    return "result2";
                })
                .addTask("task3", () -> {
                    sleep(100);
                    return "result3";
                })
                .executeAndGetResults();

        long duration = System.currentTimeMillis() - startTime;

        assertEquals(3, results.size());
        // 并行执行应该比串行快（串行需要300ms+，并行应该在200ms以内）
        assertTrue("并行执行应该更快，实际耗时: " + duration + "ms", duration < 250);
    }

    @Test(expected = IllegalStateException.class)
    public void testExecuteAndGetResults_DuplicateExecution_ThrowsException() {
        AsyncTaskExecutor<Object> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor)
                .addTask("task1", () -> "result1");

        taskExecutor.executeAndGetResults();

        // 重复执行应抛出异常
        taskExecutor.executeAndGetResults();
    }

    @Test(expected = AsyncTaskExecutor.AsyncTaskExecutionException.class)
    public void testExecuteAndGetResults_Timeout_ThrowsException() {
        AsyncTaskExecutor.<String>create("bizSerial123", executor, 100L)
                .addTask("slowTask", () -> {
                    sleep(500);
                    return "result";
                })
                .executeAndGetResults();
    }

    @Test
    public void testExecuteAndGetResults_ResultMapIsUnmodifiable() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("task1", () -> "result1")
                .executeAndGetResults();

        try {
            results.put("newKey", "newValue");
            fail("应该抛出UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // 预期行为
        }
    }

    // ==================== 复杂场景测试 ====================

    @Test
    public void testExecuteAndGetResults_DifferentReturnTypes_Integer() {
        Map<String, Integer> results = AsyncTaskExecutor.<Integer>create("bizSerial123", executor)
                .addTask("sum", () -> 1 + 2)
                .addTask("multiply", () -> 3 * 4)
                .executeAndGetResults();

        assertEquals(2, results.size());
        assertEquals(Integer.valueOf(3), results.get("sum"));
        assertEquals(Integer.valueOf(12), results.get("multiply"));
    }

    @Test
    public void testExecuteAndGetResults_TasksAccessSharedState() {
        AtomicInteger counter = new AtomicInteger(0);

        Map<String, Integer> results = AsyncTaskExecutor.<Integer>create("bizSerial123", executor)
                .addTask("task1", counter::incrementAndGet)
                .addTask("task2", counter::incrementAndGet)
                .addTask("task3", counter::incrementAndGet)
                .executeAndGetResults();

        assertEquals(3, results.size());
        assertEquals(3, counter.get());
    }

    @Test
    public void testExecuteAndGetResults_MixedSuccessAndFailure() {
        Map<String, String> results = AsyncTaskExecutor.<String>create("bizSerial123", executor)
                .addTask("success1", () -> "ok1")
                .addTask("fail1", () -> {
                    throw new RuntimeException("error1");
                })
                .addTask("success2", () -> "ok2")
                .addTask("fail2", () -> {
                    throw new IllegalArgumentException("error2");
                })
                .executeAndGetResults();

        assertEquals(4, results.size());
        assertEquals("ok1", results.get("success1"));
        assertNull(results.get("fail1"));
        assertEquals("ok2", results.get("success2"));
        assertNull(results.get("fail2"));
    }

    @Test
    public void testExecuteAndGetResults_LargeNumberOfTasks() {
        AsyncTaskExecutor<Integer> taskExecutor = AsyncTaskExecutor.create("bizSerial123", executor);

        int taskCount = 100;
        for (int i = 0; i < taskCount; i++) {
            final int index = i;
            taskExecutor.addTask("task" + i, () -> index * 2);
        }

        Map<String, Integer> results = taskExecutor.executeAndGetResults();

        assertEquals(taskCount, results.size());
        for (int i = 0; i < taskCount; i++) {
            assertEquals(Integer.valueOf(i * 2), results.get("task" + i));
        }
    }

    // ==================== 辅助方法 ====================

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
