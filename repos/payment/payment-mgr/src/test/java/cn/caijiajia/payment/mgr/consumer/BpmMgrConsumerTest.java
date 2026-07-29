package cn.caijiajia.payment.mgr.consumer;

import cn.caijiajia.payment.common.enums.AccountBPMKeyEnum;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.payment.mgr.service.common.IPaymentMgrDistributedLock;
import cn.caijiajia.trade.common.bpm.bo.BpmNoticeInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class BpmMgrConsumerTest {

    @InjectMocks
    private BpmMgrConsumer bpmMgrConsumer;

    @Mock
    private IPaymentMgrDistributedLock paymentMgrDistributedLock;

    @Mock
    private BPMService bpmService;

    @Mock
    private AccountManageService accountManageService;

    @Test
    public void testReceiveOpenAccountResultNotice_BpmTransBoEmpty() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        String message = JSON.toJSONString(noticeInfo);

        // Mock分布式锁执行逻辑
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(2);
            runnable.run();
            return null;
        }).when(paymentMgrDistributedLock).lock(anyString(), anyString(), any(Runnable.class));

        // Mock查询结果为空
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Collections.emptyList());

        // 执行测试方法
        bpmMgrConsumer.receiveOpenAccountResultNotice(message);

        // 验证行为：不执行后续处理
        verify(bpmService).queryByBpmTransBo(any());
        verifyNoMoreInteractions(bpmService, accountManageService);
    }

    @Test
    public void testReceiveOpenAccountResultNotice_BpmStatusExists() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        String message = JSON.toJSONString(noticeInfo);

        BpmTransBo bpmTransBo = new BpmTransBo();
        bpmTransBo.setBpmStatus("APPROVED"); // 已有状态
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Lists.newArrayList(bpmTransBo));

        // Mock分布式锁执行
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(2);
            runnable.run();
            return null;
        }).when(paymentMgrDistributedLock).lock(anyString(), anyString(), any(Runnable.class));

        // 执行测试方法
        bpmMgrConsumer.receiveOpenAccountResultNotice(message);

        // 验证行为：不执行通知和结果处理
        verify(bpmService).queryByBpmTransBo(any());
        verifyNoMoreInteractions(bpmService, accountManageService);
    }

    @Test
    public void testReceiveOpenAccountResultNotice_NormalProcess() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        String message = JSON.toJSONString(noticeInfo);

        BpmTransBo bpmTransBo = new BpmTransBo();
        bpmTransBo.setBpmStatus(null); // 无状态
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Lists.newArrayList(bpmTransBo));

        // Mock分布式锁执行
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(2);
            runnable.run();
            return null;
        }).when(paymentMgrDistributedLock).lock(anyString(), anyString(), any(Runnable.class));

        // 执行测试方法
        bpmMgrConsumer.receiveOpenAccountResultNotice(message);

        // 验证行为：执行通知和结果处理
        verify(bpmService).queryByBpmTransBo(any());
        verify(bpmService).notificationMsgProcess(eq(noticeInfo));
        verify(accountManageService).dealOpenAccountResult(eq(noticeInfo));
    }

    @Test
    public void testReceiveOpenAccountResultNotice_LockNotAcquired() {
        // 准备测试数据
        String message = JSON.toJSONString(new BpmNoticeInfo());

        // Mock分布式锁不执行Runnable（模拟锁获取失败）
        doNothing().when(paymentMgrDistributedLock).lock(anyString(), anyString(), any(Runnable.class));

        // 执行测试方法
        bpmMgrConsumer.receiveOpenAccountResultNotice(message);

        // 验证行为：不执行任何业务逻辑
        verifyNoInteractions(bpmService, accountManageService);
    }


    @Test
    public void testReceiveEnableAccountResultNotice_EmptyBpmTrans() {
        // 准备测试数据
        String message = "{\"orderNo\":\"TEST123456\",\"status\":1}";
        BpmNoticeInfo noticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Collections.emptyList());

        // 执行测试方法
        bpmMgrConsumer.receiveEnableAccountResultNotice(message);

        // 验证交互
        verify(paymentMgrDistributedLock).lock(eq(AccountBPMKeyEnum.ENABLED_ACCOUNT.getProcessKey()), eq("TEST123456"), any(Runnable.class));
        verifyNoMoreInteractions(bpmService, accountManageService);
    }

    @Test
    public void testReceiveEnableAccountResultNotice_ExistingBpmStatus() {
        // 准备测试数据
        String message = "{\"orderNo\":\"TEST123456\",\"status\":1}";
        BpmTransBo bpmTransBo = BpmTransBo.builder().bpmStatus("SUCCESS").build();
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Lists.newArrayList(bpmTransBo));

        // 执行测试方法
        bpmMgrConsumer.receiveEnableAccountResultNotice(message);

        // 验证交互
        verifyNoInteractions(accountManageService);
    }

    @Test
    public void testReceiveEnableAccountResultNotice_NormalProcess() {
        // 准备测试数据
        String message = "{\"orderNo\":\"TEST123456\",\"status\":1}";
        BpmNoticeInfo noticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        BpmTransBo bpmTransBo = BpmTransBo.builder().bpmStatus(null).build();
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Lists.newArrayList(bpmTransBo));

        // 捕获分布式锁中的Runnable并手动执行
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(2);
            runnable.run();
            return null;
        }).when(paymentMgrDistributedLock).lock(anyString(), anyString(), any(Runnable.class));

        // 执行测试方法
        bpmMgrConsumer.receiveEnableAccountResultNotice(message);

        // 验证完整业务流程
        verify(bpmService).queryByBpmTransBo(argThat(bo -> "TEST123456".equals(bo.getBpmOrderNo())));
        verify(bpmService).notificationMsgProcess(eq(noticeInfo));
        verify(accountManageService).dealEnableAccountResult(eq(noticeInfo));
    }


    @Test
    public void testReceiveEditAccountResultNotice_EmptyBpmTransList() {
        // 准备测试数据
        String message = "{\"orderNo\":\"EDIT123456\",\"status\":2}";
        BpmNoticeInfo noticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Collections.emptyList());

        // 执行测试方法
        bpmMgrConsumer.receiveEditAccountResultNotice(message);

        // 验证分布式锁和查询操作
        verify(paymentMgrDistributedLock).lock(eq(AccountBPMKeyEnum.MODIFY_ACCOUNT.getProcessKey()), eq("EDIT123456"), any(Runnable.class));
        verifyNoMoreInteractions(bpmService, accountManageService);
    }

    @Test
    public void testReceiveEditAccountResultNotice_ExistingBpmStatus() {
        // 准备测试数据
        String message = "{\"orderNo\":\"EDIT123456\",\"status\":2}";
        BpmTransBo bpmTransBo = BpmTransBo.builder()
                .bpmOrderNo("EDIT123456")
                .bpmStatus("aa") // 已有状态
                .build();
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Lists.newArrayList(bpmTransBo));

        // 执行测试方法
        bpmMgrConsumer.receiveEditAccountResultNotice(message);

        // 验证无业务处理
        verifyNoInteractions(accountManageService);
    }

    @Test
    public void testReceiveEditAccountResultNotice_NormalProcess() {
        // 准备测试数据
        String message = "{\"orderNo\":\"EDIT123456\",\"status\":2}";
        BpmNoticeInfo noticeInfo = JSON.parseObject(message, BpmNoticeInfo.class);
        BpmTransBo bpmTransBo = BpmTransBo.builder()
                .bpmOrderNo("EDIT123456")
                .bpmStatus(null) // 无状态
                .build();
        when(bpmService.queryByBpmTransBo(any())).thenReturn(Lists.newArrayList(bpmTransBo));

        // 模拟分布式锁执行
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(2);
            runnable.run();
            return null;
        }).when(paymentMgrDistributedLock).lock(anyString(), anyString(), any(Runnable.class));

        // 执行测试方法
        bpmMgrConsumer.receiveEditAccountResultNotice(message);

        // 验证完整业务流程
        verify(accountManageService).dealEditAccountResult(eq(noticeInfo));
    }
}
