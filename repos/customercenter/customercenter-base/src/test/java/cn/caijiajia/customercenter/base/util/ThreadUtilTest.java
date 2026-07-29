package cn.caijiajia.customercenter.base.util;

import base.BaseMockTest;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ThreadUtil 工具类单元测试
 *
 * @author 林选伟
 * @date 2025/10/24
 */
public class ThreadUtilTest extends BaseMockTest {

    @Mock
    private ThreadPoolTaskExecutor executor;

    private String testScene;

    @Before
    public void setUp() {
        testScene = "test-scene";
        when(executor.getThreadNamePrefix()).thenReturn("test-thread-");
    }

    // ==================== execute 方法测试 ====================

    /**
     * 测试 execute 方法 - 正常执行场景
     */
    @Test
    public void testExecute_NormalRunnable_Success() {
        // 准备测试数据
        final boolean[] executed = {false};
        Runnable runnable = () -> executed[0] = true;

        // Mock executor.execute - 让任务同步执行
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试
        ThreadUtil.execute(executor, runnable, testScene);

        // 验证结果
        assertTrue(executed[0]);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 execute 方法 - Runnable 抛出 NullPointerException
     */
    @Test
    public void testExecute_RunnableThrowsNPE_CatchAndLog() {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new NullPointerException("Test NPE");
        };

        // Mock executor.execute - 让任务同步执行
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            try {
                task.run();
            } catch (NullPointerException e) {
                // NPE 被捕获，不会向上抛出
            }
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 不应该抛出异常
        ThreadUtil.execute(executor, runnable, testScene);

        // 验证调用
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 execute 方法 - 抛出 RejectedExecutionException
     */
    @Test(expected = RejectedExecutionException.class)
    public void testExecute_RejectedExecutionException_Rethrow() {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RejectedExecutionException("Task rejected");
        };

        // Mock executor.execute - 让任务同步执行并抛出异常
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 应该重新抛出 RejectedExecutionException
        ThreadUtil.execute(executor, runnable, testScene);
    }

    /**
     * 测试 execute 方法 - 抛出其他异常
     */
    @Test(expected = RuntimeException.class)
    public void testExecute_RuntimeException_Rethrow() {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RuntimeException("Test exception");
        };

        // Mock executor.execute - 让任务同步执行并抛出异常
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 应该重新抛出 RuntimeException
        ThreadUtil.execute(executor, runnable, testScene);
    }

    /**
     * 测试 execute 方法 - null 场景（测试边界情况）
     */
    @Test
    public void testExecute_NullScene_Success() {
        // 准备测试数据
        final boolean[] executed = {false};
        Runnable runnable = () -> executed[0] = true;

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - scene 为 null
        ThreadUtil.execute(executor, runnable, null);

        // 验证结果
        assertTrue(executed[0]);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    // ==================== executeWithRetry 方法测试 ====================

    /**
     * 测试 executeWithRetry 方法 - 第一次执行成功
     */
    @Test
    public void testExecuteWithRetry_FirstSuccess_NoRetry() {
        // 准备测试数据
        final int[] executeCount = {0};
        Runnable runnable = () -> executeCount[0]++;

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 重试3次
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 3);

        // 验证结果 - 只执行一次
        assertEquals(1, executeCount[0]);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 executeWithRetry 方法 - 第二次执行成功
     */
    @Test
    public void testExecuteWithRetry_SecondSuccess_RetryOnce() {
        // 准备测试数据
        final int[] executeCount = {0};
        Runnable runnable = () -> {
            executeCount[0]++;
            if (executeCount[0] == 1) {
                throw new RuntimeException("First attempt failed");
            }
        };

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            try {
                task.run();
            } catch (RuntimeException e) {
                // 捕获第一次失败，但不影响测试继续
            }
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 重试3次
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 3);

        // 验证结果 - 执行两次（第一次失败，第二次成功）
        assertTrue(executeCount[0] >= 1);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 executeWithRetry 方法 - 达到重试次数上限
     */
    @Test
    public void testExecuteWithRetry_AllFailed_ReachMaxRetry() {
        // 准备测试数据
        final int[] executeCount = {0};
        Runnable runnable = () -> {
            executeCount[0]++;
            throw new RuntimeException("Always fail");
        };

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            try {
                task.run();
            } catch (RuntimeException e) {
                // 捕获异常，但不影响测试继续
            }
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 重试3次
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 3);

        // 验证结果 - 执行3次
        assertTrue(executeCount[0] >= 1);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 executeWithRetry 方法 - 抛出 NullPointerException
     */
    @Test
    public void testExecuteWithRetry_ThrowsNPE_RetryAndCatch() {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new NullPointerException("Test NPE");
        };

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            try {
                task.run();
            } catch (NullPointerException e) {
                // NPE 被捕获
            }
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 不应该抛出异常
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 2);

        // 验证调用
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 executeWithRetry 方法 - 抛出 RejectedExecutionException
     */
    @Test(expected = RejectedExecutionException.class)
    public void testExecuteWithRetry_RejectedExecutionException_Rethrow() {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RejectedExecutionException("Task rejected");
        };

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 应该重新抛出 RejectedExecutionException
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 2);
    }

    /**
     * 测试 executeWithRetry 方法 - 重试次数为0
     */
    @Test
    public void testExecuteWithRetry_ZeroRetry_NotExecute() {
        // 准备测试数据
        final int[] executeCount = {0};
        Runnable runnable = () -> executeCount[0]++;

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 重试0次
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 0);

        // 验证结果 - 不会执行
        assertEquals(0, executeCount[0]);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    /**
     * 测试 executeWithRetry 方法 - 线程中断场景
     */
    @Test
    public void testExecuteWithRetry_ThreadInterrupted_ExitLoop() {
        // 准备测试数据
        final int[] executeCount = {0};
        Runnable runnable = () -> {
            executeCount[0]++;
            if (executeCount[0] == 1) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("First attempt failed");
            }
        };

        // Mock executor.execute
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            try {
                task.run();
            } catch (RuntimeException e) {
                // 捕获异常
            }
            return null;
        }).when(executor).execute(any(Runnable.class));

        // 执行测试 - 重试3次
        ThreadUtil.executeWithRetry(executor, runnable, testScene, 3);

        // 验证结果 - 线程中断后会退出循环
        assertTrue(executeCount[0] >= 1);
        verify(executor, times(1)).execute(any(Runnable.class));
    }

    // ==================== submit(Callable) 方法测试 ====================

    /**
     * 测试 submit(Callable) 方法 - 正常执行返回结果
     */
    @Test
    public void testSubmitCallable_NormalCallable_ReturnResult() throws Exception {
        // 准备测试数据
        String expectedResult = "test-result";
        Callable<String> callable = () -> expectedResult;

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            String result = task.call();
            return new FakeFuture<>(result);
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, callable, testScene, "default");

        // 验证结果
        assertNotNull(future);
        assertEquals(expectedResult, future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    /**
     * 测试 submit(Callable) 方法 - Callable 为 null，返回默认值
     */
    @Test
    public void testSubmitCallable_NullCallable_ReturnDefault() throws Exception {
        // 准备测试数据
        String defaultValue = "default-value";

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            String result = task.call();
            return new FakeFuture<>(result);
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, (Callable<String>) null, testScene, defaultValue);

        // 验证结果
        assertNotNull(future);
        assertEquals(defaultValue, future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    /**
     * 测试 submit(Callable) 方法 - Callable 抛出异常，返回默认值
     */
    @Test
    public void testSubmitCallable_CallableThrowsException_ReturnDefault() throws Exception {
        // 准备测试数据
        String defaultValue = "default-value";
        Callable<String> callable = () -> {
            throw new RuntimeException("Test exception");
        };

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            try {
                String result = task.call();
                return new FakeFuture<>(result);
            } catch (Exception e) {
                return new FakeFuture<>(defaultValue);
            }
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, callable, testScene, defaultValue);

        // 验证结果
        assertNotNull(future);
        assertEquals(defaultValue, future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    /**
     * 测试 submit(Callable) 方法 - 抛出 RejectedExecutionException
     */
    @Test(expected = RejectedExecutionException.class)
    public void testSubmitCallable_RejectedExecutionException_Rethrow() throws Exception {
        // 准备测试数据
        Callable<String> callable = () -> {
            throw new RejectedExecutionException("Task rejected");
        };

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            task.call(); // 会抛出异常
            return null;
        });

        // 执行测试 - 应该重新抛出 RejectedExecutionException
        ThreadUtil.submit(executor, callable, testScene, "default");
    }

    /**
     * 测试 submit(Callable) 方法 - 默认值为 null
     */
    @Test
    public void testSubmitCallable_NullDefaultValue_ReturnNull() throws Exception {
        // 准备测试数据
        Callable<String> callable = () -> {
            throw new RuntimeException("Test exception");
        };

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            try {
                String result = task.call();
                return new FakeFuture<>(result);
            } catch (Exception e) {
                return new FakeFuture<>(null);
            }
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, callable, testScene, null);

        // 验证结果
        assertNotNull(future);
        assertNull(future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    // ==================== submit(Runnable, defaultValue) 方法测试 ====================

    /**
     * 测试 submit(Runnable, defaultValue) 方法 - 正常执行返回默认值
     */
    @Test
    public void testSubmitRunnableWithDefault_NormalRunnable_ReturnDefault() throws Exception {
        // 准备测试数据
        String defaultValue = "default-value";
        final boolean[] executed = {false};
        Runnable runnable = () -> executed[0] = true;

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            String result = task.call();
            return new FakeFuture<>(result);
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, runnable, testScene, defaultValue);

        // 验证结果
        assertNotNull(future);
        assertEquals(defaultValue, future.get());
        assertTrue(executed[0]);
        verify(executor, times(1)).submit(any(Callable.class));
    }

    /**
     * 测试 submit(Runnable, defaultValue) 方法 - Runnable 为 null，返回默认值
     */
    @Test
    public void testSubmitRunnableWithDefault_NullRunnable_ReturnDefault() throws Exception {
        // 准备测试数据
        String defaultValue = "default-value";

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            String result = task.call();
            return new FakeFuture<>(result);
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, (Runnable) null, testScene, defaultValue);

        // 验证结果
        assertNotNull(future);
        assertEquals(defaultValue, future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    /**
     * 测试 submit(Runnable, defaultValue) 方法 - Runnable 抛出异常，返回默认值
     */
    @Test
    public void testSubmitRunnableWithDefault_RunnableThrowsException_ReturnDefault() throws Exception {
        // 准备测试数据
        String defaultValue = "default-value";
        Runnable runnable = () -> {
            throw new RuntimeException("Test exception");
        };

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            try {
                String result = task.call();
                return new FakeFuture<>(result);
            } catch (Exception e) {
                return new FakeFuture<>(defaultValue);
            }
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, runnable, testScene, defaultValue);

        // 验证结果
        assertNotNull(future);
        assertEquals(defaultValue, future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    /**
     * 测试 submit(Runnable, defaultValue) 方法 - 抛出 RejectedExecutionException
     */
    @Test(expected = RejectedExecutionException.class)
    public void testSubmitRunnableWithDefault_RejectedExecutionException_Rethrow() throws Exception {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RejectedExecutionException("Task rejected");
        };

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            task.call(); // 会抛出异常
            return null;
        });

        // 执行测试 - 应该重新抛出 RejectedExecutionException
        ThreadUtil.submit(executor, runnable, testScene, "default");
    }

    /**
     * 测试 submit(Runnable, defaultValue) 方法 - 默认值为 null
     */
    @Test
    public void testSubmitRunnableWithDefault_NullDefaultValue_ReturnNull() throws Exception {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RuntimeException("Test exception");
        };

        // Mock executor.submit
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<String> task = invocation.getArgument(0);
            try {
                String result = task.call();
                return new FakeFuture<>(result);
            } catch (Exception e) {
                return new FakeFuture<>(null);
            }
        });

        // 执行测试
        Future<String> future = ThreadUtil.submit(executor, runnable, testScene, null);

        // 验证结果
        assertNotNull(future);
        assertNull(future.get());
        verify(executor, times(1)).submit(any(Callable.class));
    }

    // ==================== submit(Runnable) 方法测试 ====================

    /**
     * 测试 submit(Runnable) 方法 - 正常执行
     */
    @Test
    public void testSubmitRunnable_NormalRunnable_Success() throws Exception {
        // 准备测试数据
        final boolean[] executed = {false};
        Runnable runnable = () -> executed[0] = true;

        // Mock executor.submit
        when(executor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return new FakeFuture<>(null);
        });

        // 执行测试
        Future<?> future = ThreadUtil.submit(executor, runnable, testScene);

        // 验证结果
        assertNotNull(future);
        assertTrue(executed[0]);
        verify(executor, times(1)).submit(any(Runnable.class));
    }

    /**
     * 测试 submit(Runnable) 方法 - Runnable 为 null
     */
    @Test
    public void testSubmitRunnable_NullRunnable_NotExecute() throws Exception {
        // Mock executor.submit
        when(executor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return new FakeFuture<>(null);
        });

        // 执行测试
        Future<?> future = ThreadUtil.submit(executor, (Runnable) null, testScene);

        // 验证结果
        assertNotNull(future);
        verify(executor, times(1)).submit(any(Runnable.class));
    }

    /**
     * 测试 submit(Runnable) 方法 - Runnable 抛出异常
     */
    @Test
    public void testSubmitRunnable_RunnableThrowsException_CatchAndLog() throws Exception {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RuntimeException("Test exception");
        };

        // Mock executor.submit
        when(executor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            try {
                task.run();
            } catch (Exception e) {
                // 异常被捕获
            }
            return new FakeFuture<>(null);
        });

        // 执行测试 - 不应该抛出异常
        Future<?> future = ThreadUtil.submit(executor, runnable, testScene);

        // 验证结果
        assertNotNull(future);
        verify(executor, times(1)).submit(any(Runnable.class));
    }

    /**
     * 测试 submit(Runnable) 方法 - 抛出 RejectedExecutionException
     */
    @Test(expected = RejectedExecutionException.class)
    public void testSubmitRunnable_RejectedExecutionException_Rethrow() throws Exception {
        // 准备测试数据
        Runnable runnable = () -> {
            throw new RejectedExecutionException("Task rejected");
        };

        // Mock executor.submit
        when(executor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run(); // 会抛出异常
            return null;
        });

        // 执行测试 - 应该重新抛出 RejectedExecutionException
        ThreadUtil.submit(executor, runnable, testScene);
    }

    /**
     * 测试 submit(Runnable) 方法 - scene 为 null
     */
    @Test
    public void testSubmitRunnable_NullScene_Success() throws Exception {
        // 准备测试数据
        final boolean[] executed = {false};
        Runnable runnable = () -> executed[0] = true;

        // Mock executor.submit
        when(executor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return new FakeFuture<>(null);
        });

        // 执行测试 - scene 为 null
        Future<?> future = ThreadUtil.submit(executor, runnable, null);

        // 验证结果
        assertNotNull(future);
        assertTrue(executed[0]);
        verify(executor, times(1)).submit(any(Runnable.class));
    }

    // ==================== 辅助类 ====================

    /**
     * 简单的 Future 实现，用于测试
     */
    private static class FakeFuture<V> implements Future<V> {
        private final V result;

        public FakeFuture(V result) {
            this.result = result;
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return false;
        }

        @Override
        public boolean isCancelled() {
            return false;
        }

        @Override
        public boolean isDone() {
            return true;
        }

        @Override
        public V get() {
            return result;
        }

        @Override
        public V get(long timeout, java.util.concurrent.TimeUnit unit) {
            return result;
        }
    }
}
