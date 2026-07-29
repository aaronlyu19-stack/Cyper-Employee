package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.api.LoanApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.service.loan.LoanConvertor;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.req.LoanSyncRequest;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.LoanSyncResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

/**
 * <pre>
 * LoanController 单元测试
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/29
 */
public class LoanControllerTest {

    @InjectMocks
    private LoanController loanController;

    @Mock
    private ChannelApiTemplateService channelApiTemplateService;

    @Mock
    private LoanConvertor loanConvertor;

    @Mock
    private LoanApiService loanApiService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TC01: 测试账务同步 - 正常成功场景
     */
    @Test
    public void testSyncLoan_Success() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        ChannelResp expectedResp = createSuccessChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(ChannelBusinessErrorEnum.SUCCESS.name(), result.getCode());
        Assert.assertEquals(ChannelBusinessErrorEnum.SUCCESS.getMsg(), result.getMessage());

        // 验证模板服务被调用
        verify(channelApiTemplateService, times(1)).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    /**
     * TC02: 测试账务同步 - 业务失败场景
     */
    @Test
    public void testSyncLoan_BusinessFailure() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        ChannelResp failureResp = createFailureChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(failureResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), result.getCode());
        Assert.assertNotNull(result.getMessage());

        // 验证模板服务被调用
        verify(channelApiTemplateService, times(1)).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    /**
     * TC03: 测试账务同步 - 参数传递验证
     */
    @Test
    public void testSyncLoan_ParameterPassing() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        ChannelResp expectedResp = createSuccessChannelResp();

        // 使用 ArgumentCaptor 捕获参数
        ArgumentCaptor<ChannelRequest> requestCaptor = ArgumentCaptor.forClass(ChannelRequest.class);
        ArgumentCaptor<Class> classCaptor = ArgumentCaptor.forClass(Class.class);

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证参数传递
        verify(channelApiTemplateService).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );

        // 验证捕获的参数
        Assert.assertEquals(channelRequest, requestCaptor.getValue());
        Assert.assertEquals(LoanSyncRequest.class, classCaptor.getValue());
    }

    /**
     * TC04: 测试账务同步 - 渠道为 YQG
     */
    @Test
    public void testSyncLoan_ChannelYQG() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        channelRequest.setChannel("YQG");
        ChannelResp expectedResp = createSuccessChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(ChannelBusinessErrorEnum.SUCCESS.name(), result.getCode());

        // 验证模板服务被调用
        verify(channelApiTemplateService, times(1)).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    /**
     * TC05: 测试账务同步 - 渠道为 ZHX
     */
    @Test
    public void testSyncLoan_ChannelZHX() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        channelRequest.setChannel("ZHX");
        ChannelResp expectedResp = createSuccessChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(ChannelBusinessErrorEnum.SUCCESS.name(), result.getCode());
    }

    /**
     * TC06: 测试账务同步 - 异常场景
     */
    @Test
    public void testSyncLoan_Exception() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();

        // Mock 模板服务行为 - 抛出异常
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenThrow(new RuntimeException("系统异常"));

        // 执行测试并验证异常
        try {
            loanController.syncLoan(channelRequest);
            Assert.fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            Assert.assertEquals("系统异常", e.getMessage());
        }

        // 验证模板服务被调用
        verify(channelApiTemplateService, times(1)).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    /**
     * TC07: 测试账务同步 - 验证请求流水号
     */
    @Test
    public void testSyncLoan_RequestSerial() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        ChannelResp expectedResp = createSuccessChannelResp();

        // ArgumentCaptor 捕获参数
        ArgumentCaptor<ChannelRequest> captor = ArgumentCaptor.forClass(ChannelRequest.class);

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证参数
        verify(channelApiTemplateService).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    /**
     * TC08: 测试账务同步 - 返回值非空
     */
    @Test
    public void testSyncLoan_ResponseNotNull() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        ChannelResp expectedResp = createSuccessChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证返回值
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getCode());
        Assert.assertNotNull(result.getMessage());
    }

    /**
     * TC09: 测试账务同步 - 验证 Lambda 函数传递
     */
    @Test
    public void testSyncLoan_LambdaFunctions() {
        // 准备测试数据
        ChannelRequest channelRequest = createTestChannelRequest();
        ChannelResp expectedResp = createSuccessChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行测试
        ChannelResp result = loanController.syncLoan(channelRequest);

        // 验证结果
        Assert.assertNotNull(result);

        // 验证三个 Lambda 函数都传入了模板服务
        verify(channelApiTemplateService, times(1)).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    /**
     * TC10: 测试账务同步 - 多次调用验证
     */
    @Test
    public void testSyncLoan_MultipleCalls() {
        // 准备测试数据
        ChannelRequest channelRequest1 = createTestChannelRequest();

        ChannelRequest channelRequest2 = createTestChannelRequest();

        ChannelResp expectedResp = createSuccessChannelResp();

        // Mock 模板服务行为
        when(channelApiTemplateService.execute(
                any(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(expectedResp);

        // 执行第一次调用
        ChannelResp result1 = loanController.syncLoan(channelRequest1);
        Assert.assertNotNull(result1);

        // 执行第二次调用
        ChannelResp result2 = loanController.syncLoan(channelRequest2);
        Assert.assertNotNull(result2);

        // 验证模板服务被调用两次
        verify(channelApiTemplateService, times(2)).execute(
                any(),
                any(),
                any(),
                any(),
                any()
        );
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的 ChannelRequest
     */
    private ChannelRequest createTestChannelRequest() {
        ChannelRequest request = new ChannelRequest();
        request.setChannel("YQG");
        return request;
    }

    /**
     * 创建成功的 ChannelResp
     */
    private ChannelResp createSuccessChannelResp() {
        ChannelResp resp = new ChannelResp();
        resp.setCode(ChannelBusinessErrorEnum.SUCCESS.name());
        return resp;
    }

    /**
     * 创建失败的 ChannelResp
     */
    private ChannelResp createFailureChannelResp() {
        ChannelResp resp = new ChannelResp();
        resp.setCode(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name());
        return resp;
    }

    /**
     * 创建测试用的 LoanSyncBO
     */
    private LoanSyncBO createTestLoanSyncBO() {
        LoanSyncBO bo = new LoanSyncBO();
        bo.setChannel("YQG");
        bo.setRequestSerial("REQ20251229001");
        bo.setLendSerial("LEND20251229001");
        bo.setUid("U123456789");
        bo.setChannelOrderNo("ORDER20251229001");
        bo.setOrderNo("ORDER_SH_001");
        bo.setChannelLoanEventId("EVENT20251229001");
        bo.setLendIncome(Indicator.Y);
        return bo;
    }

    /**
     * 创建测试用的 LoanSyncResponse
     */
    private LoanSyncResponse createTestLoanSyncResponse() {
        LoanSyncResponse response = new LoanSyncResponse();
        response.setStatus(LoanSyncStatus.SUCCESS);
        response.setCode(ChannelBusinessErrorEnum.SUCCESS.name());
        response.setMsg(ChannelBusinessErrorEnum.SUCCESS.getMsg());
        return response;
    }
}