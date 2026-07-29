package cn.caijiajia.loancore.component.service;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.LoanCodeReverseReq;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeContext;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeFundContext;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.enums.processor.ReverseLoanCodeProcessType;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * LoanCodeReverseService 单元测试
 *
 * @description: LoanCodeReverseServiceTest
 * @author: Claude
 * @create: 2025-10-28
 */
public class LoanCodeReverseServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private LoanCodeReverseService loanCodeReverseService;

    @Mock
    private ProcessorChain processorChain;

    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 测试 reverse 方法 - 正常场景
     */
    @Test
    public void testReverse_Success() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_001");
        req.setBizSerial("BIZ20251028001");

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("TEST_ORG");
        systemStatus.setBusinessDate(LocalDate.now());

        // Mock 依赖
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);
        doNothing().when(processorChain).doProcess(any(ReverseLoanCodeContext.class), any(List.class));

        // 执行测试
        loanCodeReverseService.reverse(req);

        // 验证
        ArgumentCaptor<ReverseLoanCodeContext> contextCaptor = ArgumentCaptor.forClass(ReverseLoanCodeContext.class);
        ArgumentCaptor<List> processorListCaptor = ArgumentCaptor.forClass(List.class);

        verify(dailyRepositoryProxy, times(1)).querySystemStatus();
        verify(processorChain, times(1)).doProcess(contextCaptor.capture(), processorListCaptor.capture());

        // 验证 Context 内容
        ReverseLoanCodeContext capturedContext = contextCaptor.getValue();
        Assert.assertEquals("TEST_ORG", capturedContext.getOrg());
        Assert.assertEquals(LocalDate.now(), capturedContext.getBusinessDate());
        Assert.assertEquals("test_uid_001", capturedContext.getUid());
        Assert.assertEquals("BIZ20251028001", capturedContext.getBizSerial());

        // 验证处理器列表
        List<String> processorList = processorListCaptor.getValue();
        Assert.assertNotNull(processorList);
        Assert.assertEquals(ReverseLoanCodeProcessType.getProcessorList(), processorList);
    }

    /**
     * 测试 reverse 方法 - uid 为空
     */
    @Test(expected = LoanBizException.class)
    public void testReverse_EmptyUid() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("");
        req.setBizSerial("BIZ20251028001");

        loanCodeReverseService.reverse(req);
        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 reverse 方法 - uid 为 null
     */
    @Test(expected = LoanBizException.class)
    public void testReverse_NullUid() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid(null);
        req.setBizSerial("BIZ20251028001");

        // 执行测试
        loanCodeReverseService.reverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 reverse 方法 - bizSerial 为空
     */
    @Test(expected = LoanBizException.class)
    public void testReverse_EmptyBizSerial() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_001");
        req.setBizSerial("");

        // 执行测试
        loanCodeReverseService.reverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 reverse 方法 - bizSerial 为 null
     */
    @Test(expected = LoanBizException.class)
    public void testReverse_NullBizSerial() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_001");
        req.setBizSerial(null);

        // 执行测试
        loanCodeReverseService.reverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 fundReverse 方法 - 正常场景
     */
    @Test
    public void testFundReverse_Success() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_002");
        req.setBizSerial("BIZ20251028002");

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("TEST_ORG");
        systemStatus.setBusinessDate(LocalDate.now());

        // Mock 依赖
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);
        doNothing().when(processorChain).doProcess(any(ReverseLoanCodeFundContext.class), any(List.class));

        // 执行测试
        loanCodeReverseService.fundReverse(req);

        // 验证
        ArgumentCaptor<ReverseLoanCodeFundContext> contextCaptor = ArgumentCaptor.forClass(ReverseLoanCodeFundContext.class);
        ArgumentCaptor<List> processorListCaptor = ArgumentCaptor.forClass(List.class);

        verify(dailyRepositoryProxy, times(1)).querySystemStatus();
        verify(processorChain, times(1)).doProcess(contextCaptor.capture(), processorListCaptor.capture());

        // 验证 Context 内容
        ReverseLoanCodeFundContext capturedContext = contextCaptor.getValue();
        Assert.assertEquals("TEST_ORG", capturedContext.getOrg());
        Assert.assertEquals(LocalDate.now(), capturedContext.getBusinessDate());
        Assert.assertEquals("test_uid_002", capturedContext.getUid());
        Assert.assertEquals("BIZ20251028002", capturedContext.getBizSerial());

        // 验证处理器列表
        List<String> processorList = processorListCaptor.getValue();
        Assert.assertNotNull(processorList);
        Assert.assertEquals(ReverseLoanCodeProcessType.getProcessorList(), processorList);
    }

    /**
     * 测试 fundReverse 方法 - uid 为空
     */
    @Test(expected = LoanBizException.class)
    public void testFundReverse_EmptyUid() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("");
        req.setBizSerial("BIZ20251028002");

        // 执行测试
        loanCodeReverseService.fundReverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 fundReverse 方法 - uid 为 null
     */
    @Test(expected = LoanBizException.class)
    public void testFundReverse_NullUid() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid(null);
        req.setBizSerial("BIZ20251028002");

        // 执行测试
        loanCodeReverseService.fundReverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 fundReverse 方法 - bizSerial 为空
     */
    @Test(expected = LoanBizException.class)
    public void testFundReverse_EmptyBizSerial() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_002");
        req.setBizSerial("");

        // 执行测试
        loanCodeReverseService.fundReverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 fundReverse 方法 - bizSerial 为 null
     */
    @Test(expected = LoanBizException.class)
    public void testFundReverse_NullBizSerial() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_002");
        req.setBizSerial(null);

        // 执行测试
        loanCodeReverseService.fundReverse(req);

        // 验证不应该调用 processorChain
        verify(processorChain, never()).doProcess(any(), any());
    }

    /**
     * 测试 reverse 方法 - systemStatus 为 null
     */
    @Test(expected = LoanBizException.class)
    public void testReverse_SystemStatusNull() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_001");
        req.setBizSerial("BIZ20251028001");

        // Mock 依赖 - 返回 null
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(null);

        // 执行测试
        loanCodeReverseService.reverse(req);
    }

    /**
     * 测试 fundReverse 方法 - systemStatus 为 null
     */
    @Test(expected = LoanBizException.class)
    public void testFundReverse_SystemStatusNull() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_002");
        req.setBizSerial("BIZ20251028002");

        // Mock 依赖 - 返回 null
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(null);

        // 执行测试
        loanCodeReverseService.fundReverse(req);
    }

    /**
     * 测试 reverse 方法 - 验证处理器链调用次数和参数
     */
    @Test
    public void testReverse_VerifyProcessorChainCall() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_003");
        req.setBizSerial("BIZ20251028003");

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("TEST_ORG");
        systemStatus.setBusinessDate(LocalDate.now());

        // Mock 依赖
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);

        // 执行测试
        loanCodeReverseService.reverse(req);

        // 验证处理器链调用
        verify(processorChain, times(1)).doProcess(
                any(ReverseLoanCodeContext.class),
                eq(ReverseLoanCodeProcessType.getProcessorList())
        );
    }

    /**
     * 测试 fundReverse 方法 - 验证处理器链调用次数和参数
     */
    @Test
    public void testFundReverse_VerifyProcessorChainCall() {
        // 准备测试数据
        LoanCodeReverseReq req = new LoanCodeReverseReq();
        req.setUid("test_uid_004");
        req.setBizSerial("BIZ20251028004");

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("TEST_ORG");
        systemStatus.setBusinessDate(LocalDate.now());

        // Mock 依赖
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);

        // 执行测试
        loanCodeReverseService.fundReverse(req);

        // 验证处理器链调用
        verify(processorChain, times(1)).doProcess(
                any(ReverseLoanCodeFundContext.class),
                eq(ReverseLoanCodeProcessType.getProcessorList())
        );
    }
}