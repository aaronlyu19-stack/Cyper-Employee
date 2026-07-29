package cn.caijiajia.channelcore.components.integration.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanLogBO;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.domain.loan.TermExtLogBO;
import cn.caijiajia.channelcore.components.domain.loan.TermLogBO;
import cn.caijiajia.channelcore.components.service.loan.LoanConvertor;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.resp.LoanSyncResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

/**
 * LoanProxy 单元测试
 *
 * @author wangtaotao
 * @date 2025/12/29
 */
public class LoanProxyTest {

    @InjectMocks
    private LoanProxy loanProxy;

    @Mock
    private LoanClient loanClient;

    @Mock
    private LoanConvertor loanConvertor;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试同步成功场景
     */
    @Test
    public void testSyncLoan_Success() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncReq loanSyncReq = new LoanSyncReq();
        LoanSyncResp loanSyncResp = createSuccessResponse();

        // Mock 行为
        when(loanConvertor.convertLoanSyncReq(any(LoanSyncBO.class))).thenReturn(loanSyncReq);
        when(loanClient.syncLoan(any(LoanSyncReq.class))).thenReturn(loanSyncResp);

        // 执行测试
        loanProxy.syncLoan(loanSyncBO);

        // 验证结果
        assertEquals(LoanSyncStatus.SUCCESS, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.SUCCESS.name(), loanSyncBO.getCode());
        assertEquals(ChannelBusinessErrorEnum.SUCCESS.getMsg(), loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanConvertor, times(1)).convertLoanSyncReq(any(LoanSyncBO.class));
        verify(loanClient, times(1)).syncLoan(any(LoanSyncReq.class));
    }

    /**
     * 测试同步失败场景 - 业务失败
     */
    @Test
    public void testSyncLoan_BusinessFailure() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncReq loanSyncReq = new LoanSyncReq();
        LoanSyncResp loanSyncResp = createFailureResponse();

        // Mock 行为
        when(loanConvertor.convertLoanSyncReq(any(LoanSyncBO.class))).thenReturn(loanSyncReq);
        when(loanClient.syncLoan(any(LoanSyncReq.class))).thenReturn(loanSyncResp);

        // 执行测试
        loanProxy.syncLoan(loanSyncBO);

        // 验证结果
        assertEquals(LoanSyncStatus.FAIL, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), loanSyncBO.getCode());
        assertEquals("业务处理失败", loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanConvertor, times(1)).convertLoanSyncReq(any(LoanSyncBO.class));
        verify(loanClient, times(1)).syncLoan(any(LoanSyncReq.class));
    }

    /**
     * 测试同步失败场景 - 返回null
     */
    @Test
    public void testSyncLoan_NullResponse() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncReq loanSyncReq = new LoanSyncReq();

        // Mock 行为
        when(loanConvertor.convertLoanSyncReq(any(LoanSyncBO.class))).thenReturn(loanSyncReq);
        when(loanClient.syncLoan(any(LoanSyncReq.class))).thenReturn(null);

        // 执行测试
        loanProxy.syncLoan(loanSyncBO);

        // 验证结果
        assertEquals(LoanSyncStatus.FAIL, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), loanSyncBO.getCode());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.getMsg(), loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanConvertor, times(1)).convertLoanSyncReq(any(LoanSyncBO.class));
        verify(loanClient, times(1)).syncLoan(any(LoanSyncReq.class));
    }

    /**
     * 测试 FeignException 异常场景
     */
    @Test
    public void testSyncLoan_FeignException() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncReq loanSyncReq = new LoanSyncReq();

        // 创建 FeignException
        Request request = Request.create(
                Request.HttpMethod.POST,
                "http://test.com",
                Collections.emptyMap(),
                null,
                new RequestTemplate()
        );
        FeignException feignException = new FeignException.InternalServerError(
                "Feign调用失败",
                request,
                null,
                null
        );

        // Mock 行为
        when(loanConvertor.convertLoanSyncReq(any(LoanSyncBO.class))).thenReturn(loanSyncReq);
        when(loanClient.syncLoan(any(LoanSyncReq.class))).thenThrow(feignException);

        // 执行测试
        loanProxy.syncLoan(loanSyncBO);

        // 验证结果
        assertEquals(LoanSyncStatus.FAIL, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.CALL_EXTERNAL_ERROR.name(), loanSyncBO.getCode());

        // 验证方法调用
        verify(loanConvertor, times(1)).convertLoanSyncReq(any(LoanSyncBO.class));
        verify(loanClient, times(1)).syncLoan(any(LoanSyncReq.class));
    }

    /**
     * 测试通用异常场景
     */
    @Test
    public void testSyncLoan_GeneralException() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncReq loanSyncReq = new LoanSyncReq();

        // Mock 行为
        when(loanConvertor.convertLoanSyncReq(any(LoanSyncBO.class))).thenReturn(loanSyncReq);
        when(loanClient.syncLoan(any(LoanSyncReq.class)))
                .thenThrow(new RuntimeException("系统异常"));

        // 执行测试
        loanProxy.syncLoan(loanSyncBO);

        // 验证结果
        assertEquals(LoanSyncStatus.FAIL, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.CALL_EXTERNAL_ERROR.name(), loanSyncBO.getCode());
        assertEquals("系统异常", loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanConvertor, times(1)).convertLoanSyncReq(any(LoanSyncBO.class));
        verify(loanClient, times(1)).syncLoan(any(LoanSyncReq.class));
    }

    /**
     * 测试转换过程中发生异常
     */
    @Test
    public void testSyncLoan_ConvertorException() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();

        // Mock 行为 - 转换器抛出异常
        when(loanConvertor.convertLoanSyncReq(any(LoanSyncBO.class)))
                .thenThrow(new RuntimeException("转换异常"));

        // 执行测试
        loanProxy.syncLoan(loanSyncBO);

        // 验证结果
        assertEquals(LoanSyncStatus.FAIL, loanSyncBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.CALL_EXTERNAL_ERROR.name(), loanSyncBO.getCode());
        assertEquals("转换异常", loanSyncBO.getMsg());

        // 验证方法调用
        verify(loanConvertor, times(1)).convertLoanSyncReq(any(LoanSyncBO.class));
        verify(loanClient, times(0)).syncLoan(any(LoanSyncReq.class));
    }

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

    /**
     * 创建成功响应
     */
    private LoanSyncResp createSuccessResponse() {
        LoanSyncResp response = new LoanSyncResp();
        response.setRespCode(String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));
        response.setRespDesc("同步成功");
        return response;
    }

    /**
     * 创建失败响应
     */
    private LoanSyncResp createFailureResponse() {
        LoanSyncResp response = new LoanSyncResp();
        response.setRespCode("9999");
        response.setRespDesc("业务处理失败");
        return response;
    }
}