package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 验证 TransLogService.EMPTY 作为静态共享对象的多线程安全问题
 *
 * <pre>
 * 背景：findTransLogByBizSerial 在查不到记录时返回静态常量 EMPTY，
 *       而 EMPTY 是一个可变 JavaBean，任何线程都能修改其字段。
 *       一旦被修改，所有后续调用都会拿到被污染的值。
 * </pre>
 */
@RunWith(MockitoJUnitRunner.class)
public class TransLogServiceEmptyTest {

    @Mock
    private TransLogMapper transLogMapper;

    @InjectMocks
    private TransLogService transLogService;

    @Before
    public void setUp() {
        // 模拟数据库查不到记录：mapper 返回空列表
        when(transLogMapper.selectByExampleWithBLOBs(any())).thenReturn(Collections.emptyList());
    }

    // ─────────────────────────────────────────────
    // 测试1：EMPTY 是全局单例
    // ─────────────────────────────────────────────
    @Test
    public void test_empty_is_singleton() {
        TransLog empty1 = TransLogService.EMPTY;
        TransLog empty2 = TransLogService.EMPTY;

        assertSame("EMPTY 必须是同一个对象引用", empty1, empty2);
    }

    // ─────────────────────────────────────────────
    // 测试2：findTransLogByBizSerial 查不到时返回 EMPTY
    // ─────────────────────────────────────────────
    @Test
    public void test_findTransLogByBizSerial_returns_empty_when_not_found() {
        // 两参数版本（entryNotify 调用的版本）
        TransLog result = transLogService.findTransLogByBizSerial("not-exist-biz-serial", "SYNC_REPAY");
        assertSame("查不到记录应返回 EMPTY", TransLogService.EMPTY, result);
        assertNull("EMPTY 初始 result 为 null", result.getResult());
    }

    // ─────────────────────────────────────────────
    // 测试3：核心模拟 — 另一线程修改 EMPTY 后，entryNotify 逻辑被影响
    // ─────────────────────────────────────────────
    @Test
    public void test_entry_notify_sees_modified_empty_after_another_thread_mutation() throws Exception {
        // ── 阶段1：模拟 entryNotify 第一次调用 ──
        TransLog syncResult1 = transLogService.findTransLogByBizSerial("BIZ-001", "SYNC_REPAY");
        assertSame("第一次查询返回 EMPTY", TransLogService.EMPTY, syncResult1);
        assertNull("EMPTY.result 初始为 null", syncResult1.getResult());

        // entryNotify 的判重逻辑：result != SUCCESS → 不命中缓存，继续执行
        boolean shouldSkip1 = syncResult1 != null && "SUCCESS".equals(syncResult1.getResult());
        assertFalse("第一次：未命中成功缓存，应继续执行同步", shouldSkip1);

        // ── 阶段2：模拟另一个线程/Job 污染了 EMPTY ──
        // 场景：某个 Job 调用 updateTransLogByBizSerials 传了一个不存在的 bizSerial
        //       findTransLogByBizSerial("not-exist") → EMPTY
        //       然后 EMPTY.setResult("SUCCESS")
        //
        // 这里直接模拟这个行为
        TransLogService.EMPTY.setResult("SUCCESS");
        TransLogService.EMPTY.setMessage("被污染的message");

        // ── 阶段3：entryNotify 被再次调用（不同 bizSerial，同样查不到记录） ──
        TransLog syncResult2 = transLogService.findTransLogByBizSerial("BIZ-002", "SYNC_REPAY");
        assertSame("第二次查询仍返回 EMPTY（同一对象）", TransLogService.EMPTY, syncResult2);
        assertEquals("EMPTY.result 已被修改为 SUCCESS", "SUCCESS", syncResult2.getResult());
        assertEquals("EMPTY.message 也已被修改", "被污染的message", syncResult2.getMessage());

        // entryNotify 的判重逻辑：result == SUCCESS → ⚠️ 错误地命中了！
        boolean shouldSkip2 = syncResult2 != null && "SUCCESS".equals(syncResult2.getResult());
        assertTrue("第二次：本应继续执行，但被污染的 EMPTY 导致误判为已同步！", shouldSkip2);

        // 这意味着 entryNotify 会执行这段：
        //   commonResult.setStatus(StatusEnum.SUCCESS);
        //   commonResult.setRetMsg("被污染的message");  ← 返回了错误的消息！
        //   return commonResult;                        ← 直接返回，跳过了真实的同步操作！
    }

    // ─────────────────────────────────────────────
    // 测试4：多线程并发场景
    // ─────────────────────────────────────────────
    @Test
    public void test_concurrent_empty_mutation() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(2);

        // 线程A：模拟 entryNotify
        new Thread(() -> {
            try {
                latch.await(); // 等待线程B先执行
                TransLog syncResult = transLogService.findTransLogByBizSerial("BIZ-CONCURRENT", "SYNC_REPAY");
                // 此时 EMPTY 已被线程B修改
                System.out.println("[线程A-entryNotify] syncResult.result = " + syncResult.getResult());
                System.out.println("[线程A-entryNotify] syncResult == EMPTY: " + (syncResult == TransLogService.EMPTY));

                boolean wouldSkip = syncResult != null && "SUCCESS".equals(syncResult.getResult());
                System.out.println("[线程A-entryNotify] 会跳过同步? " + wouldSkip);

                // 验证：确实读到了被修改的值
                assertEquals("SUCCESS", syncResult.getResult());
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                done.countDown();
            }
        }, "entry-notify-thread").start();

        // 线程B：模拟某个Job污染EMPTY
        new Thread(() -> {
            try {
                // 模拟 Job 代码路径：findTransLogByBizSerial → EMPTY → setResult
                TransLog empty = transLogService.findTransLogByBizSerial("not-exist-job", "SOME_TYPE");
                System.out.println("[线程B-Job] 拿到 EMPTY, result = " + empty.getResult());
                assertSame(TransLogService.EMPTY, empty);

                empty.setResult("SUCCESS");
                System.out.println("[线程B-Job] 已设置 EMPTY.result = SUCCESS");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latch.countDown();
                done.countDown();
            }
        }, "job-thread").start();

        boolean finished = done.await(5, TimeUnit.SECONDS);
        assertTrue("两个线程应在5秒内完成", finished);

        // ── 清理：恢复 EMPTY 到初始状态 ──
        TransLogService.EMPTY.setResult(null);
        TransLogService.EMPTY.setMessage(null);
    }

    // ─────────────────────────────────────────────
    // 测试5：对比 — 如果每次 new 新对象则不会有此问题
    // ─────────────────────────────────────────────
    @Test
    public void test_new_object_each_time_would_be_safe() {
        TransLog obj1 = new TransLog();
        TransLog obj2 = new TransLog();

        assertNotSame("每次 new 是不同的对象", obj1, obj2);

        obj1.setResult("SUCCESS");

        assertNull("修改 obj1 不影响 obj2", obj2.getResult());
    }

    // ─────────────────────────────────────────────
    // 测试6：清理 — 确保 EMPTY 恢复初始状态
    // ─────────────────────────────────────────────
    @Test
    public void test_empty_can_be_cleaned() {
        TransLogService.EMPTY.setResult("SUCCESS");
        assertEquals("SUCCESS", TransLogService.EMPTY.getResult());

        // 清理
        TransLogService.EMPTY.setResult(null);
        TransLogService.EMPTY.setMessage(null);

        assertNull(TransLogService.EMPTY.getResult());
        assertNull(TransLogService.EMPTY.getMessage());
    }
}
