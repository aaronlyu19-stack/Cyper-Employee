package cn.caijiajia.channelcore.components.service.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanLogBO;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.domain.loan.TermExtLogBO;
import cn.caijiajia.channelcore.components.domain.loan.TermLogBO;
import cn.caijiajia.channelcore.components.integration.loan.LoanProxy;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

/**
 * LoanIntegrationService 单元测试
 *
 * @author wangtaotao
 * @date 2025/12/29
 */
public class LoanIntegrationServiceTest {

    @InjectMocks
    private LoanIntegrationService loanIntegrationService;

    @Mock
    private LoanProxy loanProxy;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试同步账务信息 - 正常场景
     */
    @Test
    public void testSyncLoan_Success() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();

        // Mock 行为 - 不抛出异常
        doNothing().when(loanProxy).syncLoan(any(LoanSyncBO.class));

        // 执行测试
        loanIntegrationService.syncLoan(loanSyncBO);

        // 验证 loanProxy.syncLoan 被调用一次
        verify(loanProxy, times(1)).syncLoan(loanSyncBO);
    }

    /**
     * 测试同步账务信息 - 验证参数传递
     */
    @Test
    public void testSyncLoan_ParameterPassing() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        loanSyncBO.setLendSerial("LEND_SPECIFIC_001");
        loanSyncBO.setRequestSerial("REQ_SPECIFIC_001");

        // Mock 行为
        doNothing().when(loanProxy).syncLoan(any(LoanSyncBO.class));

        // 执行测试
        loanIntegrationService.syncLoan(loanSyncBO);

        // 验证传递的参数是同一个对象
        verify(loanProxy, times(1)).syncLoan(loanSyncBO);

        // 验证没有其他调用
        verifyNoMoreInteractions(loanProxy);
    }

    /**
     * 测试同步账务信息 - 底层抛出异常时，异常应该向上传播
     */
    @Test
    public void testSyncLoan_ExceptionPropagation() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();

        // Mock 行为 - 抛出运行时异常
        RuntimeException expectedException = new RuntimeException("LoanProxy 调用异常");
        doThrow(expectedException).when(loanProxy).syncLoan(any(LoanSyncBO.class));

        // 执行测试并验证异常被传播
        RuntimeException actualException = assertThrows(RuntimeException.class, () -> {
            loanIntegrationService.syncLoan(loanSyncBO);
        });

        // 验证异常内容
        assertEquals("LoanProxy 调用异常", actualException.getMessage());
        assertEquals(expectedException, actualException);

        // 验证 loanProxy.syncLoan 被调用一次
        verify(loanProxy, times(1)).syncLoan(loanSyncBO);
    }

    /**
     * 测试同步账务信息 - null 参数
     */
    @Test
    public void testSyncLoan_NullParameter() {
        // Mock 行为
        doNothing().when(loanProxy).syncLoan(any());

        // 执行测试 - 允许 null 参数传递给下层
        loanIntegrationService.syncLoan(null);

        // 验证 loanProxy.syncLoan 被调用，参数为 null
        verify(loanProxy, times(1)).syncLoan(null);
    }

    /**
     * 测试同步账务信息 - 验证 LoanProxy 设置的结果状态
     */
    @Test
    public void testSyncLoan_ResultStatusSet() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();

        // Mock 行为 - 模拟 LoanProxy 设置同步结果
        doAnswer(invocation -> {
            LoanSyncBO bo = invocation.getArgument(0);
            bo.setLoanSyncStatus(LoanSyncStatus.SUCCESS);
            bo.setCode(ChannelBusinessErrorEnum.SUCCESS.name());
            bo.setMsg(ChannelBusinessErrorEnum.SUCCESS.getMsg());
            return null;
        }).when(loanProxy).syncLoan(any(LoanSyncBO.class));

        // 执行测试
        loanIntegrationService.syncLoan(loanSyncBO);

        // 验证结果被设置
        assertEquals(LoanSyncStatus.SUCCESS, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.SUCCESS.name(), loanSyncBO.getCode());
        assertEquals(ChannelBusinessErrorEnum.SUCCESS.getMsg(), loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanProxy, times(1)).syncLoan(loanSyncBO);
    }

    /**
     * 测试同步账务信息 - 验证失败场景的状态设置
     */
    @Test
    public void testSyncLoan_FailureStatusSet() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();

        // Mock 行为 - 模拟 LoanProxy 设置失败结果
        doAnswer(invocation -> {
            LoanSyncBO bo = invocation.getArgument(0);
            bo.setLoanSyncStatus(LoanSyncStatus.FAIL);
            bo.setCode(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name());
            bo.setMsg("账务同步失败");
            return null;
        }).when(loanProxy).syncLoan(any(LoanSyncBO.class));

        // 执行测试
        loanIntegrationService.syncLoan(loanSyncBO);

        // 验证失败结果被设置
        assertEquals(LoanSyncStatus.FAIL, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), loanSyncBO.getCode());
        assertEquals("账务同步失败", loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanProxy, times(1)).syncLoan(loanSyncBO);
    }

    /**
     * 测试同步账务信息 - 验证只调用一次
     */
    @Test
    public void testSyncLoan_CalledOnce() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();

        // Mock 行为
        doNothing().when(loanProxy).syncLoan(any(LoanSyncBO.class));

        // 执行测试
        loanIntegrationService.syncLoan(loanSyncBO);

        // 验证只调用一次，没有重试逻辑
        verify(loanProxy, times(1)).syncLoan(loanSyncBO);
        verify(loanProxy, never()).syncLoan(argThat(bo -> bo != loanSyncBO));
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的 LoanSyncBO 对象
     */
    private LoanSyncBO createTestLoanSyncBO() {
        LoanSyncBO loanSyncBO = new LoanSyncBO();
        loanSyncBO.setChannel("YQG");
        loanSyncBO.setRequestSerial("REQ20251229001");
        loanSyncBO.setLendSerial("LEND20251229001");
        loanSyncBO.setUid("U123456789");
        loanSyncBO.setChannelOrderNo("ORDER20251229001");
        loanSyncBO.setOrderNo("ORDER_SH_001");
        loanSyncBO.setChannelLoanEventId("EVENT20251229001");
        loanSyncBO.setLendIncome(Indicator.Y);

        // 设置借据变更日志
        LoanLogBO loanLog = new LoanLogBO();
        loanLog.setChannelUid("U123456789");
        loanLog.setChannelOrderNo("ORDER20251229001");
        loanLog.setEventId("EVENT20251229001");
        loanLog.setAdjustType("REPAY");
        loanLog.setLoanPrin(50000);
        loanLog.setLoanTerm(12);
        loanLog.setIntRate(new BigDecimal("0.12"));
        loanLog.setLendingDate(new Date());
        loanSyncBO.setLoanLog(loanLog);

        // 设置分期变更日志
        TermLogBO termLog = new TermLogBO();
        termLog.setChannelUid("U123456789");
        termLog.setChannelOrderNo("ORDER20251229001");
        termLog.setTermNo(1);
        termLog.setAdjustType("REPAY");
        termLog.setPostOrigSchdPrin(new BigDecimal("4000.00"));
        termLog.setPostOrigSchdInt(new BigDecimal("500.00"));
        loanSyncBO.setTermLogs(Arrays.asList(termLog));

        // 设置分期扩展日志
        TermExtLogBO termExtLog = new TermExtLogBO();
        termExtLog.setChannelUid("U123456789");
        termExtLog.setChannelOrderNo("ORDER20251229001");
        termExtLog.setTermNo(1);
        termExtLog.setAdjustType("REPAY");
        loanSyncBO.setTermExtLogs(Arrays.asList(termExtLog));

        return loanSyncBO;
    }
}