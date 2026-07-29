package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ZhxLendAppAcessProcess 单元测试类
 * <p>
 * 本测试类覆盖融担借款准入处理器的核心功能，包括：
 * <ul>
 *   <li>借款准入检查 - 无历史记录、非拒绝状态、拒绝后冷静期等场景</li>
 *   <li>冷静期逻辑 - 在冷静期内、超过冷静期、时间为空等边界情况</li>
 *   <li>幂等性处理 - 已处理订单的重复提交</li>
 * </ul>
 * </p>
 *
 * @author wangtaotao
 * @date 2025-11-27
 * @see ZhxLendAppAcessProcess
 */
@RunWith(MockitoJUnitRunner.class)
public class ZhxLendAppAcessProcessTest {

    @InjectMocks
    private ZhxLendAppAcessProcess zhxLendAppAcessProcess;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private ProcessContext<LendSubmitContext> processContext;

    private LendSubmitContext lendSubmitContext;
    private LendSubmitBO lendSubmitBO;
    private LendConfig lendConfig;

    @Before
    public void setUp() {
        // 初始化测试数据
        lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setChannel("zhx");
        lendSubmitBO.setUid("test_uid_001");
        lendSubmitBO.setLendSerial("test_lend_serial_001");

        lendSubmitContext = new LendSubmitContext();
        lendSubmitContext.setLendSubmitBO(lendSubmitBO);
        lendSubmitContext.setChannel("zhx");

        lendConfig = new LendConfig();
        lendConfig.setNextApplyTimeAfterReject(30); // 默认30天冷静期

        // Mock ProcessContext
        when(processContext.getFacts()).thenReturn(new HashMap<>());
    }

    /**
     * 测试场景：无历史记录，准入应该通过
     * 预期结果：返回PAUSED状态，准入通过
     */
    @Test
    public void testProcess_NoHistoryRecord_ShouldPass() {
        // Given: 无历史借款记录
        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(null);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证结果
        assertEquals("应该返回PAUSED状态", BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals("状态应为PROCESSING", LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
        assertEquals("应该返回成功码", ResponseEnum.SUCCESS, lendSubmitBO.getCode());
        assertEquals("准入通过", "借款准入通过", lendSubmitBO.getMsg());

        // 验证Facts设置
        assertEquals(Indicator.Y, processContext.getFacts().get(BizFactConstant.RD_LEND_APPLY_ACCESS_STATUS.getCode()));
    }

    /**
     * 测试场景：历史记录存在但审核状态不是拒绝
     * 预期结果：准入通过
     */
    @Test
    public void testProcess_HistoryRecordNotRejected_ShouldPass() {
        // Given: 历史记录审核状态为通过
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.audited);
        record.setChannel("zhx");
        record.setLendSerial("old_serial");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入通过
        assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals(LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
        assertEquals(Indicator.Y, processContext.getFacts().get(BizFactConstant.RD_LEND_APPLY_ACCESS_STATUS.getCode()));
    }

    /**
     * 测试场景：未配置冷静期
     * 预期结果：准入通过
     */
    @Test
    public void testProcess_NoCooldownConfigured_ShouldPass() {
        // Given: 未配置冷静期
        lendConfig.setNextApplyTimeAfterReject(null);
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(LocalDateTime.now().minusDays(1));
        record.setChannel("zhx");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入通过
        assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals(LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
    }

    /**
     * 测试场景：在冷静期内（拒绝后10天，需要30天）
     * 预期结果：准入拒绝，提示冷静期拦截
     */
    @Test
    public void testProcess_InCooldownPeriod_ShouldReject() {
        // Given: 10天前被拒绝，冷静期30天
        LocalDateTime rejectedTime = LocalDateTime.now().minusDays(10);
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(rejectedTime);
        record.setChannel("zhx");
        record.setLendSerial("old_serial");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入拒绝
        assertEquals("应该返回SUCCESS状态(流程结束)", BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        assertEquals("状态应为SUBMIT_FAIL", LendStatus.SUBMIT_FAIL, lendSubmitBO.getLendStatus());
        assertEquals("应该返回检查错误码", ResponseEnum.LEND_CHECK_ERROR, lendSubmitBO.getCode());
        assertTrue("错误信息应包含冷静期天数", lendSubmitBO.getMsg().contains("冷静期30天规则拦截"));

        // 验证Facts设置为拒绝
        assertEquals(Indicator.N, processContext.getFacts().get(BizFactConstant.RD_LEND_APPLY_ACCESS_STATUS.getCode()));

        // 验证调用了updateLendRecord
        verify(lendRecordService, times(1)).updateLendRecord(
                eq("zhx"), eq("test_lend_serial_001"), any(LendSubmitBO.class));
    }

    /**
     * 测试场景：超过冷静期（拒绝后31天，需要30天）
     * 预期结果：准入通过
     */
    @Test
    public void testProcess_AfterCooldownPeriod_ShouldPass() {
        // Given: 31天前被拒绝，冷静期30天
        LocalDateTime rejectedTime = LocalDateTime.now().minusDays(31);
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(rejectedTime);
        record.setChannel("zhx");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入通过
        assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals(LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
        assertEquals(ResponseEnum.SUCCESS, lendSubmitBO.getCode());
    }

    /**
     * 测试场景：正好在冷静期边界（拒绝后30天整）
     * 预期结果：准入通过（边界值取开区间）
     */
    @Test
    public void testProcess_ExactlyCooldownPeriod_ShouldPass() {
        // Given: 正好30天前被拒绝
        LocalDateTime rejectedTime = LocalDateTime.now().minusDays(30);
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(rejectedTime);
        record.setChannel("zhx");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入通过（now.isBefore(cooldownEndTime) = false）
        assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals(LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
    }

    /**
     * 测试场景：更新时间为空
     * 预期结果：记录警告日志，准入通过（容错处理）
     */
    @Test
    public void testProcess_UpdateTimeNull_ShouldPass() {
        // Given: 历史记录的更新时间为空
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(null); // 时间为空
        record.setChannel("zhx");
        record.setLendSerial("old_serial");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入通过（容错处理）
        assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals(LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
        assertEquals(ResponseEnum.SUCCESS, lendSubmitBO.getCode());
    }

    /**
     * 测试场景：冷静期配置为0天
     * 预期结果：准入通过
     */
    @Test
    public void testProcess_CooldownZeroDays_ShouldPass() {
        // Given: 冷静期配置为0天
        lendConfig.setNextApplyTimeAfterReject(0);
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(LocalDateTime.now().minusDays(1));
        record.setChannel("zhx");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        ProcessResult result = zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证准入通过
        assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        assertEquals(LendStatus.PROCESSING, lendSubmitBO.getLendStatus());
    }

    /**
     * 测试场景：幂等性检查 - 订单已经是PROCESSING状态
     * 预期结果：直接返回SUCCESS，不重复处理
     */
    @Test
    public void testIdempotent_OrderAlreadyProcessing_ShouldReturnSuccess() {
        // Given: 订单已经处于PROCESSING状态
        LendRecord existingRecord = new LendRecord();
        existingRecord.setLoanStatus(LendStatus.PROCESSING);
        existingRecord.setChannel("zhx");
        existingRecord.setLendSerial("test_lend_serial_001");

        when(lendRecordService.getLendRecord(eq("zhx"), eq("test_lend_serial_001")))
                .thenReturn(existingRecord);

        // When: 执行幂等性检查
        ProcessResult result = zhxLendAppAcessProcess.idempotent(processContext, lendSubmitContext);

        // Then: 验证返回SUCCESS（已处理）
        assertNotNull("幂等性检查应返回结果", result);
        assertEquals("应该返回SUCCESS状态", BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试场景：幂等性检查 - 订单未处理
     * 预期结果：返回null，继续处理
     */
    @Test
    public void testIdempotent_OrderNotProcessed_ShouldReturnNull() {
        // Given: 订单状态为INIT
        LendRecord existingRecord = new LendRecord();
        existingRecord.setLoanStatus(LendStatus.INIT);
        existingRecord.setChannel("zhx");
        existingRecord.setLendSerial("test_lend_serial_001");

        when(lendRecordService.getLendRecord(eq("zhx"), eq("test_lend_serial_001")))
                .thenReturn(existingRecord);

        // When: 执行幂等性检查
        ProcessResult result = zhxLendAppAcessProcess.idempotent(processContext, lendSubmitContext);

        // Then: 验证返回null（继续处理）
        assertNull("未处理订单应返回null", result);
    }

    /**
     * 测试场景：幂等性检查 - 订单不存在
     * 预期结果：返回null，继续处理
     */
    @Test
    public void testIdempotent_OrderNotExists_ShouldReturnNull() {
        // Given: 订单不存在
        when(lendRecordService.getLendRecord(eq("zhx"), eq("test_lend_serial_001")))
                .thenReturn(null);

        // When: 执行幂等性检查
        ProcessResult result = zhxLendAppAcessProcess.idempotent(processContext, lendSubmitContext);

        // Then: 验证返回null（继续处理）
        assertNull("订单不存在应返回null", result);
    }

    /**
     * 测试场景：getName方法
     * 预期结果：返回"借款准入"
     */
    @Test
    public void testGetName_ShouldReturnCorrectName() {
        // When: 获取处理器名称
        String name = zhxLendAppAcessProcess.getName();

        // Then: 验证名称
        assertEquals("借款准入", name);
    }

    /**
     * 测试场景：冷静期内多次调用updateLendRecord
     * 预期结果：验证方法调用次数正确
     */
    @Test
    public void testProcess_InCooldownPeriod_VerifyUpdateCalled() {
        // Given: 在冷静期内
        LocalDateTime rejectedTime = LocalDateTime.now().minusDays(5);
        LendRecord record = new LendRecord();
        record.setAuditStatus(AuditStatus.rejected);
        record.setUpdatedAt(rejectedTime);
        record.setChannel("zhx");
        record.setLendSerial("old_serial");

        when(channelConfigService.getLendConfig("zhx")).thenReturn(lendConfig);
        when(lendRecordService.queryLatestByChannelAndUidAndAuditStatus(
                eq("zhx"), eq("test_uid_001"), eq(AuditStatus.rejected)))
                .thenReturn(record);

        // When: 执行准入检查
        zhxLendAppAcessProcess.process(processContext, lendSubmitContext);

        // Then: 验证updateLendRecord被调用一次
        verify(lendRecordService, times(1)).updateLendRecord(
                eq("zhx"), eq("test_lend_serial_001"), any(LendSubmitBO.class));
    }
}