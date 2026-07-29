package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.riskbizcore.common.constant.AuditStatusEnum;
import cn.caijiajia.riskbizcore.common.constant.LimitChangeStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * P3BaseCheckProcess单元测试类
 *
 * @author chenjingxuan
 * @date 2025/1/14 6:01 PM
 */
@ExtendWith(MockitoExtension.class)
class P3BaseCheckProcessTest {

    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private PendingLendRequestService mockPendingLendRequestService;
    @Mock
    private PreLoanManageService mockPreLoanManageService;

    @InjectMocks
    private P3BaseCheckProcess p3BaseCheckProcessUnderTest;

    @Mock
    private ProcessContext<PreLoanProcessContext> processContext;
    @Mock
    private PreLendExecutionReq preLendExecutionReq;
    @Mock
    private PreLoanProcessContext preLoanProcessContext;

    @BeforeEach
    void setUp() {
        // 确保 processContext 返回的是 preLoanProcessContext
        when(processContext.getRequestParam()).thenReturn(preLoanProcessContext);
        // 确保 preLoanProcessContext 返回的是 preLendExecutionReq
        when(preLoanProcessContext.getPreLendExecutionReq()).thenReturn(preLendExecutionReq);
        when(preLendExecutionReq.getUid()).thenReturn("uid");
        when(preLendExecutionReq.getLendType()).thenReturn("lendType");
    }

    @Test
    void testGetName() {
        assertThat(p3BaseCheckProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Configure PendingLendRequestService.queryInitPreLoanInfo(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setLendToken("lendToken");
        pendingLendRequest.setUid("uid");
        pendingLendRequest.setRequestedPrincipal(0);
        pendingLendRequest.setActualPrincipal(0);
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);

        // Run the test
        final ProcessResult result = p3BaseCheckProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockModelMapper).map(any(Object.class), eq(PendingLendRequestBo.builder().build()));
    }

    @Test
    void testDealProcess_PendingLendRequestServiceReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(null);

        // Run the test
        assertThatThrownBy(() -> p3BaseCheckProcessUnderTest.dealProcess(context))
                .isInstanceOf(CjjServerException.class);
    }

    /**
     * 测试非额度重审用户审核状态为拒绝的情况。
     * 期望结果：抛出异常PRE_LOAN_DENIED_ERROR
     */
    @Test
    void dealProcess_NewUserDeniedStatus_ThrowsException() {
        // 设置新用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("");
        when(preLoanProcessContext.getAuditStatus()).thenReturn(AuditStatusEnum.DENIED.name());
        when(preLendExecutionReq.getLoanLifeToken()).thenReturn("loanLifeToken");

        // 模拟查询预借款方案的结果
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);

        // 执行被测方法并验证异常
        Exception exception = assertThrows(CjjClientException.class, () -> {
            p3BaseCheckProcessUnderTest.dealProcess(processContext);
        });

        // 验证结果
        assertThat(exception.getMessage()).isEqualTo(ErrorRspCode.PRE_LOAN_DENIED_ERROR.getMsg());
        verify(mockPreLoanManageService).dealPreLoanDenied("uid", "loanLifeToken");
    }

    /**
     * 测试非额度重审用户审核状态为审核中的情况。
     * 期望结果：抛出异常PRE_LOAN_NOT_ACCEPTED_ERROR
     */
    @Test
    void dealProcess_NewUserAuditingStatus_ThrowsException() {
        // 设置新用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("");
        when(preLoanProcessContext.getAuditStatus()).thenReturn(AuditStatusEnum.AUDITING.name());

        // 模拟查询预借款方案的结果
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);

        // 执行被测方法并验证异常
        Exception exception = assertThrows(CjjClientException.class, () -> {
            p3BaseCheckProcessUnderTest.dealProcess(processContext);
        });

        // 验证结果
        assertThat(exception.getMessage()).isEqualTo(ErrorRspCode.PRE_LOAN_NOT_ACCEPTED_ERROR.getMsg());
    }

    /**
     * 测试非额度重审用户审核状态为通过的情况。
     * 期望结果：不抛出异常
     */
    @Test
    void dealProcess_AllChecksPassed_ReturnsSuccess() {
        // 设置新用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("");
        when(preLoanProcessContext.getAuditStatus()).thenReturn(AuditStatusEnum.ACCEPTED.name());

        // 模拟查询预借款方案的结果
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);
        PendingLendRequestBo pendingLendRequestBo = new PendingLendRequestBo();

        // 执行被测方法
        ProcessResult result = p3BaseCheckProcessUnderTest.dealProcess(processContext);

        // 验证结果
        assertThat(result).isNotNull();
        verify(mockPreLoanManageService, never()).dealPreLoanDenied(anyString(), anyString());
        verify(mockModelMapper).map(pendingLendRequest, pendingLendRequestBo);
    }

    /**
     * 测试额度重审用户审核状态为拒绝的情况。
     * 期望结果：抛出异常PRE_LOAN_DENIED_ERROR
     */
    @Test
    void dealProcess_ReviewUserDeniedStatus_ThrowsException() {
        // 设置重审用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("limitReview");
        when(preLendExecutionReq.getLoanLifeToken()).thenReturn("loanLifeToken");
        when(preLoanProcessContext.getAuditStatus()).thenReturn(LimitChangeStatusEnum.V_ERROR.name());

        // 模拟查询预借款方案的结果
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);

        // 执行被测方法并验证异常
        Exception exception = assertThrows(CjjClientException.class, () -> {
            p3BaseCheckProcessUnderTest.dealProcess(processContext);
        });

        // 验证结果
        assertThat(exception.getMessage()).isEqualTo(ErrorRspCode.PRE_LOAN_DENIED_ERROR.getMsg());
        verify(mockPreLoanManageService).dealPreLoanDenied("uid", "loanLifeToken");
    }

    /**
     * 测试额度重审用户审核状态为审核中的情况。
     * 期望结果：抛出异常PRE_LOAN_NOT_ACCEPTED_ERROR
     */
    @Test
    void dealProcess_ReviewUserNotAcceptedStatus_ThrowsException() {
        // 设置重审用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("limitReview");
        when(preLoanProcessContext.getAuditStatus()).thenReturn(LimitChangeStatusEnum.PROCESS.name());

        // 模拟查询预借款方案的结果
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);

        // 执行被测方法并验证异常
        Exception exception = assertThrows(CjjClientException.class, () -> {
            p3BaseCheckProcessUnderTest.dealProcess(processContext);
        });

        // 验证结果
        assertThat(exception.getMessage()).isEqualTo(ErrorRspCode.PRE_LOAN_NOT_ACCEPTED_ERROR.getMsg());
    }

    /**
     * 测试非额度重审用户审核状态为通过的情况。
     * 期望结果：不抛出异常
     */
    @Test
    void dealProcess_ReviewUserAllChecksPassed_ReturnsSuccess() {
        // 设置新用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("limitReview");
        when(preLoanProcessContext.getAuditStatus()).thenReturn(LimitChangeStatusEnum.SUCCESS.name());

        // 模拟查询预借款方案的结果
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        when(mockPendingLendRequestService.queryInitPreLoanInfo("uid", "lendType")).thenReturn(pendingLendRequest);
        PendingLendRequestBo pendingLendRequestBo = new PendingLendRequestBo();

        // 执行被测方法
        ProcessResult result = p3BaseCheckProcessUnderTest.dealProcess(processContext);

        // 验证结果
        assertThat(result).isNotNull();
        verify(mockPreLoanManageService, never()).dealPreLoanDenied(anyString(), anyString());
        verify(mockModelMapper).map(pendingLendRequest, pendingLendRequestBo);
    }
}
