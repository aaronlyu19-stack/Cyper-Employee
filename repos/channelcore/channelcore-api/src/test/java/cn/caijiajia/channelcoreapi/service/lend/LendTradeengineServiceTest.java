package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.ChannelConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.lend.ILendDelegator;
import cn.caijiajia.channelcoreapi.repository.LendTermSnapshotRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LendTradeengineService 单元测试类
 *
 * @author shaowei.duan
 * @date 2025-06-22
 */
class LendTradeengineServiceTest {

    @InjectMocks
    private LendTradeengineService lendTradeengineService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private ChannelGwService channelGwService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private LendTermSnapshotRepository lendTermSnapshotRepository;

    @Mock
    private ILendDelegator lendDelegator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(delegatorFactory.getDelegator(ILendDelegator.class)).thenReturn(lendDelegator);
    }

    /**
     * 测试：lendAuditReult - 成功获取审核结果
     */
    @Test
    void testLendAuditResult_Success() {
        // Arrange
        String uid = "UID001";
        String bizSerial = "BIZ001";
        LeLendResultBO expectedResult = new LeLendResultBO()
                .setRespCode(ResponseEnum.SUCCESS.getCode());

        when(lendDelegator.getLendAuditResult(any(LeLendResultQueryBO.class)))
                .thenReturn(expectedResult);

        // Act
        LeLendResultBO result = lendTradeengineService.lendAuditReult(uid, bizSerial);

        // Assert
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS.getCode(), result.getRespCode());
        verify(lendDelegator, times(1)).getLendAuditResult(any(LeLendResultQueryBO.class));
    }

    /**
     * 测试：loanedResultPulled - 成功拉取放款结果
     */
    @Test
    void testLoanedResultPulled_Success() {
        // Arrange
        LendSubmitBO lendSubmitBO = createMockLendSubmitBO();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanedResultPulledUrl("http://test.com/loaned");

        LendLoanedResultPullGwResponse gwResponse = new LendLoanedResultPullGwResponse();
        gwResponse.setStatus(ChannelGwStatus.SUCCESS);
        gwResponse.setLoanStatus(TeLendStatus.LEND_SUCCESS.name());
        gwResponse.setDueDate(LocalDate.now().plusMonths(12));
        gwResponse.setLendTime(LocalDateTime.now());
        gwResponse.setLoanNo("LOAN001");
        gwResponse.setLendNo("LEND001");

        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(LendLoanedResultPullGwResponse.class)))
                .thenReturn(gwResponse);

        // Act
        LendLoanedNotifyBO result = lendTradeengineService.loanedResultPulled(lendSubmitBO, lendConfig);

        // Assert
        assertNotNull(result);
        assertEquals(TeLendStatus.LEND_SUCCESS.name(), result.getLoanStatus());
        assertEquals("LOAN001", result.getChannelLoanId());
        assertEquals("LEND001", result.getChannelLendSerial());
        verify(channelGwService, times(1)).sendMsg(anyString(), anyString(), any(), eq(LendLoanedResultPullGwResponse.class));
    }

    /**
     * 测试：loanedResultPulled - 放款状态为空抛出异常
     */
    @Test
    void testLoanedResultPulled_EmptyLoanStatus() {
        // Arrange
        LendSubmitBO lendSubmitBO = createMockLendSubmitBO();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanedResultPulledUrl("http://test.com/loaned");

        LendLoanedResultPullGwResponse gwResponse = new LendLoanedResultPullGwResponse();
        gwResponse.setStatus(ChannelGwStatus.SUCCESS);
        gwResponse.setLoanStatus(null); // Empty loan status

        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(LendLoanedResultPullGwResponse.class)))
                .thenReturn(gwResponse);

        // Act & Assert
        assertThrows(ApiBizException.class, () -> lendTradeengineService.loanedResultPulled(lendSubmitBO, lendConfig));
    }

    /**
     * 测试：lendLoanedNotify - 放款中状态直接返回false
     */
    @Test
    void testLendLoanedNotify_LendingStatus() {
        // Arrange
        LendLoanedNotifyBO notifyBO = new LendLoanedNotifyBO();
        notifyBO.setLoanStatus(TeLendStatus.LENDING.name());

        // Act
        boolean result = lendTradeengineService.lendLoanedNotify(notifyBO);

        // Assert
        assertFalse(result);
        verify(lendRecordService, never()).queryByChannelParam(anyString(), anyString(), anyString());
    }

    /**
     * 测试：lendLoanedNotify - 渠道订单号和流水号都为空抛出异常
     */
    @Test
    void testLendLoanedNotify_BothSerialAndIdBlank() {
        // Arrange
        LendLoanedNotifyBO notifyBO = new LendLoanedNotifyBO();
        notifyBO.setLoanStatus(TeLendStatus.LEND_SUCCESS.name());
        notifyBO.setChannel("CHANNEL1");
        notifyBO.setChannelLendSerial(null);
        notifyBO.setChannelLoanId(null);

        // Act & Assert
        assertThrows(ApiBizException.class, () -> lendTradeengineService.lendLoanedNotify(notifyBO));
    }

    /**
     * 测试：lendLoanedNotify - 放款记录不存在抛出异常
     */
    @Test
    void testLendLoanedNotify_LendRecordNotExist() {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), anyString()))
                .thenReturn(null);

        // Act & Assert
        assertThrows(ApiBizException.class, () -> lendTradeengineService.lendLoanedNotify(notifyBO));
    }

    /**
     * 测试：lendLoanedNotify - 已拉取过计划直接返回true
     */
    @Test
    void testLendLoanedNotify_AlreadyPulled() {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        LendRecord lendRecord = createMockLendRecord();
        LendSubmitBO lendSubmitBO = createMockLendSubmitBO();
        lendSubmitBO.setLendLoanPlanPulled(Indicator.Y);
        lendRecord.setLendInfo(JSON.toJSONString(lendSubmitBO));

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), anyString()))
                .thenReturn(lendRecord);

        // Act
        boolean result = lendTradeengineService.lendLoanedNotify(notifyBO);

        // Assert
        assertTrue(result);
        verify(lendDelegator, never()).lendLoanedNotify(any());
    }

    /**
     * 测试：lendLoanedNotify - 贷中审核拒绝直接返回true
     */
    @Test
    void testLendLoanedNotify_AuditRejected() {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        LendRecord lendRecord = createMockLendRecord();
        lendRecord.setAuditStatus(AuditStatus.rejected);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.N);

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), anyString()))
                .thenReturn(lendRecord);
        when(channelConfigService.getLendConfig(anyString())).thenReturn(lendConfig);

        // Act
        boolean result = lendTradeengineService.lendLoanedNotify(notifyBO);

        // Assert
        assertTrue(result);
        verify(lendDelegator, never()).lendLoanedNotify(any());
        verify(lendRecordService, times(1)).updateLendRecord(anyString(), anyString(), any());
    }

    /**
     * 测试：lendLoanedNotify - 成功通知并保存快照
     */
    @Test
    void testLendLoanedNotify_SuccessWithSnapshot() {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setLendTime(LocalDateTime.now());
        LendRecord lendRecord = createMockLendRecord();

        LendConfig lendConfig = new LendConfig();
        lendConfig.setRepayQuerGuaranteePlansQueryUrl("http://test.com/plans");
        lendConfig.setSaveLendTermSnapshot(Indicator.Y);

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        // Mock repay plans response
        RepayQuerGuaranteePlansGwResponse plansResponse = new RepayQuerGuaranteePlansGwResponse();
        plansResponse.setStatus(ChannelGwStatus.SUCCESS);
        RepayQuerGuaranteePlansGwResponse.LoanInfo loanInfo = new RepayQuerGuaranteePlansGwResponse.LoanInfo();
        loanInfo.setOrderStartDate(LocalDate.now());
        loanInfo.setOrderEndDate(LocalDate.now().plusMonths(12));
        loanInfo.setStagePlanList(createMockStagePlans());
        plansResponse.setLoanList(Collections.singletonList(loanInfo));

        LeLendConfirmResultBO confirmResult = new LeLendConfirmResultBO();
        confirmResult.setRespCode(200);
        confirmResult.setOrderNo("ORDER001");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), anyString()))
                .thenReturn(lendRecord);
        when(channelConfigService.getLendConfig(anyString())).thenReturn(lendConfig);
        when(channelConfigService.getChannelConfig(anyString())).thenReturn(channelConfig);
        when(channelGwService.sendMsg(anyString(), anyString(), any(RepayQuerGuaranteePlansBO.class), eq(RepayQuerGuaranteePlansGwResponse.class)))
                .thenReturn(plansResponse);
        when(lendTermSnapshotRepository.findByChannelOrderNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(lendDelegator.lendLoanedNotify(any(LendLoanedNotifyBO.class)))
                .thenReturn(confirmResult);

        // Act
        boolean result = lendTradeengineService.lendLoanedNotify(notifyBO);

        // Assert
        assertTrue(result);
        verify(channelGwService, times(1)).sendMsg(anyString(), anyString(), any(RepayQuerGuaranteePlansBO.class), eq(RepayQuerGuaranteePlansGwResponse.class));
        verify(lendTermSnapshotRepository, times(1)).batchSave(anyList());
        verify(lendDelegator, times(1)).lendLoanedNotify(any());
        verify(lendRecordService, times(1)).updateLendRecord(anyString(), anyString(), any());
    }

    /**
     * 测试：lendLoanedNotify - 通知失败返回false
     */
    @Test
    void testLendLoanedNotify_NotifyFailed() {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setLendTime(LocalDateTime.now());
        LendRecord lendRecord = createMockLendRecord();

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.N);

        LeLendConfirmResultBO confirmResult = new LeLendConfirmResultBO();
        confirmResult.setRespCode(500);

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), anyString()))
                .thenReturn(lendRecord);
        when(channelConfigService.getLendConfig(anyString())).thenReturn(lendConfig);
        when(lendDelegator.lendLoanedNotify(any(LendLoanedNotifyBO.class)))
                .thenReturn(confirmResult);

        // Act
        boolean result = lendTradeengineService.lendLoanedNotify(notifyBO);

        // Assert
        assertFalse(result);
        verify(lendDelegator, times(1)).lendLoanedNotify(any());
        verify(lendRecordService, never()).updateLendRecord(anyString(), anyString(), any());
    }

    /**
     * 测试：saveLendTermSnapshot - 配置未开启不保存
     */
    @Test
    void testSaveLendTermSnapshot_ConfigDisabled() throws Exception {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setStagePlanList(createMockLendStagePlans());

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.N);

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(channelConfigService.getChannelConfig(anyString())).thenReturn(channelConfig);

        // Act - Using reflection to call private method
        Method method = LendTradeengineService.class.getDeclaredMethod("saveLendTermSnapshot", LendLoanedNotifyBO.class);
        method.setAccessible(true);
        method.invoke(lendTradeengineService, notifyBO);

        // Assert
        verify(lendTermSnapshotRepository, never()).findByChannelOrderNo(anyString(), anyString());
        verify(lendTermSnapshotRepository, never()).batchSave(anyList());
    }

    /**
     * 测试：saveLendTermSnapshot - 分期计划为空不保存
     */
    @Test
    void testSaveLendTermSnapshot_EmptyStagePlan() throws Exception {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setStagePlanList(Collections.emptyList());

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.Y);

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(channelConfigService.getChannelConfig(anyString())).thenReturn(channelConfig);

        // Act - Using reflection to call private method
        Method method = LendTradeengineService.class.getDeclaredMethod("saveLendTermSnapshot", LendLoanedNotifyBO.class);
        method.setAccessible(true);
        method.invoke(lendTradeengineService, notifyBO);

        // Assert
        verify(lendTermSnapshotRepository, never()).findByChannelOrderNo(anyString(), anyString());
        verify(lendTermSnapshotRepository, never()).batchSave(anyList());
    }

    /**
     * 测试：saveLendTermSnapshot - 快照已存在不保存
     */
    @Test
    void testSaveLendTermSnapshot_AlreadyExists() throws Exception {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setStagePlanList(createMockLendStagePlans());

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.Y);

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        List<LendTermSnapshot> existingSnapshots = Arrays.asList(new LendTermSnapshot());

        when(channelConfigService.getChannelConfig(anyString())).thenReturn(channelConfig);
        when(lendTermSnapshotRepository.findByChannelOrderNo(anyString(), anyString()))
                .thenReturn(existingSnapshots);

        // Act - Using reflection to call private method
        Method method = LendTradeengineService.class.getDeclaredMethod("saveLendTermSnapshot", LendLoanedNotifyBO.class);
        method.setAccessible(true);
        method.invoke(lendTradeengineService, notifyBO);

        // Assert
        verify(lendTermSnapshotRepository, times(1)).findByChannelOrderNo(anyString(), anyString());
        verify(lendTermSnapshotRepository, never()).batchSave(anyList());
    }

    /**
     * 测试：saveLendTermSnapshot - 成功保存快照
     */
    @Test
    void testSaveLendTermSnapshot_Success() throws Exception {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setStagePlanList(createMockLendStagePlans());

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.Y);

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(channelConfigService.getChannelConfig(anyString())).thenReturn(channelConfig);
        when(lendTermSnapshotRepository.findByChannelOrderNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        doNothing().when(lendTermSnapshotRepository).batchSave(anyList());

        // Act - Using reflection to call private method
        Method method = LendTradeengineService.class.getDeclaredMethod("saveLendTermSnapshot", LendLoanedNotifyBO.class);
        method.setAccessible(true);
        method.invoke(lendTradeengineService, notifyBO);

        // Assert
        verify(lendTermSnapshotRepository, times(1)).findByChannelOrderNo(anyString(), anyString());
        verify(lendTermSnapshotRepository, times(1)).batchSave(anyList());
    }

    /**
     * 测试：saveLendTermSnapshot - 保存失败抛出异常
     */
    @Test
    void testSaveLendTermSnapshot_SaveFailed() throws Exception {
        // Arrange
        LendLoanedNotifyBO notifyBO = createMockLendLoanedNotifyBO();
        notifyBO.setStagePlanList(createMockLendStagePlans());

        LendConfig lendConfig = new LendConfig();
        lendConfig.setSaveLendTermSnapshot(Indicator.Y);

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(channelConfigService.getChannelConfig(anyString())).thenReturn(channelConfig);
        when(lendTermSnapshotRepository.findByChannelOrderNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        doThrow(new RuntimeException("保存失败")).when(lendTermSnapshotRepository).batchSave(anyList());

        // Act & Assert
        Method method = LendTradeengineService.class.getDeclaredMethod("saveLendTermSnapshot", LendLoanedNotifyBO.class);
        method.setAccessible(true);

        assertThrows(Exception.class, () -> method.invoke(lendTradeengineService, notifyBO));
    }

    // ==================== Helper Methods ====================

    private LendSubmitBO createMockLendSubmitBO() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setChannel("CHANNEL1");
        lendSubmitBO.setLendSerial("LEND001");
        lendSubmitBO.setChannelLendSerial("CH_LEND001");
        lendSubmitBO.setChannelLoanId("LOAN001");
        lendSubmitBO.setUid("UID001");
        lendSubmitBO.setAmount(100000);
        lendSubmitBO.setStage(12);
        lendSubmitBO.setLendLoanPlanPulled(Indicator.N);
        lendSubmitBO.setExtendInfo(new LendExtendInfo());
        return lendSubmitBO;
    }

    private LendRecord createMockLendRecord() {
        LendRecord lendRecord = new LendRecord();
        lendRecord.setId(1L);
        lendRecord.setChannel("CHANNEL1");
        lendRecord.setLendSerial("LEND001");
        lendRecord.setChannelLendSerial("CH_LEND001");
        lendRecord.setChannelLoanId("LOAN001");
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setUid("UID001");
        lendRecord.setCuid("CUID001");
        lendRecord.setAuditStatus(AuditStatus.audited);
        lendRecord.setLoanStatus(LendStatus.SUCCESS);

        LendSubmitBO lendSubmitBO = createMockLendSubmitBO();
        lendRecord.setLendInfo(JSON.toJSONString(lendSubmitBO));

        return lendRecord;
    }

    private LendLoanedNotifyBO createMockLendLoanedNotifyBO() {
        LendLoanedNotifyBO notifyBO = new LendLoanedNotifyBO();
        notifyBO.setLoanStatus(TeLendStatus.LEND_SUCCESS.name());
        notifyBO.setChannel("CHANNEL1");
        notifyBO.setChannelLendSerial("CH_LEND001");
        notifyBO.setChannelLoanId("LOAN001");
        notifyBO.setLendSerial("LEND001");
        return notifyBO;
    }

    private List<RepayQuerGuaranteePlansGwResponse.StagePlan> createMockStagePlans() {
        List<RepayQuerGuaranteePlansGwResponse.StagePlan> plans = Arrays.asList(
                createStagePlan(1),
                createStagePlan(2),
                createStagePlan(3)
        );
        return plans;
    }

    private RepayQuerGuaranteePlansGwResponse.StagePlan createStagePlan(int stageNo) {
        RepayQuerGuaranteePlansGwResponse.StagePlan plan = new RepayQuerGuaranteePlansGwResponse.StagePlan();
        plan.setStageNo(stageNo);
        plan.setRepaymentDate(LocalDate.now().plusMonths(stageNo));
        plan.setPrincipal(10000);
        plan.setInterest(500);
        plan.setGuaranteeFee(100);
        plan.setPen(0);
        plan.setPreFee(0);
        return plan;
    }

    private List<LendLoanedNotifyBO.StagePlan> createMockLendStagePlans() {
        List<LendLoanedNotifyBO.StagePlan> plans = Arrays.asList(
                createLendStagePlan(1),
                createLendStagePlan(2),
                createLendStagePlan(3)
        );
        return plans;
    }

    private LendLoanedNotifyBO.StagePlan createLendStagePlan(int stageNo) {
        LendLoanedNotifyBO.StagePlan plan = new LendLoanedNotifyBO.StagePlan();
        plan.setStageNo(stageNo);
        plan.setRepaymentDate(LocalDate.now().plusMonths(stageNo));
        plan.setPrincipal(10000);
        plan.setInterest(500);
        plan.setGuaranteeFee(100);
        plan.setPen(0);
        plan.setPreFee(0);
        return plan;
    }
}