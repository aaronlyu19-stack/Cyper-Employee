package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ZhxCreditApplySubmitProcess 单元测试类
 * <p>
 * 本测试类覆盖中禾信进件提交处理器的核心功能，包括：
 * <ul>
 *   <li>进件提交成功场景 - AC返回AUDITING状态</li>
 *   <li>进件审核拒绝场景 - AC返回DENIED状态（BS-6469新增）</li>
 *   <li>进件提交失败场景 - AC返回空或异常</li>
 *   <li>进件资料审核不通过 - AC返回E_C_3错误码</li>
 *   <li>幂等性处理 - 已处理订单的重复提交</li>
 * </ul>
 * </p>
 *
 * @author wangtaotao
 * @date 2025-01-12
 * @see ZhxCreditApplySubmitProcess
 */
@RunWith(MockitoJUnitRunner.class)
public class ZhxCreditApplySubmitProcessTest {

    @InjectMocks
    private ZhxCreditApplySubmitProcess zhxCreditApplySubmitProcess;

    @Mock
    private CreditApplyService creditApplyService;

    @Mock
    private CreditQueryService creditQueryService;

    @Mock
    private ProcessContext<ZhxLendApplyContext> processContext;

    private ZhxLendApplyContext zhxLendApplyContext;
    private CreditApplyBO creditApplyBO;
    private LendSubmitBO lendSubmitBO;

    @Before
    public void setUp() {
        // 初始化测试数据
        creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel("zhx");
        creditApplyBO.setApplySerial("test_apply_serial_001");
        creditApplyBO.setUid("test_uid_001");

        lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setChannel("zhx");
        lendSubmitBO.setLendSerial("test_lend_serial_001");
        lendSubmitBO.setUid("test_uid_001");

        zhxLendApplyContext = new ZhxLendApplyContext();
        zhxLendApplyContext.setChannel("zhx");
        zhxLendApplyContext.setApplySerial("test_apply_serial_001");
        zhxLendApplyContext.setCreditApplyBO(creditApplyBO);
        zhxLendApplyContext.setLendSubmitBO(lendSubmitBO);

        // Mock ProcessContext
        when(processContext.getFacts()).thenReturn(new HashMap<>());
    }

    /**
     * 测试场景：进件提交成功，AC返回AUDITING状态
     * 预期结果：流程成功，状态设置为AUDITING
     */
    @Test
    public void testProcess_SubmitSuccess_WithAuditingStatus() {
        // Given: AC返回AUDITING状态
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus(CreditApplyStatus.AUDITING.name());
        submitBO.setReturnMessage("进件提交成功，等待审核");

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证结果
        assertEquals("应该返回SUCCESS状态", BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        assertEquals("授信状态应为AUDITING", CreditApplyStatus.AUDITING, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回成功码", ResponseEnum.SUCCESS, creditApplyBO.getCode());
        assertNotNull("消息不应为空", creditApplyBO.getMsg());

        // 验证调用了更新方法
        verify(creditApplyService, times(1)).channelApply(any(CreditApplyBO.class));
        verify(creditApplyService, times(1)).updateApplyRecord(any(CreditApplyBO.class));
    }

    /**
     * 测试场景：进件审核拒绝，AC返回DENIED状态（BS-6469）
     * 预期结果：流程结束，状态设置为SUBMIT_FAIL，返回审核拒绝错误码
     */
    @Test
    public void testProcess_AuditDenied_ShouldSetSubmitFail() {
        // Given: AC返回DENIED状态
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus(CreditAuditStatus.DENIED.name());
        submitBO.setReturnMessage("风险评估未通过，拒绝授信");

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证授信结果
        assertEquals("授信状态应为SUBMIT_FAIL", CreditApplyStatus.SUBMIT_FAIL, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回审核拒绝错误码", ResponseEnum.CREDIT_APPLY_AUDITING_DENIED, creditApplyBO.getCode());
        assertEquals("错误消息应为AC返回的消息", "风险评估未通过，拒绝授信", creditApplyBO.getMsg());

        // 验证借款结果
        assertEquals("借款状态应为SUBMIT_FAIL", LendStatus.SUBMIT_FAIL, lendSubmitBO.getLendStatus());
        assertEquals("借款错误码应一致", ResponseEnum.CREDIT_APPLY_AUDITING_DENIED, lendSubmitBO.getCode());
        assertEquals("借款错误消息应一致", "风险评估未通过，拒绝授信", lendSubmitBO.getMsg());

        // 验证流程结果
        assertEquals("应该返回ERROR状态", BizFlowStatus.ERROR, result.getProcessExecStatus());
    }

    /**
     * 测试场景：进件审核拒绝，AC返回消息为空
     * 预期结果：使用默认错误消息
     */
    @Test
    public void testProcess_AuditDenied_WithEmptyMessage() {
        // Given: AC返回DENIED状态，但消息为空
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus(CreditAuditStatus.DENIED.name());
        submitBO.setReturnMessage("");

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证使用默认消息
        assertEquals("授信状态应为SUBMIT_FAIL", CreditApplyStatus.SUBMIT_FAIL, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回审核拒绝错误码", ResponseEnum.CREDIT_APPLY_AUDITING_DENIED, creditApplyBO.getCode());
        assertEquals("应该使用默认错误消息",
                ResponseEnum.CREDIT_APPLY_AUDITING_DENIED.getMsg(),
                creditApplyBO.getMsg());
    }

    /**
     * 测试场景：进件审核拒绝，AC返回消息为null
     * 预期结果：使用默认错误消息
     */
    @Test
    public void testProcess_AuditDenied_WithNullMessage() {
        // Given: AC返回DENIED状态，但消息为null
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus(CreditAuditStatus.DENIED.name());
        submitBO.setReturnMessage(null);

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证使用默认消息
        assertEquals("应该使用默认错误消息",
                ResponseEnum.CREDIT_APPLY_AUDITING_DENIED.getMsg(),
                creditApplyBO.getMsg());
    }

    /**
     * 测试场景：进件提交失败，AC返回null
     * 预期结果：状态设置为SUBMIT_FAIL，返回提交失败错误码
     */
    @Test
    public void testProcess_SubmitFail_ACReturnNull() {
        // Given: AC返回null
        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(null);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证结果
        assertEquals("授信状态应为SUBMIT_FAIL", CreditApplyStatus.SUBMIT_FAIL, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回提交失败错误码", ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR, creditApplyBO.getCode());
        assertEquals("借款状态应为SUBMIT_FAIL", LendStatus.SUBMIT_FAIL, lendSubmitBO.getLendStatus());
        assertEquals("应该返回ERROR状态", BizFlowStatus.ERROR, result.getProcessExecStatus());
    }

    /**
     * 测试场景：进件提交失败，AC返回空processStatus
     * 预期结果：状态设置为SUBMIT_FAIL，返回提交失败错误码
     */
    @Test
    public void testProcess_SubmitFail_WithEmptyProcessStatus() {
        // Given: AC返回空processStatus
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus("");
        submitBO.setReturnMessage("系统异常");

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证结果
        assertEquals("授信状态应为SUBMIT_FAIL", CreditApplyStatus.SUBMIT_FAIL, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回提交失败错误码", ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR, creditApplyBO.getCode());
        assertEquals("应该包含AC返回的消息", "系统异常", creditApplyBO.getMsg());
    }

    /**
     * 测试场景：进件资料审核不通过，AC返回E_C_3错误码
     * 预期结果：状态设置为SUBMIT_FAIL，返回资料审核不通过错误码
     */
    @Test
    public void testProcess_DataNotPass_WithErrorCode() {
        // Given: AC返回E_C_3错误码
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus(null);
        submitBO.setErrorCode("E_C_3");
        submitBO.setReturnMessage("身份证信息不完整");

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证结果
        assertEquals("授信状态应为SUBMIT_FAIL", CreditApplyStatus.SUBMIT_FAIL, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回资料不通过错误码", ResponseEnum.CREDIT_DATA_NOT_PASS, creditApplyBO.getCode());
        assertEquals("应该包含AC返回的消息", "身份证信息不完整", creditApplyBO.getMsg());
        assertEquals("借款状态应为SUBMIT_FAIL", LendStatus.SUBMIT_FAIL, lendSubmitBO.getLendStatus());
    }

    /**
     * 测试场景：进件提交成功但未到审核中，返回PROCESSING状态
     * 预期结果：状态设置为PROCESSING，流程暂停等待重试
     */
    @Test
    public void testProcess_SubmitSuccess_NotYetAuditing() {
        // Given: AC返回其他状态（未到AUDITING）
        CreditApplySubmitBO submitBO = new CreditApplySubmitBO();
        submitBO.setProcessStatus(CreditAuditStatus.CHECKING.name());
        submitBO.setReturnMessage("进件检查中");

        when(creditApplyService.channelApply(any(CreditApplyBO.class)))
                .thenReturn(submitBO);
        doNothing().when(creditApplyService).updateApplyRecord(any(CreditApplyBO.class));

        // When: 执行进件提交
        ProcessResult result = zhxCreditApplySubmitProcess.process(processContext, zhxLendApplyContext);

        // Then: 验证结果
        assertEquals("授信状态应为PROCESSING", CreditApplyStatus.PROCESSING, creditApplyBO.getCreditApplyStatus());
        assertEquals("应该返回PAUSED状态", BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals("错误消息应提示重试", "授信记录未到审核中，请重试", creditApplyBO.getMsg());
    }

    /**
     * 测试场景：幂等性检查 - 订单已经提交成功
     * 预期结果：直接返回SUCCESS，不重复处理
     */
    @Test
    public void testIdempotent_OrderAlreadySubmitted_ShouldReturnSuccess() {
        // Given: 订单已经提交成功（状态 >= SUBMIT_SUCCESS）
        CreditApplyRecord existingRecord = new CreditApplyRecord();
        existingRecord.setCreditStatus(CreditApplyStatus.AUDITING);
        existingRecord.setChannel("zhx");
        existingRecord.setRequestSerial("test_apply_serial_001");

        when(creditQueryService.findApplyRecord(eq("zhx"), eq("test_apply_serial_001")))
                .thenReturn(existingRecord);

        // When: 执行幂等性检查
        ProcessResult result = zhxCreditApplySubmitProcess.idempotent(processContext, zhxLendApplyContext);

        // Then: 验证返回SUCCESS（已处理）
        assertNotNull("幂等性检查应返回结果", result);
        assertEquals("应该返回SUCCESS状态", BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试场景：幂等性检查 - 订单未提交
     * 预期结果：返回null，继续处理
     */
    @Test
    public void testIdempotent_OrderNotSubmitted_ShouldReturnNull() {
        // Given: 订单状态为INIT（小于SUBMIT_SUCCESS）
        CreditApplyRecord existingRecord = new CreditApplyRecord();
        existingRecord.setCreditStatus(CreditApplyStatus.INIT);
        existingRecord.setChannel("zhx");
        existingRecord.setRequestSerial("test_apply_serial_001");

        when(creditQueryService.findApplyRecord(eq("zhx"), eq("test_apply_serial_001")))
                .thenReturn(existingRecord);

        // When: 执行幂等性检查
        ProcessResult result = zhxCreditApplySubmitProcess.idempotent(processContext, zhxLendApplyContext);

        // Then: 验证返回null（继续处理）
        assertNull("未提交订单应返回null", result);
    }

    /**
     * 测试场景：幂等性检查 - 订单不存在
     * 预期结果：返回null，继续处理
     */
    @Test
    public void testIdempotent_OrderNotExists_ShouldReturnNull() {
        // Given: 订单不存在
        when(creditQueryService.findApplyRecord(eq("zhx"), eq("test_apply_serial_001")))
                .thenReturn(null);

        // When: 执行幂等性检查
        ProcessResult result = zhxCreditApplySubmitProcess.idempotent(processContext, zhxLendApplyContext);

        // Then: 验证返回null（继续处理）
        assertNull("订单不存在应返回null", result);
    }

    /**
     * 测试场景：getName方法
     * 预期结果：返回"进件提交"
     */
    @Test
    public void testGetName_ShouldReturnCorrectName() {
        // When: 获取处理器名称
        String name = zhxCreditApplySubmitProcess.getName();

        // Then: 验证名称
        assertEquals("进件提交", name);
    }

    /**
     * 测试场景：异常重试配置
     * 预期结果：发生异常时应该重试
     */
    @Test
    public void testRetryOnException_ShouldReturnTrue() {
        // Given: 任意异常
        Exception exception = new RuntimeException("Test exception");

        // When: 检查是否重试
        boolean shouldRetry = zhxCreditApplySubmitProcess.retryOnException(
                processContext, zhxLendApplyContext, exception);

        // Then: 验证应该重试
        assertTrue("发生异常时应该重试", shouldRetry);
    }

    /**
     * 测试场景：handleProcess处理SUBMIT_FAIL状态
     * 预期结果：返回ERROR状态
     */
    @Test
    public void testHandleProcess_WithSubmitFail_ShouldReturnError() {
        // Given: 授信状态为SUBMIT_FAIL
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        creditApplyBO.setMsg("提交失败原因");

        // When: 执行状态处理
        ProcessResult result = zhxCreditApplySubmitProcess.handleProcess(zhxLendApplyContext);

        // Then: 验证返回ERROR
        assertEquals("应该返回ERROR状态", BizFlowStatus.ERROR, result.getProcessExecStatus());
        assertEquals("错误消息应一致", "提交失败原因", result.getMessage());
    }

    /**
     * 测试场景：handleProcess处理AUDITING状态
     * 预期结果：返回SUCCESS状态
     */
    @Test
    public void testHandleProcess_WithAuditing_ShouldReturnSuccess() {
        // Given: 授信状态为AUDITING
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.AUDITING);

        // When: 执行状态处理
        ProcessResult result = zhxCreditApplySubmitProcess.handleProcess(zhxLendApplyContext);

        // Then: 验证返回SUCCESS
        assertEquals("应该返回SUCCESS状态", BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试场景：handleProcess处理PROCESSING状态
     * 预期结果：返回PAUSED状态
     */
    @Test
    public void testHandleProcess_WithProcessing_ShouldReturnPaused() {
        // Given: 授信状态为PROCESSING
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.PROCESSING);

        // When: 执行状态处理
        ProcessResult result = zhxCreditApplySubmitProcess.handleProcess(zhxLendApplyContext);

        // Then: 验证返回PAUSED
        assertEquals("应该返回PAUSED状态", BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals("错误消息应提示重试", "授信记录未到审核中，请重试", result.getMessage());
    }
}
