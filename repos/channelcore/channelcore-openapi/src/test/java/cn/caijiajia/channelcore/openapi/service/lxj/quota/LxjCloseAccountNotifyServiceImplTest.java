package cn.caijiajia.channelcore.openapi.service.lxj.quota;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjLimitStatus;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * LxjCloseAccountNotifyServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-12-01
 */
public class LxjCloseAccountNotifyServiceImplTest {

    @InjectMocks
    private LxjCloseAccountNotifyServiceImpl lxjCloseAccountNotifyService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试账户关闭通知 - 正常场景
     */
    @Test
    public void testNotify_Success() {
        // 准备测试数据
        ClosedAccountInfo closedAccountInfo = createMockClosedAccountInfo();
        UserApply userApply = createMockUserApply();

        // 使用 Spy 来验证父类方法调用
        LxjCloseAccountNotifyServiceImpl spyService = Mockito.spy(lxjCloseAccountNotifyService);
        doNothing().when(spyService).quotaNotify(any(UserApply.class), anyInt(), any());

        // 执行测试
        spyService.notify(closedAccountInfo, userApply);

        // 验证 quotaNotify 被调用，且参数正确
        verify(spyService, times(1)).quotaNotify(userApply, LxjLimitStatus.EXPIRED.getCode(), null);
    }

    /**
     * 测试账户关闭通知 - 验证状态码
     */
    @Test
    public void testNotify_VerifyExpiredStatus() {
        // 准备测试数据
        ClosedAccountInfo closedAccountInfo = createMockClosedAccountInfo();
        UserApply userApply = createMockUserApply();

        // 使用 ArgumentCaptor 捕获参数
        LxjCloseAccountNotifyServiceImpl spyService = Mockito.spy(lxjCloseAccountNotifyService);
        doNothing().when(spyService).quotaNotify(any(UserApply.class), anyInt(), any());

        // 执行测试
        spyService.notify(closedAccountInfo, userApply);

        // 捕获传递给 quotaNotify 的参数
        ArgumentCaptor<Integer> statusCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<BigDecimal> creditLimitCaptor = ArgumentCaptor.forClass(BigDecimal.class);

        verify(spyService).quotaNotify(
                eq(userApply),
                statusCaptor.capture(),
                creditLimitCaptor.capture()
        );

        // 验证状态码是 EXPIRED
        assertEquals(statusCaptor.getValue(), LxjLimitStatus.EXPIRED.getCode());
        // 验证 creditLimit 参数为 null
        assertNull(creditLimitCaptor.getValue());
    }

    /**
     * 测试账户关闭通知 - 不同的用户申请
     */
    @Test
    public void testNotify_WithDifferentUserApply() {
        // 准备测试数据
        ClosedAccountInfo closedAccountInfo = createMockClosedAccountInfo();
        UserApply userApply1 = createMockUserApply();
        userApply1.setUid("UID_001");
        userApply1.setChannel("LXJ");

        UserApply userApply2 = createMockUserApply();
        userApply2.setUid("UID_002");
        userApply2.setChannel("LXJ");

        // 使用 Spy 来验证父类方法调用
        LxjCloseAccountNotifyServiceImpl spyService = Mockito.spy(lxjCloseAccountNotifyService);
        doNothing().when(spyService).quotaNotify(any(UserApply.class), anyInt(), any());

        // 执行测试 - 用户1
        spyService.notify(closedAccountInfo, userApply1);

        // 验证调用了一次
        verify(spyService, times(1)).quotaNotify(
                userApply1,
                LxjLimitStatus.EXPIRED.getCode(),
                null
        );

        // 执行测试 - 用户2
        spyService.notify(closedAccountInfo, userApply2);

        // 验证总共调用了两次
        verify(spyService, times(2)).quotaNotify(
                any(UserApply.class),
                eq(LxjLimitStatus.EXPIRED.getCode()),
                eq(null)
        );
    }

    /**
     * 测试 channel 方法
     */
    @Test
    public void testChannel() {
        String channel = lxjCloseAccountNotifyService.channel();
        assertEquals("LXJ", channel);
    }

    /**
     * 辅助方法：创建 Mock 的 ClosedAccountInfo
     */
    private ClosedAccountInfo createMockClosedAccountInfo() {
        ClosedAccountInfo info = new ClosedAccountInfo();
        info.setUid("UID_001");
        return info;
    }

    /**
     * 辅助方法：创建 Mock 的 UserApply
     */
    private UserApply createMockUserApply() {
        UserApply userApply = new UserApply();
        userApply.setUid("UID_001");
        userApply.setChannel("LXJ");
        return userApply;
    }
}
