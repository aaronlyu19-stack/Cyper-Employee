package cn.caijiajia.channelcore.components.api;

import cn.caijiajia.channelcore.components.common.LogMonitorService;
import cn.caijiajia.channelcore.components.config.Configs;
import cn.caijiajia.channelcore.components.constants.LogMonitorKey;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.channelcore.components.domain.loan.LoanLogBO;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.domain.loan.TermExtLogBO;
import cn.caijiajia.channelcore.components.domain.loan.TermLogBO;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.lend.LendIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendParamEnhanceService;
import cn.caijiajia.channelcore.components.service.loan.LoanDbService;
import cn.caijiajia.channelcore.components.service.loan.LoanIntegrationService;
import cn.caijiajia.channelcore.components.service.user.UserDbService;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * LoanApiService 单元测试
 *
 * @author wangtaotao
 * @date 2025/01/07
 */
class LoanApiServiceTest {

    // 测试常量
    private static final String TEST_CHANNEL = "testChannel";
    private static final String TEST_OPEN_ID = "openId123";
    private static final String TEST_UID = "testUid";
    private static final String TEST_BANK = "testBank";
    private static final String TEST_ASSET_ID = "testAssetId";

    private LoanApiService loanApiService;
    private LoanDbService loanDbService;
    private UserDbService userDbService;
    private LendDbService lendDbService;
    private LendIntegrationService lendIntegrationService;
    private LoanIntegrationService loanIntegrationService;
    private LendParamEnhanceService lendParamEnhanceService;
    private Configs configs;
    private LogMonitorService logMonitorService;

    @BeforeEach
    void setUp() {
        // 创建 Mock 对象
        loanDbService = mock(LoanDbService.class);
        userDbService = mock(UserDbService.class);
        lendDbService = mock(LendDbService.class);
        lendIntegrationService = mock(LendIntegrationService.class);
        loanIntegrationService = mock(LoanIntegrationService.class);
        lendParamEnhanceService = mock(LendParamEnhanceService.class);
        configs = mock(Configs.class);
        logMonitorService = mock(LogMonitorService.class);

        // 创建被测试对象并注入依赖
        loanApiService = new LoanApiService();
        try {
            injectField("loanDbService", loanDbService);
            injectField("userDbService", userDbService);
            injectField("lendDbService", lendDbService);
            injectField("lendIntegrationService", lendIntegrationService);
            injectField("loanIntegrationService", loanIntegrationService);
            injectField("lendParamEnhanceService", lendParamEnhanceService);
            injectField("configs", configs);
            injectField("logMonitorService", logMonitorService);
        } catch (Exception e) {
            fail("依赖注入失败: " + e.getMessage());
        }
    }

    /**
     * 辅助方法：使用反射注入字段
     */
    private void injectField(String fieldName, Object value) throws Exception {
        final Field field = LoanApiService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(loanApiService, value);
    }

    /**
     * TC01: 幂等性场景 - 已成功处理的请求，直接返回历史结果
     */
    @Test
    void testSyncLoan_ExistingSuccessRecord_ShouldReturnHistoricalResult() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ001";

        LoanSyncBO input = new LoanSyncBO();
        input.setChannel(channel);
        input.setRequestSerial(requestSerial);

        LoanSyncRecord existingRecord = new LoanSyncRecord();
        existingRecord.setSyncStatus(LoanSyncStatus.SUCCESS.name());
        existingRecord.setCode(null);
        existingRecord.setMsg("同步成功");
        existingRecord.setUid("testUid");
        existingRecord.setOrderNo("ORDER001");

        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel))
                .thenReturn(existingRecord);

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(LoanSyncStatus.SUCCESS, result.getLoanSyncStatus());
        assertEquals("同步成功", result.getMsg());
        assertEquals("testUid", result.getUid());
        assertEquals("ORDER001", result.getOrderNo());

        // 验证只查询了历史记录，没有执行其他操作
        verify(loanDbService, times(1)).getByRequestSerialAndChannel(requestSerial, channel);
        verify(loanIntegrationService, never()).syncLoan(any());
        verify(loanDbService, never()).saveLoanSyncRecord(any());
    }

    /**
     * TC02: 幂等性场景 - 已失败的请求，直接返回历史结果
     */
    @Test
    void testSyncLoan_ExistingFailRecord_ShouldReturnHistoricalResult() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ002";

        LoanSyncBO input = new LoanSyncBO();
        input.setChannel(channel);
        input.setRequestSerial(requestSerial);

        LoanSyncRecord existingRecord = new LoanSyncRecord();
        existingRecord.setSyncStatus(LoanSyncStatus.FAIL.name());
        existingRecord.setCode(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name());
        existingRecord.setMsg("同步失败");
        existingRecord.setUid("testUid");
        existingRecord.setOrderNo("ORDER002");

        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel))
                .thenReturn(existingRecord);

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(LoanSyncStatus.FAIL, result.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR, result.getErrorEnum());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), result.getCode());
        assertEquals("同步失败", result.getMsg());
        assertEquals("testUid", result.getUid());
        assertEquals("ORDER002", result.getOrderNo());

        // 验证只查询了历史记录，没有执行其他操作
        verify(loanDbService, times(1)).getByRequestSerialAndChannel(requestSerial, channel);
        verify(loanIntegrationService, never()).syncLoan(any());
    }

    /**
     * TC03: 首次同步 - 成功场景
     */
    @Test
    void testSyncLoan_FirstTimeSync_Success() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ003";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_001";
        String uid = "testUid";
        String orderNo = "ORDER003";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, openId, channelOrderNo);

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: 资金包映射 - 不做任何操作
        doNothing().when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());

        // Mock: 同步成功
        doNothing().when(loanIntegrationService).syncLoan(any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertEquals(orderNo, result.getOrderNo());

        // 验证调用顺序和次数
        verify(loanDbService, times(1)).getByRequestSerialAndChannel(requestSerial, channel);
        verify(userDbService, times(1)).queryUserInfo(channel, openId, null);
        verify(lendDbService, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
        verify(loanIntegrationService, times(1)).syncLoan(any());
        verify(loanDbService, times(1)).saveLoanSyncRecord(any());
    }

    /**
     * TC04: 首次同步 - 业务异常场景 (CjjServerException)
     */
    @Test
    void testSyncLoan_FirstTimeSync_BusinessException() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ004";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_002";
        String uid = "testUid";
        String orderNo = "ORDER004";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, openId, channelOrderNo);

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: 资金包映射
        doNothing().when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());

        // Mock: 同步时抛出业务异常
        String errorMsg = "业务异常: 账户余额不足";
        doThrow(new CjjServerException(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.getInnerCode(), errorMsg))
                .when(loanIntegrationService).syncLoan(any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(LoanSyncStatus.FAIL, result.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), result.getCode());
        assertEquals(errorMsg, result.getMsg());

        // 验证保存了失败记录
        ArgumentCaptor<LoanSyncBO> captor = ArgumentCaptor.forClass(LoanSyncBO.class);
        verify(loanDbService, times(1)).saveLoanSyncRecord(captor.capture());

        LoanSyncBO savedBO = captor.getValue();
        assertEquals(LoanSyncStatus.FAIL, savedBO.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), savedBO.getCode());
    }

    /**
     * TC05: 首次同步 - 系统异常场景 (RuntimeException)
     */
    @Test
    void testSyncLoan_FirstTimeSync_SystemException() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ005";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_003";
        String uid = "testUid";
        String orderNo = "ORDER005";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, openId, channelOrderNo);

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: 资金包映射
        doNothing().when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());

        // Mock: 同步时抛出系统异常
        doThrow(new RuntimeException("数据库连接超时"))
                .when(loanIntegrationService).syncLoan(any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(LoanSyncStatus.FAIL, result.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), result.getCode());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.getMsg(), result.getMsg());

        // 验证保存了失败记录
        verify(loanDbService, times(1)).saveLoanSyncRecord(any());
    }

    /**
     * TC06: 放款入账场景 - 需要补充放款卡信息
     */
    @Test
    void testSyncLoan_LendIncomeScenario_ShouldEnrichLendCardInfo() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ006";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_004";
        String uid = "testUid";
        String orderNo = "ORDER006";
        String lendSerial = "LEND_SERIAL_001";
        String lendCardId = "CARD_123456";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, openId, channelOrderNo);
        input.setLendIncome(Indicator.Y);  // 设置为放款入账场景

        LoanLogBO loanLog = new LoanLogBO();
        input.setLoanLog(loanLog);

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        lendOrder.setSerial(lendSerial);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: 放款查询结果
        LendApplyResp lendApplyResp = new LendApplyResp();
        lendApplyResp.setLendCardId(lendCardId);
        when(lendIntegrationService.getApplyResultStatus(any(LendApplyInfoBo.class))).thenReturn(lendApplyResp);

        // Mock: 资金包映射
        doNothing().when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());

        // Mock: 同步成功
        doNothing().when(loanIntegrationService).syncLoan(any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(lendSerial, result.getLendSerial());
        assertNotNull(result.getLoanLog());
        assertEquals(lendCardId, result.getLoanLog().getBankCardId());

        // 验证调用了放款查询
        verify(lendIntegrationService, times(1)).getApplyResultStatus(any(LendApplyInfoBo.class));
    }

    /**
     * TC07: 测试 uid 和 orderNo 正确设置到各个子对象中
     */
    @Test
    void testSyncLoan_ShouldSetUidAndOrderNoToSubObjects() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ007";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_005";
        String uid = "testUid";
        String orderNo = "ORDER007";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, openId, channelOrderNo);

        // 添加子对象
        LoanLogBO loanLog = new LoanLogBO();
        input.setLoanLog(loanLog);

        TermLogBO termLog1 = new TermLogBO();
        TermLogBO termLog2 = new TermLogBO();
        input.setTermLogs(Arrays.asList(termLog1, termLog2));

        TermExtLogBO termExtLog1 = new TermExtLogBO();
        input.setTermExtLogs(Arrays.asList(termExtLog1));

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: 资金包映射
        doNothing().when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());

        // Mock: 同步成功
        doNothing().when(loanIntegrationService).syncLoan(any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertEquals(orderNo, result.getOrderNo());

        // 验证 loanLog 的 uid 和 orderNo
        assertEquals(uid, result.getLoanLog().getUid());
        assertEquals(orderNo, result.getLoanLog().getOrderNo());

        // 验证 termLogs 的 uid 和 orderNo
        result.getTermLogs().forEach(log -> {
            assertEquals(uid, log.getUid());
            assertEquals(orderNo, log.getOrderNo());
        });

        // 验证 termExtLogs 的 uid 和 orderNo
        result.getTermExtLogs().forEach(log -> {
            assertEquals(uid, log.getUid());
            assertEquals(orderNo, log.getOrderNo());
        });
    }

    /**
     * TC08: loanLog 为 null 时，应该跳过资金包映射并记录警告日志
     */
    @Test
    void testSyncLoan_LoanLogIsNull_ShouldSkipEnrichBankAndAssetInfo() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ008";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_006";
        String uid = "testUid";
        String orderNo = "ORDER008";

        LoanSyncBO input = new LoanSyncBO();
        input.setChannel(channel);
        input.setRequestSerial(requestSerial);
        input.setOpenId(openId);
        input.setChannelOrderNo(channelOrderNo);
        input.setLendIncome(Indicator.N);
        input.setLoanLog(null);  // 明确设置为 null

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: 同步成功
        doNothing().when(loanIntegrationService).syncLoan(any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertEquals(orderNo, result.getOrderNo());

        // 验证资金包映射方法未被调用
        verify(lendParamEnhanceService, never()).enhanceBankAndAssetId(any(), any(), any(), any(), any());
    }

    /**
     * TC09: enhanceBankAndAssetId 抛出异常时，整个同步应该失败并记录
     */
    @Test
    void testSyncLoan_EnhanceBankAndAssetIdThrowsException_ShouldFailSync() {
        // Arrange
        String channel = "testChannel";
        String requestSerial = "REQ009";
        String openId = "openId123";
        String channelOrderNo = "CHN_ORDER_007";
        String uid = "testUid";
        String orderNo = "ORDER009";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, openId, channelOrderNo);

        // Mock: 无历史记录
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        // Mock: 用户信息查询
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        when(userDbService.queryUserInfo(channel, openId, null)).thenReturn(userInfo);

        // Mock: 订单信息查询
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        // Mock: enhanceBankAndAssetId 抛出异常
        doThrow(new RuntimeException("资金包映射服务异常"))
                .when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());

        // Mock: 保存记录
        doNothing().when(loanDbService).saveLoanSyncRecord(any());

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(LoanSyncStatus.FAIL, result.getLoanSyncStatus());
        assertEquals(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name(), result.getCode());

        // 验证保存了失败记录
        verify(loanDbService, times(1)).saveLoanSyncRecord(any());

        // 验证没有调用实际的同步服务
        verify(loanIntegrationService, never()).syncLoan(any());
    }

    /**
     * TC10: 外部综合费率为 null，应正常通过校验
     */
    @Test
    void testSyncLoan_ExternalRateNull_ShouldPass() {
        // Arrange
        String channel = TEST_CHANNEL;
        String requestSerial = "REQ010";
        String channelOrderNo = "CHN_ORDER_010";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, TEST_OPEN_ID, channelOrderNo);
        input.getLoanLog().setExternalComprehensiveRate(null);

        setupBasicMocks(channel, requestSerial, channelOrderNo);

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        verify(logMonitorService, never()).logMonitor(eq(LogMonitorKey.LOAN_SYNC_EXTERNAL_RATE_EXCEED), anyString());
        verify(loanIntegrationService, times(1)).syncLoan(any());
    }

    /**
     * TC11: 外部综合费率低于阈值，应正常通过校验
     */
    @Test
    void testSyncLoan_ExternalRateBelowLimit_ShouldPass() {
        // Arrange
        String channel = TEST_CHANNEL;
        String requestSerial = "REQ011";
        String channelOrderNo = "CHN_ORDER_011";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, TEST_OPEN_ID, channelOrderNo);
        input.getLoanLog().setExternalComprehensiveRate(new BigDecimal("20.00"));

        setupBasicMocks(channel, requestSerial, channelOrderNo);
        when(configs.getExternalComprehensiveRateLimit()).thenReturn(new BigDecimal("23.99"));

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        verify(logMonitorService, never()).logMonitor(eq(LogMonitorKey.LOAN_SYNC_EXTERNAL_RATE_EXCEED), anyString());
        verify(loanIntegrationService, times(1)).syncLoan(any());
    }

    /**
     * TC12: 外部综合费率等于阈值，应正常通过校验
     */
    @Test
    void testSyncLoan_ExternalRateEqualLimit_ShouldPass() {
        // Arrange
        String channel = TEST_CHANNEL;
        String requestSerial = "REQ012";
        String channelOrderNo = "CHN_ORDER_012";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, TEST_OPEN_ID, channelOrderNo);
        input.getLoanLog().setExternalComprehensiveRate(new BigDecimal("23.99"));

        setupBasicMocks(channel, requestSerial, channelOrderNo);
        when(configs.getExternalComprehensiveRateLimit()).thenReturn(new BigDecimal("23.99"));

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        verify(logMonitorService, never()).logMonitor(eq(LogMonitorKey.LOAN_SYNC_EXTERNAL_RATE_EXCEED), anyString());
        verify(loanIntegrationService, times(1)).syncLoan(any());
    }

    /**
     * TC13: 外部综合费率超过阈值，应触发 logmonitor 并同步失败
     */
    @Test
    void testSyncLoan_ExternalRateExceedLimit_ShouldFail() {
        // Arrange
        String channel = TEST_CHANNEL;
        String requestSerial = "REQ013";
        String channelOrderNo = "CHN_ORDER_013";

        LoanSyncBO input = createBasicLoanSyncBO(channel, requestSerial, TEST_OPEN_ID, channelOrderNo);
        input.getLoanLog().setExternalComprehensiveRate(new BigDecimal("24.00"));

        setupBasicMocks(channel, requestSerial, channelOrderNo);
        when(configs.getExternalComprehensiveRateLimit()).thenReturn(new BigDecimal("23.99"));

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        assertEquals(LoanSyncStatus.FAIL, result.getLoanSyncStatus());

        // 验证触发了 logMonitor
        verify(logMonitorService, times(1)).logMonitor(
                eq(LogMonitorKey.LOAN_SYNC_EXTERNAL_RATE_EXCEED), anyString());

        // 验证未执行实际同步
        verify(loanIntegrationService, never()).syncLoan(any());

        // 验证保存了失败记录
        verify(loanDbService, times(1)).saveLoanSyncRecord(any());
    }

    /**
     * TC14: loanLog 为 null 时，应跳过费率校验并正常通过
     */
    @Test
    void testSyncLoan_LoanLogNull_ShouldPassRateCheck() {
        // Arrange
        String channel = TEST_CHANNEL;
        String requestSerial = "REQ014";
        String channelOrderNo = "CHN_ORDER_014";

        LoanSyncBO input = new LoanSyncBO();
        input.setChannel(channel);
        input.setRequestSerial(requestSerial);
        input.setOpenId(TEST_OPEN_ID);
        input.setChannelOrderNo(channelOrderNo);
        input.setLendIncome(Indicator.N);
        input.setLoanLog(null);

        setupBasicMocks(channel, requestSerial, channelOrderNo);

        // Act
        LoanSyncBO result = loanApiService.syncLoan(input);

        // Assert
        assertNotNull(result);
        verify(logMonitorService, never()).logMonitor(eq(LogMonitorKey.LOAN_SYNC_EXTERNAL_RATE_EXCEED), anyString());
        verify(loanIntegrationService, times(1)).syncLoan(any());
    }

    /**
     * 设置基础的 mock 行为（用户查询、订单查询、资金包映射、同步、保存）
     */
    private void setupBasicMocks(String channel, String requestSerial, String channelOrderNo) {
        when(loanDbService.getByRequestSerialAndChannel(requestSerial, channel)).thenReturn(null);

        UserInfo userInfo = new UserInfo();
        userInfo.setUid(TEST_UID);
        when(userDbService.queryUserInfo(channel, TEST_OPEN_ID, null)).thenReturn(userInfo);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("ORDER_" + requestSerial);
        when(lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo)).thenReturn(lendOrder);

        doNothing().when(lendParamEnhanceService).enhanceBankAndAssetId(any(), any(), any(), any(), any());
        doNothing().when(loanIntegrationService).syncLoan(any());
        doNothing().when(loanDbService).saveLoanSyncRecord(any());
    }

    /**
     * 创建基础的 LoanSyncBO 对象
     */
    private LoanSyncBO createBasicLoanSyncBO(String channel, String requestSerial, String openId, String channelOrderNo) {
        LoanSyncBO bo = new LoanSyncBO();
        bo.setChannel(channel);
        bo.setRequestSerial(requestSerial);
        bo.setOpenId(openId);
        bo.setChannelOrderNo(channelOrderNo);
        bo.setLendIncome(Indicator.N);  // 默认非放款入账场景

        // 添加 loanLog 以便测试资金包映射
        LoanLogBO loanLog = new LoanLogBO();
        loanLog.setBank("testBank");
        loanLog.setAssetId("testAssetId");
        bo.setLoanLog(loanLog);

        return bo;
    }
}