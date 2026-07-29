package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * ParallelTaskExecutor 单元测试
 *
 * @author 黄士民
 * @date 2025/11/17
 */
@RunWith(MockitoJUnitRunner.class)
public class ParallelTaskExecutorTest {

    @InjectMocks
    private ParallelTaskExecutor parallelTaskExecutor;

    @Mock
    private Configs configs;

    /**
     * 模拟线程池 - 使用同步执行来简化测试
     */
    private Executor syncExecutor = Runnable::run;

    /**
     * 真实线程池 - 用于测试 ThreadLocal 传递
     */
    private ExecutorService realExecutor;

    @Before
    public void setUp() {
        // 使用反射设置私有的 executor 字段
        try {
            java.lang.reflect.Field field = ParallelTaskExecutor.class.getDeclaredField("obtainParamsExecutor");
            field.setAccessible(true);
            field.set(parallelTaskExecutor, syncExecutor);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject executor", e);
        }

        // 设置默认超时配置
        Map<String, Integer> timeoutConfig = new HashMap<>();
        timeoutConfig.put(CommonConstant.OBTAIN_TIME_OUT_KEY, 5000);
        when(configs.getQueryTimeOutConfig()).thenReturn(timeoutConfig);

        // 创建真实线程池用于测试 ThreadLocal
        realExecutor = Executors.newFixedThreadPool(3);

        // 清理 ThreadLocal,确保测试环境干净
        DbKeyThreadlocalStore.clearBankThreadLocal();
    }

    @After
    public void tearDown() {
        // 清理 ThreadLocal
        DbKeyThreadlocalStore.clearBankThreadLocal();

        // 关闭线程池
        if (realExecutor != null) {
            realExecutor.shutdown();
            try {
                if (!realExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    realExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                realExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 测试正常执行多个任务
     */
    @Test
    public void testExecuteParallel_Success() {
        // 准备测试数据
        List<Supplier<String>> tasks = Arrays.asList(
                () -> "result1",
                () -> "result2",
                () -> "result3"
        );

        // 执行测试
        List<String> results = parallelTaskExecutor.executeParallel(tasks, 3000L, "测试任务", "AIBANK");

        // 验证结果
        assertNotNull(results);
        assertEquals(3, results.size());
        assertEquals("result1", results.get(0));
        assertEquals("result2", results.get(1));
        assertEquals("result3", results.get(2));
    }

    /**
     * 测试使用默认超时时间执行任务
     */
    @Test
    public void testExecuteParallel_WithDefaultTimeout() {
        // 准备测试数据
        List<Supplier<Integer>> tasks = Arrays.asList(
                () -> 100,
                () -> 200
        );

        // 执行测试
        List<Integer> results = parallelTaskExecutor.executeParallel(tasks, "默认超时测试", "AIBANK");

        // 验证结果
        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals(Integer.valueOf(100), results.get(0));
        assertEquals(Integer.valueOf(200), results.get(1));
    }

    /**
     * 测试空任务列表
     */
    @Test
    public void testExecuteParallel_EmptyTasks() {
        List<Supplier<String>> tasks = new ArrayList<>();

        List<String> results = parallelTaskExecutor.executeParallel(tasks, 1000L, "空任务列表", "AIBANK");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    /**
     * 测试null任务列表
     */
    @Test
    public void testExecuteParallel_NullTasks() {
        List<String> results = parallelTaskExecutor.executeParallel(null, 1000L, "null任务列表", "AIBANK");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    /**
     * 测试任务执行异常的情况
     */
    @Test
    public void testExecuteParallel_WithException() {
        // 准备测试数据 - 第二个任务会抛出异常
        List<Supplier<String>> tasks = Arrays.asList(
                () -> "success1",
                () -> {
                    throw new RuntimeException("任务执行失败");
                },
                () -> "success3"
        );

        // 执行测试
        List<String> results = parallelTaskExecutor.executeParallel(tasks, 3000L, "异常测试", "AIBANK");

        // 验证结果 - 失败的任务返回null，其他任务正常返回
        assertNotNull(results);
        assertEquals(3, results.size());
        assertEquals("success1", results.get(0));
        assertNull(results.get(1)); // 异常任务返回null
        assertEquals("success3", results.get(2));
    }

    /**
     * 测试任务超时情况
     * 注意：由于使用同步执行器，这个测试主要验证超时处理逻辑的存在性
     */
    @Test
    public void testExecuteParallel_Timeout() {
        // 准备测试数据
        List<Supplier<String>> tasks = Arrays.asList(
                () -> "quick",
                () -> {
                    // 在实际场景中这里会超时，但在同步执行器中会立即完成
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return "delayed";
                }
        );

        // 执行测试
        List<String> results = parallelTaskExecutor.executeParallel(tasks, 50L, "超时测试", "AIBANK");

        // 验证结果
        assertNotNull(results);
        assertEquals(2, results.size());
    }

    /**
     * 测试Builder模式 - 添加任务并执行
     */
    @Test
    public void testBuilder_AddTasksAndExecute() {
        // 创建builder
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        // 添加任务
        builder.addTask(() -> "task1", "任务1")
                .addTask(() -> "task2", "任务2")
                .addTask(() -> "task3", "任务3")
                .timeout(2000L)
                .description("Builder测试")
                .execute();

        // 获取结果
        List<String> results = builder.getResults();

        // 验证结果
        assertNotNull(results);
        assertEquals(3, results.size());
        assertEquals("task1", results.get(0));
        assertEquals("task2", results.get(1));
        assertEquals("task3", results.get(2));
    }

    /**
     * 测试Builder模式 - 通过索引获取结果
     */
    @Test
    public void testBuilder_GetResultByIndex() {
        ParallelTaskExecutor.ParallelTaskBuilder<Integer> builder = parallelTaskExecutor.newBuilder();

        builder.addTask(() -> 100, "任务1")
                .addTask(() -> 200, "任务2")
                .addTask(() -> 300, "任务3")
                .execute();

        // 验证按索引获取结果
        assertEquals(Integer.valueOf(100), builder.getResult(0));
        assertEquals(Integer.valueOf(200), builder.getResult(1));
        assertEquals(Integer.valueOf(300), builder.getResult(2));
        assertNull(builder.getResult(3)); // 越界返回null
        assertNull(builder.getResult(-1)); // 负数索引返回null
    }

    /**
     * 测试Builder模式 - 通过key获取结果
     */
    @Test
    public void testBuilder_GetResultByKey() {
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        builder.addTask("key1", () -> "value1", "任务1")
                .addTask("key2", () -> "value2", "任务2")
                .addTask("key3", () -> "value3", "任务3")
                .execute();

        // 验证按key获取结果
        assertEquals("value1", builder.getResult("key1"));
        assertEquals("value2", builder.getResult("key2"));
        assertEquals("value3", builder.getResult("key3"));
        assertNull(builder.getResult("key4")); // 不存在的key返回null
        assertNull(builder.getResult(null)); // null key返回null
    }

    /**
     * 测试Builder模式 - 获取结果Map
     */
    @Test
    public void testBuilder_GetResultsMap() {
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        // 添加带key的任务和不带key的任务
        builder.addTask("key1", () -> "value1", "任务1")
                .addTask(() -> "nokey", "无key任务")
                .addTask("key2", () -> "value2", "任务2")
                .execute();

        // 获取结果Map
        Map<String, String> resultMap = builder.getResultsMap();

        // 验证Map只包含有key的结果
        assertNotNull(resultMap);
        assertEquals(2, resultMap.size());
        assertEquals("value1", resultMap.get("key1"));
        assertEquals("value2", resultMap.get("key2"));
        assertFalse(resultMap.containsValue("nokey")); // 无key的任务不在Map中
    }

    /**
     * 测试Builder模式 - 空任务列表
     */
    @Test
    public void testBuilder_EmptyTasks() {
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        builder.execute();

        List<String> results = builder.getResults();
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    /**
     * 测试Builder模式 - 任务执行异常
     */
    @Test
    public void testBuilder_TaskWithException() {
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        builder.addTask("success", () -> "正常任务", "成功任务")
                .addTask("failed", () -> {
                    throw new RuntimeException("任务失败");
                }, "失败任务")
                .addTask("success2", () -> "另一个正常任务", "成功任务2")
                .execute();

        // 验证结果
        List<String> results = builder.getResults();
        assertEquals(3, results.size());
        assertEquals("正常任务", results.get(0));
        assertNull(results.get(1)); // 失败任务返回null
        assertEquals("另一个正常任务", results.get(2));

        // 验证通过key获取
        assertEquals("正常任务", builder.getResult("success"));
        assertNull(builder.getResult("failed")); // 失败任务返回null
        assertEquals("另一个正常任务", builder.getResult("success2"));
    }

    /**
     * 测试Builder模式 - 复杂对象类型
     */
    @Test
    public void testBuilder_ComplexObjectType() {
        ParallelTaskExecutor.ParallelTaskBuilder<Map<String, Object>> builder = parallelTaskExecutor.newBuilder();

        builder.addTask("data1", () -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", 1);
                    data.put("name", "test1");
                    return data;
                }, "数据任务1")
                .addTask("data2", () -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", 2);
                    data.put("name", "test2");
                    return data;
                }, "数据任务2")
                .execute();

        // 验证结果
        Map<String, Object> result1 = builder.getResult("data1");
        assertNotNull(result1);
        assertEquals(1, result1.get("id"));
        assertEquals("test1", result1.get("name"));

        Map<String, Object> result2 = builder.getResult("data2");
        assertNotNull(result2);
        assertEquals(2, result2.get("id"));
        assertEquals("test2", result2.get("name"));
    }

    /**
     * 测试Builder模式 - 链式调用完整性
     */
    @Test
    public void testBuilder_ChainedCallsCompleteness() {
        ParallelTaskExecutor.ParallelTaskBuilder<Object> builder = parallelTaskExecutor.newBuilder()
                .addTask(() -> "task1", "任务1")
                .timeout(1000L)
                .description("链式调用测试")
                .addTask("key2", () -> "task2", "任务2")
                .execute();

        // 验证builder状态正常
        assertNotNull(builder);
        List<Object> results = builder.getResults();
        assertEquals(2, results.size());
        assertEquals("task1", results.get(0));
        assertEquals("task2", builder.getResult("key2"));
    }

    /**
     * 测试Builder模式 - 重复key的处理
     */
    @Test
    public void testBuilder_DuplicateKeys() {
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        builder.addTask("key1", () -> "first", "第一个任务")
                .addTask("key1", () -> "second", "第二个任务(重复key)")
                .execute();

        // 当有重复key时，getResult应该返回第一个匹配的结果
        String result = builder.getResult("key1");
        assertNotNull(result);
        assertTrue("first".equals(result) || "second".equals(result)); // 任意一个都可以

        // getResultsMap应该包含最后一个key的值
        Map<String, String> resultMap = builder.getResultsMap();
        assertEquals(1, resultMap.size()); // 只有一个key1
    }

    /**
     * 测试不同返回类型的任务
     */
    @Test
    public void testExecuteParallel_DifferentReturnTypes() {
        // Integer类型
        List<Supplier<Integer>> intTasks = Arrays.asList(() -> 1, () -> 2, () -> 3);
        List<Integer> intResults = parallelTaskExecutor.executeParallel(intTasks, 1000L, "整数任务", "AIBANK");
        assertEquals(3, intResults.size());

        // Boolean类型
        List<Supplier<Boolean>> boolTasks = Arrays.asList(() -> true, () -> false);
        List<Boolean> boolResults = parallelTaskExecutor.executeParallel(boolTasks, 1000L, "布尔任务", "AIBANK");
        assertEquals(2, boolResults.size());
        assertTrue(boolResults.get(0));
        assertFalse(boolResults.get(1));

        // 对象类型
        List<Supplier<Object>> objTasks = Arrays.asList(
                () -> new Object(),
                () -> Arrays.asList(1, 2, 3)
        );
        List<Object> objResults = parallelTaskExecutor.executeParallel(objTasks, 1000L, "对象任务", "AIBANK");
        assertEquals(2, objResults.size());
        assertNotNull(objResults.get(0));
        assertNotNull(objResults.get(1));
    }

    // ==================== ThreadLocal 传递相关测试 ====================

    /**
     * 测试 ThreadLocal 在主线程中设置值
     * 验证：子线程能够获取到父线程设置的 ThreadLocal 值
     */
    @Test
    public void testThreadLocal_TransferFromParentToChild() {
        // 在主线程设置 ThreadLocal
        DbKeyThreadlocalStore.setBankThreadLocal("AIBANK");

        // 准备任务 - 在子线程中读取 ThreadLocal
        List<Supplier<String>> tasks = Arrays.asList(
                () -> DbKeyThreadlocalStore.getBankThreadLocal(),
                () -> DbKeyThreadlocalStore.getBankThreadLocal(),
                () -> DbKeyThreadlocalStore.getBankThreadLocal()
        );

        // 执行并发任务
        List<String> results = parallelTaskExecutor.executeParallel(tasks, 3000L, "ThreadLocal传递测试", "AIBANK");

        // 验证所有子线程都能获取到值
        assertNotNull(results);
        assertEquals(3, results.size());
        assertEquals("AIBANK", results.get(0));
        assertEquals("AIBANK", results.get(1));
        assertEquals("AIBANK", results.get(2));
    }

    /**
     * 测试 ThreadLocal 值为 null 的情况
     * 验证：即使父线程 ThreadLocal 为 null,子线程也应该是 null
     */
    @Test
    public void testThreadLocal_NullValue() {
        // 确保主线程 ThreadLocal 为 null
        DbKeyThreadlocalStore.clearBankThreadLocal();

        // 准备任务
        List<Supplier<String>> tasks = Arrays.asList(
                () -> DbKeyThreadlocalStore.getBankThreadLocal(),
                () -> DbKeyThreadlocalStore.getBankThreadLocal()
        );

        // 执行并发任务
        List<String> results = parallelTaskExecutor.executeParallel(tasks, 3000L, "ThreadLocal空值测试", "AIBANK");

        // 验证所有子线程的值都是 null
        assertNotNull(results);
        assertEquals(2, results.size());
        assertNull(results.get(0));
        assertNull(results.get(1));
    }

    /**
     * 测试 Builder 模式下的 ThreadLocal 传递
     */
    @Test
    public void testThreadLocal_WithBuilder() {
        // 在主线程设置 ThreadLocal
        DbKeyThreadlocalStore.setBankThreadLocal("ZBANK");

        // 使用 Builder 执行任务
        ParallelTaskExecutor.ParallelTaskBuilder<String> builder = parallelTaskExecutor.newBuilder();

        builder.addTask("task1", () -> DbKeyThreadlocalStore.getBankThreadLocal(), "任务1")
                .addTask("task2", () -> DbKeyThreadlocalStore.getBankThreadLocal(), "任务2")
                .addTask("task3", () -> DbKeyThreadlocalStore.getBankThreadLocal(), "任务3")
                .timeout(2000L)
                .description("Builder ThreadLocal 测试")
                .execute();

        // 验证结果
        assertEquals("ZBANK", builder.getResult("task1"));
        assertEquals("ZBANK", builder.getResult("task2"));
        assertEquals("ZBANK", builder.getResult("task3"));

        List<String> results = builder.getResults();
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(r -> "ZBANK".equals(r)));
    }

    /**
     * 测试 ThreadLocal 在子线程中修改不影响父线程
     */
    @Test
    public void testThreadLocal_ChildModificationDoesNotAffectParent() {
        // 在主线程设置初始值
        DbKeyThreadlocalStore.setBankThreadLocal("PARENT_BANK");

        // 准备任务 - 子线程尝试修改 ThreadLocal
        List<Supplier<String>> tasks = Arrays.asList(
                () -> {
                    // 读取初始值
                    String original = DbKeyThreadlocalStore.getBankThreadLocal();
                    // 尝试修改
                    DbKeyThreadlocalStore.setBankThreadLocal("CHILD_BANK");
                    // 返回修改后的值
                    return DbKeyThreadlocalStore.getBankThreadLocal();
                }
        );

        // 执行任务
        List<String> results = parallelTaskExecutor.executeParallel(tasks, 3000L, "子线程修改测试", "AIBANK");

        // 验证子线程看到的修改后的值
        assertEquals("CHILD_BANK", results.get(0));

        // 验证父线程的值没有被修改
        assertEquals("PARENT_BANK", DbKeyThreadlocalStore.getBankThreadLocal());
    }

    /**
     * 测试使用真实线程池时的 ThreadLocal 传递
     * 这个测试更接近实际使用场景
     */
    @Test
    public void testThreadLocal_WithRealThreadPool() throws Exception {
        // 使用真实线程池替换同步执行器
        java.lang.reflect.Field field = ParallelTaskExecutor.class.getDeclaredField("obtainParamsExecutor");
        field.setAccessible(true);
        field.set(parallelTaskExecutor, realExecutor);

        try {
            // 在主线程设置 ThreadLocal
            DbKeyThreadlocalStore.setBankThreadLocal("REALPOOL_BANK");

            // 准备任务
            List<Supplier<String>> tasks = Arrays.asList(
                    () -> {
                        // 记录当前线程名称和ThreadLocal值
                        String threadName = Thread.currentThread().getName();
                        String bankValue = DbKeyThreadlocalStore.getBankThreadLocal();
                        return threadName + ":" + bankValue;
                    },
                    () -> {
                        String threadName = Thread.currentThread().getName();
                        String bankValue = DbKeyThreadlocalStore.getBankThreadLocal();
                        return threadName + ":" + bankValue;
                    },
                    () -> {
                        String threadName = Thread.currentThread().getName();
                        String bankValue = DbKeyThreadlocalStore.getBankThreadLocal();
                        return threadName + ":" + bankValue;
                    }
            );

            // 执行任务
            List<String> results = parallelTaskExecutor.executeParallel(tasks, 3000L, "真实线程池测试", "AIBANK");

            // 验证结果
            assertNotNull(results);
            assertEquals(3, results.size());

            // 验证所有线程都获取到了正确的 ThreadLocal 值
            for (String result : results) {
                assertNotNull(result);
                assertTrue("结果应该包含线程名和bank值", result.contains(":"));
                String[] parts = result.split(":");
                assertEquals("所有线程应该获取到相同的bank值", "REALPOOL_BANK", parts[1]);
            }

            // 验证主线程的值没有被修改
            assertEquals("REALPOOL_BANK", DbKeyThreadlocalStore.getBankThreadLocal());

        } finally {
            // 恢复同步执行器
            field.set(parallelTaskExecutor, syncExecutor);
        }
    }

    /**
     * 测试并发场景下多个任务同时读取 ThreadLocal
     */
    @Test
    public void testThreadLocal_ConcurrentAccess() throws Exception {
        // 使用真实线程池
        java.lang.reflect.Field field = ParallelTaskExecutor.class.getDeclaredField("obtainParamsExecutor");
        field.setAccessible(true);
        field.set(parallelTaskExecutor, realExecutor);

        try {
            // 设置 ThreadLocal
            DbKeyThreadlocalStore.setBankThreadLocal("CONCURRENT_BANK");
            // 创建大量任务
            List<Supplier<String>> tasks = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                tasks.add(() -> DbKeyThreadlocalStore.getBankThreadLocal());
            }

            // 执行任务
            List<String> results = parallelTaskExecutor.executeParallel(tasks, 5000L, "并发访问测试", "AIBANK");

            // 验证所有任务都获取到正确的值
            assertEquals(10, results.size());
            for (String result : results) {
                assertEquals("CONCURRENT_BANK", result);
            }

        } finally {
            field.set(parallelTaskExecutor, syncExecutor);
        }
    }
}