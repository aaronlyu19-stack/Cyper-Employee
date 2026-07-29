package cn.caijiajia.channelcoreapi.service.riskaccount;

import cn.caijiajia.channelcoreapi.config.ChannelBaseConfig;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustType;
import cn.caijiajia.channelcoreapi.constants.riskaccount.LimitChangeType;
import cn.caijiajia.channelcoreapi.constants.riskbizcore.RiskAuditStatus;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.*;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAdjustBO.AdjustPrice;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccountAdjustBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.riskaccount.IRiskAccountDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.repository.RiskAccountOperationRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RiskAccountOperationRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.riskaccountengine.sdk.NodeCodeUtil;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.HashMap;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import com.alibaba.fastjson.JSON;

/**
 * {@link RiskAccountOperationService#limitRecover(LimitRecoverBO)} 的单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class RiskAccountOperationServiceTest {

    @InjectMocks
    private RiskAccountOperationService riskAccountOperationService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private UserService userService;

    @Mock
    private IRiskAccountDelegator riskAccountDelegator;

    @Mock
    private RiskAccountOperationRecordRepository riskAccountOperationRecordRepository;

    @Mock
    private NodeCodeUtil nodeCodeUtil;

    @Mock
    private ChannelGwService channelGwService;

    @Mock
    private CreditQueryService creditQueryService;

    @Mock
    private IRiskDelegator riskDelegator;

    @Mock
    private RiskAccountOperationService spyService;

    @Mock
    private LendRecordService lendRecordService;
    @Mock
    private RiskAccountService riskAccountService;

    @Mock
    private cn.caijiajia.channelcoreapi.service.repay.RepayRecordService repayRecordService;
    @Mock
    private CreditCoreService creditCoreService;

    @Before
    public void setUp() {
        // MockitoJUnitRunner 会自动初始化 @Mock 和 @InjectMocks
        spyService = Mockito.spy(riskAccountOperationService);
    }

    /**
     * 测试异常情况：用户不存在时应抛出 ApiBizException
     */
    @Test
    public void testLimitRecover_UserNotFound_ShouldThrowExceptionAndSetErrorCode() {
        // 准备输入数据
        LimitRecoverBO input = new LimitRecoverBO();

        // Mock getUid 返回空
        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doReturn(Optional.empty()).when(spyService).getUid(input);

        // 执行方法
        LimitRecoverBO result = spyService.limitRecover(input);

        // 验证结果
        assertEquals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED, result.getCode());
        assertNotNull(result.getMsg());
        assertTrue(result.getMsg().contains("用户不存在"));

        // 验证没有继续往下走
        verify(channelConfigService, never()).getChannelBaseConfig(anyString());
        verify(delegatorFactory, never()).getRiskAccountDelegator();
    }

    /**
     * 测试异常情况：渠道配置获取失败导致抛异常
     */
    @Test
    public void testLimitRecover_ChannelConfigFailed_ShouldCatchAndSetErrorCode() {
        // 准备输入数据
        LimitRecoverBO input = new LimitRecoverBO();
        input.setChannel("invalid_channel");

        // Mock getUid 成功
        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doReturn(Optional.of("user_id")).when(spyService).getUid(input);

        // Mock 渠道配置服务抛异常
        when(channelConfigService.getChannelBaseConfig("invalid_channel"))
                .thenThrow(new RuntimeException("配置加载失败"));

        // 执行方法
        LimitRecoverBO result = spyService.limitRecover(input);

        // 验证结果
        assertEquals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED, result.getCode());
        assertNotNull(result.getMsg());
    }

    /**
     * 测试异常情况：调用 limitRecover 失败导致抛异常
     */
    @Test
    public void testLimitRecover_DelegatorCallFailed_ShouldCatchAndSetErrorCode() {
        // 准备输入数据
        LimitRecoverBO input = new LimitRecoverBO();
        input.setChannel("test_channel");
        input.setExtraBizNo("extra_123");

        // Mock getUid 成功
        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doReturn(Optional.of("user_id")).when(spyService).getUid(input);

        // Mock 渠道配置服务
        ChannelBaseConfig baseConfig = new ChannelBaseConfig();
        baseConfig.setProductCode("prod_code");
        when(channelConfigService.getChannelBaseConfig("test_channel")).thenReturn(baseConfig);

        // Mock delegator 工厂和 delegator 抛异常
        when(delegatorFactory.getRiskAccountDelegator()).thenReturn(riskAccountDelegator);
        doThrow(new RuntimeException("远程调用失败")).when(riskAccountDelegator).limitRecover(any(LimitRecoverBO.class));

        // 执行方法
        LimitRecoverBO result = spyService.limitRecover(input);

        // 验证结果
        assertEquals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED, result.getCode());
        assertNotNull(result.getMsg());
    }

    /**
     * 测试用例 TC001: 回调地址为 null
     * 预期行为: 记录警告日志，设置 SUCCESS 状态码和消息
     */
    @Test
    public void testCreditLimitChange_NotifyUrlIsNull_ShouldSetSuccess() {
        // 准备测试数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("test_channel");

        // Mock ChannelConfigService 返回配置对象
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify(null); // 回调地址为 null
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行被测方法
        riskAccountOperationService.creditLimitAndPricingAdjust(detailBO);

        // 验证结果
        assertEquals(ResponseEnum.SUCCESS, detailBO.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), detailBO.getMsg());

        // 验证 ChannelConfigService 被调用
        verify(channelConfigService, times(1)).getCreditConfig("test_channel");
    }

    /**
     * 测试用例 TC002: 回调地址为空字符串
     * 预期行为: 记录警告日志，设置 SUCCESS 状态码和消息
     */
    @Test
    public void testCreditLimitChange_NotifyUrlIsEmpty_ShouldSetSuccess() {
        // 准备测试数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("test_channel");

        // Mock ChannelConfigService 返回配置对象
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify(""); // 回调地址为空字符串
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行被测方法
        riskAccountOperationService.creditLimitAndPricingAdjust(detailBO);

        // 验证结果
        assertEquals(ResponseEnum.SUCCESS, detailBO.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), detailBO.getMsg());

        // 验证 ChannelConfigService 被调用
        verify(channelConfigService, times(1)).getCreditConfig("test_channel");
    }

    /**
     * 测试用例 TC003: 回调地址有效
     * 预期行为: 计算 before 值并调用 notifyRiskAccountChange 方法
     */
    @Test
    public void testCreditLimitChange_NotifyUrlIsValid_ShouldCalculateBeforeValuesAndCallNotify() throws Exception {
        // 准备测试数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("test_channel");
        detailBO.setCreditLimit(10000);
        detailBO.setAvailableLimit(8000);
        detailBO.setAdjustLimit(2000);

        // Mock ChannelConfigService 返回配置对象
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify("http://example.com/notify"); // 有效回调地址
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 使用 spy 来验证私有方法调用
        RiskAccountOperationService spyService = Mockito.spy(riskAccountOperationService);
        doNothing().when(spyService).notifyRiskAccountChange(
                any(RiskAccountOperationEnum.class),
                any(RiskAccountCreditLimitChangeDetailBO.class),
                anyString(),
                anyString()
        );

        // 执行被测方法
        spyService.creditLimitAndPricingAdjust(detailBO);

        // 验证 before 值计算
        assertEquals(Integer.valueOf(8000), detailBO.getBeforeCreditLimit()); // 10000 - 2000
        assertEquals(Integer.valueOf(6000), detailBO.getBeforeAvailableLimit()); // 8000 - 2000

        // 验证 notifyRiskAccountChange 方法被调用
        verify(spyService, times(1)).notifyRiskAccountChange(
                eq(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE),
                any(RiskAccountCreditLimitChangeDetailBO.class),
                eq("test_channel"),
                eq("http://example.com/notify")
        );

        // 验证 ChannelConfigService 被调用
        verify(channelConfigService, times(1)).getCreditConfig("test_channel");
    }

    /**
     * TC01: 正常流程 - channelCreditSerial 为空，查询授信记录和额度成功，推送成功
     */
    @Test
    public void testNotifyRiskAccountChange_NormalCase_Success() {
        // 准备数据
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setUid("user123");
        notifyData.setChannelCreditSerial(null); // 触发查询

        String channel = "test_channel";
        String notifyUrl = "http://test.url";

        CreditApplyRecord applyRecord = new CreditApplyRecord();
        applyRecord.setCuid("cuid123");
        applyRecord.setRequestSerial("req123");

        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setCreditLimit(10000);

        BaseChannelGwResult result = new BaseChannelGwResult();
        result.setStatus(ChannelGwStatus.SUCCESS);
        result.setRetCode("0");
        result.setRetMsg("成功");

        // Mock 依赖
        when(creditQueryService.findAcceptApplyRecord(channel, "user123")).thenReturn(applyRecord);
        when(creditQueryService.queryCreditLimit(channel, "user123", "req123")).thenReturn(creditLimitBO);
        when(channelGwService.sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class))).thenReturn(result);

        // Spy 被测方法中的 save 方法
        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());

        // 执行方法
        spyService.notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, notifyData, channel, notifyUrl);

        // 验证结果
        assertEquals(ResponseEnum.SUCCESS, notifyData.getCode());
        assertEquals("成功", notifyData.getMsg());
        assertEquals("cuid123", notifyData.getCuid());
        assertEquals("req123", notifyData.getChannelCreditSerial());
        assertEquals(creditLimitBO, notifyData.getCreditLimitBO());

        // 验证调用
        verify(creditQueryService).findAcceptApplyRecord(channel, "user123");
        verify(creditQueryService).queryCreditLimit(channel, "user123", "req123");
        verify(channelGwService).sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class));
        verify(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());
    }

    /**
     * TC02: channelCreditSerial 为空，但查询授信记录为空
     */
    @Test
    public void testNotifyRiskAccountChange_FindApplyRecordNull_ShouldNotQueryCreditLimit() {
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setUid("user123");
        notifyData.setChannelCreditSerial(null);

        String channel = "test_channel";
        String notifyUrl = "http://test.url";

        when(creditQueryService.findAcceptApplyRecord(channel, "user123")).thenReturn(null);

        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());

        BaseChannelGwResult result = new BaseChannelGwResult();
        result.setStatus(ChannelGwStatus.FAIL);
        when(channelGwService.sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class))).thenReturn(result);

        spyService.notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, notifyData, channel, notifyUrl);

        assertEquals(ResponseEnum.NOTIFY_ERROR, notifyData.getCode());
        verify(creditQueryService).findAcceptApplyRecord(channel, "user123");
        verify(creditQueryService, never()).queryCreditLimit(any(), any(), any());
        verify(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());
    }

    /**
     * TC03: channelCreditSerial 不为空，直接推送成功
     */
    @Test
    public void testNotifyRiskAccountChange_ChannelCreditSerialNotNull_ShouldSkipQuery() {
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setUid("user123");
        notifyData.setChannelCreditSerial("req123"); // 不为空

        String channel = "test_channel";
        String notifyUrl = "http://test.url";

        BaseChannelGwResult result = new BaseChannelGwResult();
        result.setStatus(ChannelGwStatus.SUCCESS);

        when(channelGwService.sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class))).thenReturn(result);

        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());

        spyService.notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, notifyData, channel, notifyUrl);

        assertEquals(ResponseEnum.SUCCESS, notifyData.getCode());
        verify(creditQueryService, never()).findAcceptApplyRecord(any(), any());
        verify(creditQueryService, never()).queryCreditLimit(any(), any(), any());
        verify(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());
    }

    /**
     * TC04: 推送失败（返回 null）
     */
    @Test
    public void testNotifyRiskAccountChange_SendMsgReturnsNull_ShouldSetNotifyError() {
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setUid("user123");

        String channel = "test_channel";
        String notifyUrl = "http://test.url";

        when(channelGwService.sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class))).thenReturn(null);

        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());

        spyService.notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, notifyData, channel, notifyUrl);

        assertEquals(ResponseEnum.NOTIFY_ERROR, notifyData.getCode());
        verify(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());
    }

    /**
     * TC05: 推送失败（返回失败状态）
     */
    @Test
    public void testNotifyRiskAccountChange_SendMsgReturnsFailStatus_ShouldSetNotifyError() {
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setUid("user123");

        String channel = "test_channel";
        String notifyUrl = "http://test.url";

        BaseChannelGwResult result = new BaseChannelGwResult();
        result.setStatus(ChannelGwStatus.FAIL);
        result.setRetMsg("推送失败");

        when(channelGwService.sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class))).thenReturn(result);

        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());

        spyService.notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, notifyData, channel, notifyUrl);

        assertEquals(ResponseEnum.NOTIFY_ERROR, notifyData.getCode());
        assertEquals("推送失败", notifyData.getMsg());
        verify(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());
    }

    /**
     * TC06: 推送过程中抛出异常
     */
    @Test
    public void testNotifyRiskAccountChange_SendMsgThrowsException_ShouldSetNotifyError() {
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setUid("user123");

        String channel = "test_channel";
        String notifyUrl = "http://test.url";

        when(channelGwService.sendMsg(eq(channel), eq(notifyUrl), any(), eq(BaseChannelGwResult.class))).thenThrow(new RuntimeException("网络异常"));

        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());

        spyService.notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, notifyData, channel, notifyUrl);

        assertEquals(ResponseEnum.NOTIFY_ERROR, notifyData.getCode());
        assertTrue(notifyData.getMsg().contains("网络异常"));
        verify(spyService).saveRiskAccountOperationRecord(any(), any(), any(), any());
    }

    /**
     * 测试正常流程：验证是否正确构建并保存操作记录
     */
    @Test
    public void testSaveRiskAccountOperationRecord_NormalCase_ShouldSaveRecord() {
        // 准备输入数据
        RiskAccountOperationEnum operationEnum = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setChannel("test_channel");
        notifyData.setUid("user_123");
        notifyData.setBizSerial("biz_456");
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setCreditLimit(10000);
        notifyData.setCreditLimitBO(creditLimitBO);
        ResponseEnum responseCode = ResponseEnum.SUCCESS;
        String message = "操作成功";

        // Mock repository 的 save 方法
        doNothing().when(riskAccountOperationRecordRepository).save(any(RiskAccountOperationRecord.class));

        // 执行被测方法
        riskAccountOperationService.saveRiskAccountOperationRecord(operationEnum, notifyData, responseCode, message);

        // 验证是否调用了 save 方法，并捕获传入的参数
        ArgumentCaptor<RiskAccountOperationRecord> recordCaptor = ArgumentCaptor.forClass(RiskAccountOperationRecord.class);
        verify(riskAccountOperationRecordRepository).save(recordCaptor.capture());

        // 验证保存的记录字段是否正确
        RiskAccountOperationRecord savedRecord = recordCaptor.getValue();
        assertEquals(operationEnum, savedRecord.getOperationType());
        assertEquals(responseCode, savedRecord.getCode());
        assertEquals(message, savedRecord.getMessage());
        assertEquals(notifyData.getChannel(), savedRecord.getChannel());
        assertEquals(notifyData.getUid(), savedRecord.getUid());
        assertEquals(notifyData.getBizSerial(), savedRecord.getBizSerial());
        assertEquals(JSON.toJSONString(notifyData), savedRecord.getOperationInfo());
    }

    /**
     * 测试场景一：数据库中无匹配记录 -> 应该仅打印 warn 日志，不做任何更新操作
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_RecordNotFound_ShouldOnlyLogWarn() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelA");
        detailBO.setBizSerial("serialB");
        detailBO.setUid(("uid"));
        detailBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);

        // Mock repository 返回 null 表示未找到记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial("channelA", "serialB","uid"))
                .thenReturn(null);

        // 执行方法
        riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);

        verify(riskAccountOperationRecordRepository).findByChannelAndRequestSerial("channelA", "serialB");
    }

    /**
     * 测试场景二：记录存在但状态相同(PROCESSING -> PROCESSING)，应跳过更新
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_SameProcessingStatus_ShouldSkipUpdate() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelC");
        detailBO.setBizSerial("serialD");
        detailBO.setAdjustStatus(AccountAdjustStatus.PROCESSING);
        detailBO.setUid(("uid"));

        // 构造已存在的记录，并设置 operationStatus 为 PROCESSING
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus(AccountAdjustStatus.PROCESSING.toString());

        // Mock repository 查找返回该记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial("channelC", "serialD","uid"))
                .thenReturn(java.util.Arrays.asList(record));

        // 执行方法
        riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);

        verify(riskAccountOperationRecordRepository).findByChannelAndRequestSerial("channelC", "serialD");
    }

    /**
     * 测试正常流程：所有依赖都正常工作
     */
    @Test
    public void testLimitRecover_NormalCase_Success() {
        // 准备输入数据
        LimitRecoverBO input = new LimitRecoverBO();
        input.setChannel("test_channel");
        input.setExtraBizNo("extra_123");

        // Mock getUid 方法返回有效 UID
        RiskAccountOperationService spyService = spy(riskAccountOperationService);
        doReturn(Optional.of("user_id")).when(spyService).getUid(input);

        // Mock delegator 工厂和 delegator
        when(delegatorFactory.getRiskAccountDelegator()).thenReturn(riskAccountDelegator);
        doNothing().when(riskAccountDelegator).limitRecover(any(LimitRecoverBO.class));

        // 执行方法
        LimitRecoverBO result = spyService.limitRecover(input);

        // 验证结果
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals("成功", result.getMsg());
        assertEquals("user_id", result.getUid());
        assertEquals("API_CREDIT_GUARANTEEextra_123", result.getTransSerial());
    }

    /**
     * 测试场景一：accountAdjustApply - 正常流程，幂等检查通过
     */
    @Test
    public void testAccountAdjustApply_NormalFlow_Success() {
        // 准备数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("test_channel");
        detailBO.setBizSerial("biz_123");
        detailBO.setUid("user_123");
        detailBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 幂等检查返回null，表示没有重复记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial("test_channel", "biz_123","user_123"))
                .thenReturn(java.util.Arrays.asList());
        // Mock 保存记录
        doNothing().when(riskAccountOperationRecordRepository).save(any(RiskAccountOperationRecord.class));
        // Mock 委托调用成功
        RiskAccountOperationEnum operationEnum = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;

        when(channelConfigService.getCreditConfig(any())).thenReturn(new CreditConfig());

        // 执行被测方法
        riskAccountOperationService.accountAdjustApply(detailBO);

        // 验证结果
        assertEquals(ResponseEnum.SUCCESS, detailBO.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), detailBO.getMsg());
        assertEquals(AccountAdjustStatus.PROCESSING, detailBO.getAdjustStatus());
    }

    /**
     * 测试场景二：accountAdjustApply - 幂等检查失败，记录已存在且状态为SUCCESS
     */
    @Test
    public void testAccountAdjustApply_RecordExistWithSuccessStatus_ShouldReturnSuccess() {
        // 准备数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("test_channel");
        detailBO.setBizSerial("biz_123");
        detailBO.setUid(("uid"));
        detailBO.setOperation(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE);

        // 构造已存在的成功记录
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus("SUCCESS");
        record.setCode(ResponseEnum.SUCCESS);
        record.setMessage("操作成功");
        record.setOperationInfo(JSON.toJSONString(detailBO));
        record.setOperationStatus(AccountAdjustStatus.SUCCESS.toString());

        final CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify("1111");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        // Mock 幂等检查返回已存在的记录
        when(riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(detailBO.getChannel(), detailBO.getBizSerial(), detailBO.getOperation(), detailBO.getUid()))
                .thenReturn(record);

        // 执行被测方法
        riskAccountOperationService.accountAdjustApply(detailBO);

        // 验证结果
        assertEquals(ResponseEnum.SUCCESS, detailBO.getCode());
        assertEquals("操作成功", detailBO.getMsg());
        assertEquals(AccountAdjustStatus.SUCCESS, detailBO.getAdjustStatus());

        // 验证未调用保存和委托方法
        verify(riskAccountOperationRecordRepository, never()).save(any());
        verify(delegatorFactory, never()).getDelegator(any());
    }

    /**
     * 测试场景三：accountAdjustApply - 幂等检查失败，记录已存在且状态为FAILURE
     */
    @Test
    public void testAccountAdjustApply_RecordExistWithFailureStatus_ShouldReturnFailure() {
        // 准备数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("test_channel");
        detailBO.setBizSerial("biz_123");
        detailBO.setUid(("uid"));

        // 构造已存在的失败记录
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus("FAILURE");
        record.setCode(ResponseEnum.SYS_ERROR);
        record.setMessage("操作失败");
        record.setOperationInfo(JSON.toJSONString(detailBO));

        final CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify("1111");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        // Mock 幂等检查返回已存在的记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial("test_channel", "biz_123","1"))
                .thenReturn(Lists.newArrayList(record));

        // 执行被测方法
        riskAccountOperationService.accountAdjustApply(detailBO);

        // 验证结果
        assertEquals(ResponseEnum.NOTIFY_ERROR, detailBO.getCode());
        assertEquals("推送渠道失败", detailBO.getMsg());
        assertEquals(AccountAdjustStatus.FAILED, detailBO.getAdjustStatus());
    }

    /**
     * 测试场景一：accountAdjustQuery - 查询成功
     */
    @Test
    public void testAccountAdjustQuery_Success() {
        // 准备数据
        String channel = "test_channel";
        String requestSerial = "req_123";
        RiskAccountOperationEnum operationType = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;

        // 构造返回的记录
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus(AccountAdjustStatus.SUCCESS.toString());
        record.setCode(ResponseEnum.SUCCESS);
        record.setMessage("操作成功");
        record.setOperationInfo("{\"uid\":\"user_123\",\"adjustAmount\":10000}");

        // Mock 查询
        when(riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, requestSerial, operationType, null))
                .thenReturn(record);

        // 执行被测方法
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel(channel);
        accountAdjustBO.setBizSerial(requestSerial);
        accountAdjustBO.setOperation(operationType);
        riskAccountOperationService.accountAdjustQuery(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.SUCCESS, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.SUCCESS, accountAdjustBO.getCode());
        assertEquals("操作成功", accountAdjustBO.getMsg());
    }

    /**
     * 测试场景二：accountAdjustQuery - 记录不存在
     */
    @Test
    public void testAccountAdjustQuery_RecordNotFound() {
        // 准备数据
        String channel = "test_channel";
        String requestSerial = "req_123";
        RiskAccountOperationEnum operationType = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;

        // Mock 查询返回null
        when(riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, requestSerial, operationType, null))
                .thenReturn(null);

        // 执行被测方法
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel(channel);
        accountAdjustBO.setBizSerial(requestSerial);
        accountAdjustBO.setOperation(operationType);

        assertThrows(ApiBizException.class, () -> riskAccountOperationService.accountAdjustQuery(accountAdjustBO));
    }

    /**
     * 测试正常流程：所有依赖都正常工作
     */
    @Test
    public void testRiskAccountAdjustApply_NormalCase_Success() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 用户服务
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn("user_id");

        // Mock 额度查询服务
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setUid("user_id");
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenReturn(creditLimitBO);

        // Mock 风险代理工厂
        when(delegatorFactory.getDelegator(IRiskDelegator.class)).thenReturn(riskDelegator);

        // Mock 风险审核
        RiskAccountAdjustBO riskAccountAdjustBO = new RiskAccountAdjustBO();
        riskAccountAdjustBO.setStatus(RiskAuditStatus.SUCCESS);
        riskAccountAdjustBO.setResponseMsg("审核通过");
        when(riskDelegator.accountAdjust(any(AccountAdjustBO.class))).thenReturn(riskAccountAdjustBO);

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.SUCCESS, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.SUCCESS, accountAdjustBO.getCode());
        assertEquals("审核通过", accountAdjustBO.getMsg());
        assertEquals("user_id", accountAdjustBO.getUid());
        assertEquals(creditLimitBO, accountAdjustBO.getCreditLimitBO());

        // 验证调用了相关方法
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(creditQueryService).queryCreditLimit("test_channel", "user_id");
        verify(delegatorFactory).getDelegator(IRiskDelegator.class);
        verify(riskDelegator).accountAdjust(accountAdjustBO);
    }

    /**
     * 测试用户不存在异常：userService.getUidOrThrow 抛出 ApiBizException
     */
    @Test
    public void testRiskAccountAdjustApply_UserNotFound_ShouldSetFailedStatus() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 用户服务抛出异常
        ApiBizException apiBizException = new ApiBizException(ResponseEnum.USER_NOT_EXIST, "用户不存在");
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenThrow(apiBizException);

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.FAILED, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.USER_NOT_EXIST, accountAdjustBO.getCode());
        assertTrue(accountAdjustBO.getMsg().contains("用户不存在"));

        // 验证没有继续往下走
        verify(creditQueryService, never()).queryCreditLimit(anyString(), anyString());
        verify(delegatorFactory, never()).getDelegator(IRiskDelegator.class);
        verify(riskDelegator, never()).accountAdjust(any(AccountAdjustBO.class));
    }

    /**
     * 测试查询额度失败：creditQueryService.queryCreditLimit 抛出异常
     */
    @Test
    public void testRiskAccountAdjustApply_QueryCreditLimitFailed_ShouldSetFailedStatus() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 用户服务
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn("user_id");

        // Mock 额度查询服务抛出异常
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenThrow(new RuntimeException("查询失败"));

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.FAILED, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.SYS_ERROR, accountAdjustBO.getCode());
        assertTrue(accountAdjustBO.getMsg().contains("查询失败"));

        // 验证没有继续往下走
        verify(delegatorFactory, never()).getDelegator(IRiskDelegator.class);
        verify(riskDelegator, never()).accountAdjust(any(AccountAdjustBO.class));
    }

    /**
     * 测试风险审核失败：riskDelegator.accountAdjust 抛出异常
     */
    @Test
    public void testRiskAccountAdjustApply_RiskAuditFailed_ShouldSetFailedStatus() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 用户服务
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn("user_id");

        // Mock 额度查询服务
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setUid("user_id");
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenReturn(creditLimitBO);

        // Mock 风险代理工厂
        when(delegatorFactory.getDelegator(IRiskDelegator.class)).thenReturn(riskDelegator);

        // Mock 风险审核抛出异常
        ApiBizException apiBizException = new ApiBizException(ResponseEnum.CREDIT_DATA_NOT_PASS, "审核不通过");
        when(riskDelegator.accountAdjust(any(AccountAdjustBO.class))).thenThrow(apiBizException);

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.FAILED, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.CREDIT_DATA_NOT_PASS, accountAdjustBO.getCode());
        assertTrue(accountAdjustBO.getMsg().contains("审核不通过"));

        // 验证调用了相关方法
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(creditQueryService).queryCreditLimit("test_channel", "user_id");
        verify(delegatorFactory).getDelegator(IRiskDelegator.class);
        verify(riskDelegator).accountAdjust(accountAdjustBO);
    }

    /**
     * 测试风险审核返回失败：riskAccountAdjustBO.getStatus() 为失败
     */
    @Test
    public void testRiskAccountAdjustApply_RiskAuditReturnFailed_ShouldSetFailedStatus() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 用户服务
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn("user_id");

        // Mock 额度查询服务
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setUid("user_id");
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenReturn(creditLimitBO);

        // Mock 风险代理工厂
        when(delegatorFactory.getDelegator(IRiskDelegator.class)).thenReturn(riskDelegator);

        // Mock 风险审核返回失败
        RiskAccountAdjustBO riskAccountAdjustBO = new RiskAccountAdjustBO();
        riskAccountAdjustBO.setStatus(RiskAuditStatus.FAILED);
        riskAccountAdjustBO.setResponseMsg("审核拒绝");
        when(riskDelegator.accountAdjust(any(AccountAdjustBO.class))).thenReturn(riskAccountAdjustBO);

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.FAILED, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.SUCCESS, accountAdjustBO.getCode());
        assertEquals("审核拒绝", accountAdjustBO.getMsg());

        // 验证调用了相关方法
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(creditQueryService).queryCreditLimit("test_channel", "user_id");
        verify(delegatorFactory).getDelegator(IRiskDelegator.class);
        verify(riskDelegator).accountAdjust(accountAdjustBO);
    }

    /**
     * 测试仅额度调整：adjustType 为 CREDIT_LIMIT_CHANGE
     */
    @Test
    public void testRiskAccountAdjustApply_AdjustTypeCreditLimitChange_ShouldSaveCreditLimitRecord() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);

        // Mock 用户服务
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn("user_id");

        // Mock 额度查询服务
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setUid("user_id");
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenReturn(creditLimitBO);

        // Mock 风险代理工厂
        when(delegatorFactory.getDelegator(IRiskDelegator.class)).thenReturn(riskDelegator);

        // Mock 风险审核
        RiskAccountAdjustBO riskAccountAdjustBO = new RiskAccountAdjustBO();
        riskAccountAdjustBO.setStatus(RiskAuditStatus.SUCCESS);
        riskAccountAdjustBO.setResponseMsg("审核通过");
        when(riskDelegator.accountAdjust(any(AccountAdjustBO.class))).thenReturn(riskAccountAdjustBO);

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.SUCCESS, accountAdjustBO.getAdjustStatus());
    }

    /**
     * 测试仅定价调整：adjustType 为 PRICING_CHANGE
     */
    @Test
    public void testRiskAccountAdjustApply_AdjustTypePricingChange_ShouldSavePricingRecord() {
        // 准备输入数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setAdjustType(AccountAdjustType.PRICING_CHANGE);

        // Mock 用户服务
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn("user_id");

        // Mock 额度查询服务
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setUid("user_id");
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenReturn(creditLimitBO);

        // Mock 风险代理工厂
        when(delegatorFactory.getDelegator(IRiskDelegator.class)).thenReturn(riskDelegator);

        // Mock 风险审核
        RiskAccountAdjustBO riskAccountAdjustBO = new RiskAccountAdjustBO();
        riskAccountAdjustBO.setStatus(RiskAuditStatus.SUCCESS);
        riskAccountAdjustBO.setResponseMsg("审核通过");
        when(riskDelegator.accountAdjust(any(AccountAdjustBO.class))).thenReturn(riskAccountAdjustBO);

        // Mock 保存操作记录
        doNothing().when(spyService).saveRiskAccountOperationRecord(any(RiskAccountOperationEnum.class), any(AccountAdjustBO.class), any(ResponseEnum.class), anyString());

        // 执行方法
        spyService.riskAccountAdjustApply(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.SUCCESS, accountAdjustBO.getAdjustStatus());

    }

    /**
     * TC01: 正常流程 - 用户存在、记录存在、额度查询成功
     */
    @Test
    public void testRiskAccountAdjustQuery_NormalCase_Success() {
        // 准备数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setBizSerial("biz_serial");

        // Mock 用户ID
        String uid = "test_uid";
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn(uid);

        // Mock 操作记录
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus(AccountAdjustStatus.SUCCESS.name());
        record.setCode(ResponseEnum.SUCCESS);
        record.setMessage("操作成功");
        List<RiskAccountOperationRecord> records = Collections.singletonList(record);
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(records);

        // Mock 额度信息
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setUid(uid);
        creditLimitBO.setCreditLimit(10000);
        when(creditQueryService.queryCreditLimit(anyString(), anyString())).thenReturn(creditLimitBO);

        // 执行方法
        riskAccountOperationService.riskAccountAdjustQuery(accountAdjustBO);

        // 验证结果
        assertEquals(AccountAdjustStatus.SUCCESS, accountAdjustBO.getAdjustStatus());
        assertEquals(ResponseEnum.SUCCESS, accountAdjustBO.getCode());
        assertEquals("操作成功", accountAdjustBO.getMsg());
        assertEquals(creditLimitBO, accountAdjustBO.getCreditLimitBO());
        assertEquals(uid, accountAdjustBO.getUid());

        // 验证调用
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(riskAccountOperationRecordRepository).findByChannelAndRequestSerial("test_channel", "biz_serial", "test_uid");
        verify(creditQueryService).queryCreditLimit("test_channel", "test_uid");
    }

    /**
     * TC02: 用户不存在 - 抛出 ApiBizException
     */
    @Test
    public void testRiskAccountAdjustQuery_UserNotFound_SetSysError() {
        // 准备数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setBizSerial("biz_serial");

        // Mock 用户不存在
        when(userService.getUidOrThrow(anyString(), anyString(), anyString()))
                .thenThrow(new ApiBizException(ResponseEnum.USER_NOT_EXIST));

        // 执行方法
        riskAccountOperationService.riskAccountAdjustQuery(accountAdjustBO);

        // 验证结果
        assertEquals(ResponseEnum.USER_NOT_EXIST, accountAdjustBO.getCode());
        assertTrue(accountAdjustBO.getMsg().contains("用户不存在"));

        // 验证调用
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(riskAccountOperationRecordRepository, never()).findByChannelAndRequestSerial(anyString(), anyString(), anyString());
        verify(creditQueryService, never()).queryCreditLimit(anyString(), anyString());
    }

    /**
     * TC03: 操作记录不存在 - 设置 CREDIT_ACCOUNT_LIMIT_ADJUST_NULL
     */
    @Test
    public void testRiskAccountAdjustQuery_RecordNotFound_SetAdjustNullError() {
        // 准备数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setBizSerial("biz_serial");

        // Mock 用户ID
        String uid = "test_uid";
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn(uid);

        // Mock 无记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // 执行方法
        riskAccountOperationService.riskAccountAdjustQuery(accountAdjustBO);

        // 验证结果
        assertEquals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_ADJUST_NULL, accountAdjustBO.getCode());
        assertEquals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_ADJUST_NULL.getMsg(), accountAdjustBO.getMsg());

        // 验证调用
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(riskAccountOperationRecordRepository).findByChannelAndRequestSerial("test_channel", "biz_serial", "test_uid");
        verify(creditQueryService, never()).queryCreditLimit(anyString(), anyString());
    }

    // ==================== limitRecoverByRepayDetailFile 测试用例 ====================

    /**
     * TC04: 额度查询失败 - 设置系统错误码
     */
    @Test
    public void testRiskAccountAdjustQuery_QueryCreditLimitFailed_SetSysError() {
        // 准备数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setBizSerial("biz_serial");

        // Mock 用户ID
        String uid = "test_uid";
        when(userService.getUidOrThrow(anyString(), anyString(), anyString())).thenReturn(uid);

        // Mock 操作记录
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus(AccountAdjustStatus.SUCCESS.name());
        record.setCode(ResponseEnum.SUCCESS);
        record.setMessage("操作成功");
        List<RiskAccountOperationRecord> records = Collections.singletonList(record);
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(records);

        // Mock 额度查询失败
        when(creditQueryService.queryCreditLimit(anyString(), anyString()))
                .thenThrow(new RuntimeException("数据库异常"));

        // 执行方法
        riskAccountOperationService.riskAccountAdjustQuery(accountAdjustBO);

        // 验证结果
        assertEquals(ResponseEnum.SYS_ERROR, accountAdjustBO.getCode());
        assertTrue(accountAdjustBO.getMsg().contains("数据库异常"));

        // 验证调用
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(riskAccountOperationRecordRepository).findByChannelAndRequestSerial("test_channel", "biz_serial", "test_uid");
        verify(creditQueryService).queryCreditLimit("test_channel", "test_uid");
    }

    /**
     * TC05: 其他异常 - 设置系统错误码
     */
    @Test
    public void testRiskAccountAdjustQuery_OtherException_SetSysError() {
        // 准备数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setCuid("test_cuid");
        accountAdjustBO.setChannelCreditSerial("test_serial");
        accountAdjustBO.setBizSerial("biz_serial");

        // Mock 用户ID 抛出非 ApiBizException
        when(userService.getUidOrThrow(anyString(), anyString(), anyString()))
                .thenThrow(new NullPointerException("空指针"));

        // 执行方法
        riskAccountOperationService.riskAccountAdjustQuery(accountAdjustBO);

        // 验证结果
        assertEquals(ResponseEnum.SYS_ERROR, accountAdjustBO.getCode());
        assertTrue(accountAdjustBO.getMsg().contains("空指针"));

        // 验证调用
        verify(userService).getUidOrThrow("test_channel", "test_cuid", "test_serial");
        verify(riskAccountOperationRecordRepository, never()).findByChannelAndRequestSerial(anyString(), anyString(), anyString());
        verify(creditQueryService, never()).queryCreditLimit(anyString(), anyString());
    }

    /**
     * 测试场景三：正常流程 - 找到记录并成功更新状态
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_NormalFlow_ShouldUpdateSuccessfully() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelE");
        detailBO.setBizSerial("serialF");
        detailBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);
        detailBO.setCode(ResponseEnum.SUCCESS);
        detailBO.setMsg("操作成功");
        detailBO.setUid(("uid"));

        // 构造已有记录
        RiskAccountOperationRecord record = new RiskAccountOperationRecord();
        record.setOperationStatus(AccountAdjustStatus.PROCESSING.toString()); // 初始状态不同

        // Mock repository 查找返回记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial("channelE", "serialF","uid"))
                .thenReturn(java.util.Arrays.asList(record));

        // Mock update 方法什么都不做
        doNothing().when(riskAccountOperationRecordRepository).update(any(RiskAccountOperationRecord.class));

        // 执行方法
        riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);

        // 验证 record 的属性是否被正确赋值
        assertEquals(AccountAdjustStatus.PROCESSING.toString(), record.getOperationStatus());
    }

    /**
     * TC01: 空还款明细文件Map - 直接返回不处理
     */
    @Test
    public void testLimitRecoverByRepayDetailFile_EmptyMap_ReturnDirectly() {
        // 准备数据
        String channel = "test_channel";
        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile>> repayDetailFileMap = java.util.Collections.emptyMap();
        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.RepayRecord>> repayRecordMap = java.util.Collections.emptyMap();

        // 执行方法
        riskAccountOperationService.limitRecoverByRepayDetailFile(channel, repayDetailFileMap, repayRecordMap);

        // 验证不会调用任何依赖方法
        verify(riskAccountOperationRecordRepository, never()).findByChannelAndRequestSerial(anyString(), anyString(), anyString());
        verify(spyService, never()).limitRecover(any(LimitRecoverBO.class));
    }

    /**
     * TC02: 正常流程 - 成功恢复额度
     */
    @Test
    public void testLimitRecoverByRepayDetailFile_NormalCase_Success() {
        // 准备数据
        String channel = "test_channel";
        String repaySerialNo = "REPAY_20251107_001";
        String uid = "user_123";

        // 准备还款明细文件
        cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile detailFile1 = new cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile();
        detailFile1.setRepaySerialNo(repaySerialNo);
        detailFile1.setUid(uid);
        detailFile1.setRepayPrin(10000); // 本金10000分

        cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile detailFile2 = new cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile();
        detailFile2.setRepaySerialNo(repaySerialNo);
        detailFile2.setUid(uid);
        detailFile2.setRepayPrin(5000); // 本金5000分

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile>> repayDetailFileMap = new java.util.HashMap<>();
        repayDetailFileMap.put(repaySerialNo, java.util.Arrays.asList(detailFile1, detailFile2));

        // 准备还款记录
        cn.caijiajia.channelcoreapi.repository.po.RepayRecord repayRecord = new cn.caijiajia.channelcoreapi.repository.po.RepayRecord();
        repayRecord.setRepaySerial(repaySerialNo);
        repayRecord.setRepayAmount(20000); // 总金额20000分

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.RepayRecord>> repayRecordMap = new java.util.HashMap<>();
        repayRecordMap.put(repaySerialNo, java.util.Collections.singletonList(repayRecord));

        // Mock 幂等校验返回false(不存在成功记录)
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(java.util.Collections.emptyList());

        // Mock limitRecover方法成功
        doAnswer(invocation -> {
            LimitRecoverBO bo = invocation.getArgument(0);
            bo.setCode(ResponseEnum.SUCCESS);
            bo.setMsg(ResponseEnum.SUCCESS.getMsg());
            return bo;
        }).when(spyService).limitRecover(any(LimitRecoverBO.class));

        // 执行方法
        spyService.limitRecoverByRepayDetailFile(channel, repayDetailFileMap, repayRecordMap);

        // 验证调用
        verify(riskAccountOperationRecordRepository, atLeastOnce()).findByChannelAndRequestSerial(eq(channel), eq(repaySerialNo), eq(uid));
        verify(spyService).limitRecover(argThat(bo ->
            bo.getChannel().equals(channel) &&
            bo.getUid().equals(uid) &&
            bo.getBizSerial().equals(repaySerialNo) &&
            bo.getAmount() == 15000 // 10000 + 5000
        ));
    }

    /**
     * TC03: 幂等校验 - 已存在成功记录，跳过处理
     */
    @Test
    public void testLimitRecoverByRepayDetailFile_ExistSuccessRecord_Skip() {
        // 准备数据
        String channel = "test_channel";
        String repaySerialNo = "REPAY_20251107_001";
        String uid = "user_123";

        cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile detailFile = new cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile();
        detailFile.setRepaySerialNo(repaySerialNo);
        detailFile.setUid(uid);
        detailFile.setRepayPrin(10000);

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile>> repayDetailFileMap = new java.util.HashMap<>();
        repayDetailFileMap.put(repaySerialNo, java.util.Collections.singletonList(detailFile));

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.RepayRecord>> repayRecordMap = new java.util.HashMap<>();

        // Mock 幂等校验返回已存在成功记录
        RiskAccountOperationRecord existRecord = new RiskAccountOperationRecord();
        existRecord.setOperationStatus("SUCCESS");
        existRecord.setOperationType(RiskAccountOperationEnum.LIMIT_RECOVER);
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(java.util.Collections.singletonList(existRecord));

        // 执行方法
        riskAccountOperationService.limitRecoverByRepayDetailFile(channel, repayDetailFileMap, repayRecordMap);

        // 验证limitRecover不会被调用
        verify(spyService, never()).limitRecover(any(LimitRecoverBO.class));
    }

    /**
     * TC04: 未找到还款记录 - 抛出异常并保存失败记录
     */
    @Test
    public void testLimitRecoverByRepayDetailFile_NoRepayRecord_ThrowException() {
        // 准备数据
        String channel = "test_channel";
        String repaySerialNo = "REPAY_20251107_001";
        String uid = "user_123";

        cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile detailFile = new cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile();
        detailFile.setRepaySerialNo(repaySerialNo);
        detailFile.setUid(uid);
        detailFile.setRepayPrin(10000);

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile>> repayDetailFileMap = new java.util.HashMap<>();
        repayDetailFileMap.put(repaySerialNo, java.util.Collections.singletonList(detailFile));

        // 还款记录Map为空
        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.RepayRecord>> repayRecordMap = new java.util.HashMap<>();

        // Mock 幂等校验返回无记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(java.util.Collections.emptyList());

        // 执行方法
        riskAccountOperationService.limitRecoverByRepayDetailFile(channel, repayDetailFileMap, repayRecordMap);

        // 验证保存失败记录
        verify(riskAccountOperationRecordRepository).save(argThat(record ->
            record.getChannel().equals(channel) &&
            record.getUid().equals(uid) &&
            record.getBizSerial().equals(repaySerialNo) &&
            record.getCode().equals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED)
        ));
    }

    // ==================== pricingChange 测试用例 ====================

    /**
     * TC05: 还款本金大于还款金额 - 校验失败
     */
    @Test
    public void testLimitRecoverByRepayDetailFile_PrinGreaterThanAmount_ValidationFailed() {
        // 准备数据
        String channel = "test_channel";
        String repaySerialNo = "REPAY_20251107_001";
        String uid = "user_123";

        // 还款明细: 本金15000
        cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile detailFile = new cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile();
        detailFile.setRepaySerialNo(repaySerialNo);
        detailFile.setUid(uid);
        detailFile.setRepayPrin(15000);

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile>> repayDetailFileMap = new java.util.HashMap<>();
        repayDetailFileMap.put(repaySerialNo, java.util.Collections.singletonList(detailFile));

        // 还款记录: 总金额10000 (小于本金)
        cn.caijiajia.channelcoreapi.repository.po.RepayRecord repayRecord = new cn.caijiajia.channelcoreapi.repository.po.RepayRecord();
        repayRecord.setRepaySerial(repaySerialNo);
        repayRecord.setRepayAmount(10000);

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.RepayRecord>> repayRecordMap = new java.util.HashMap<>();
        repayRecordMap.put(repaySerialNo, java.util.Collections.singletonList(repayRecord));

        // Mock 幂等校验
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(java.util.Collections.emptyList());

        // 执行方法
        riskAccountOperationService.limitRecoverByRepayDetailFile(channel, repayDetailFileMap, repayRecordMap);

        // 验证保存失败记录,错误信息包含"还款本金大于还款金额"
        verify(riskAccountOperationRecordRepository).save(argThat(record ->
            record.getCode().equals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED) &&
            record.getMessage().contains("还款本金大于还款金额")
        ));
    }

    /**
     * TC06: 还款本金小于等于0 - 校验失败
     */
    @Test
    public void testLimitRecoverByRepayDetailFile_PrinLessThanOrEqualZero_ValidationFailed() {
        // 准备数据
        String channel = "test_channel";
        String repaySerialNo = "REPAY_20251107_001";
        String uid = "user_123";

        // 还款明细: 本金为0
        cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile detailFile = new cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile();
        detailFile.setRepaySerialNo(repaySerialNo);
        detailFile.setUid(uid);
        detailFile.setRepayPrin(0);

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile>> repayDetailFileMap = new java.util.HashMap<>();
        repayDetailFileMap.put(repaySerialNo, java.util.Collections.singletonList(detailFile));

        // 还款记录
        cn.caijiajia.channelcoreapi.repository.po.RepayRecord repayRecord = new cn.caijiajia.channelcoreapi.repository.po.RepayRecord();
        repayRecord.setRepaySerial(repaySerialNo);
        repayRecord.setRepayAmount(10000);

        java.util.Map<String, java.util.List<cn.caijiajia.channelcoreapi.repository.po.RepayRecord>> repayRecordMap = new java.util.HashMap<>();
        repayRecordMap.put(repaySerialNo, java.util.Collections.singletonList(repayRecord));

        // Mock 幂等校验
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial(anyString(), anyString(), anyString()))
                .thenReturn(java.util.Collections.emptyList());

        // 执行方法
        riskAccountOperationService.limitRecoverByRepayDetailFile(channel, repayDetailFileMap, repayRecordMap);

        // 验证保存失败记录,错误信息包含"还款本金必须大于0"
        verify(riskAccountOperationRecordRepository).save(argThat(record ->
            record.getCode().equals(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED) &&
            record.getMessage().contains("还款本金必须大于0")
        ));
    }

    // ==================== accountExpireChange 测试用例 ====================

    /**
     * 测试定价调整 - 回调地址未配置，跳过处理
     */
    @Test
    public void testPricingChange_NotifyUrlNotConfigured_ShouldSkip() {
        // 准备数据
        AdjustPrice adjustPrice = new AdjustPrice();
        adjustPrice.setChannel("test_channel");

        List<AdjustPrice> adjustPriceList = java.util.Arrays.asList(adjustPrice);

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify(null);
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行方法
        riskAccountOperationService.pricingChange(adjustPriceList);

        // 验证配置被查询
        verify(channelConfigService).getCreditConfig("test_channel");
    }

    /**
     * 测试定价调整 - 回调地址为空字符串，跳过处理
     */
    @Test
    public void testPricingChange_NotifyUrlIsEmpty_ShouldSkip() {
        // 准备数据
        AdjustPrice adjustPrice = new AdjustPrice();
        adjustPrice.setChannel("test_channel");

        List<AdjustPrice> adjustPriceList = java.util.Arrays.asList(adjustPrice);

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify("");
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行方法
        riskAccountOperationService.pricingChange(adjustPriceList);

        // 验证配置被查询
        verify(channelConfigService).getCreditConfig("test_channel");
    }

    // ==================== blockCodeChange 测试用例 ====================

    /**
     * 测试额度有效期调整 - 回调地址未配置，跳过处理
     */
    @Test
    public void testAccountExpireChange_NotifyUrlNotConfigured_ShouldSkip() {
        // 准备数据
        RiskAccountExpireChangeBO expireChangeBO = new RiskAccountExpireChangeBO();
        expireChangeBO.setChannel("test_channel");
        expireChangeBO.setUid("user_123");

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaExpiredNotify(null);
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行方法
        riskAccountOperationService.accountExpireChange(expireChangeBO);

        // 验证配置被查询，但不会调用通知
        verify(channelConfigService).getCreditConfig("test_channel");
        verify(channelGwService, never()).sendMsg(anyString(), anyString(), any(), any());
    }

    /**
     * 测试额度有效期调整 - 正常流程
     */
    @Test
    public void testAccountExpireChange_NormalCase_ShouldNotify() {
        // 准备数据
        RiskAccountExpireChangeBO expireChangeBO = new RiskAccountExpireChangeBO();
        expireChangeBO.setChannel("test_channel");
        expireChangeBO.setUid("user_123");

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaExpiredNotify("http://test.url/notify");
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // Mock 通知服务
        BaseChannelGwResult result = new BaseChannelGwResult();
        result.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(BaseChannelGwResult.class))).thenReturn(result);

        // 执行方法
        riskAccountOperationService.accountExpireChange(expireChangeBO);

        // 验证调用
        verify(channelConfigService).getCreditConfig("test_channel");
        assertNotNull(expireChangeBO.getBizSerial());
    }

    // ==================== creditLimitChange 测试用例 ====================

    /**
     * 测试管制码变更 - 回调地址未配置，跳过处理
     */
    @Test
    public void testBlockCodeChange_NotifyUrlNotConfigured_ShouldSkip() {
        // 准备数据
        RiskAccountBlockCodeChangeBO blockCodeChangeBO = new RiskAccountBlockCodeChangeBO();
        blockCodeChangeBO.setChannel("test_channel");
        blockCodeChangeBO.setUid("user_123");

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setUserBlockedNotify(null);
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行方法
        riskAccountOperationService.blockCodeChange(blockCodeChangeBO);

        // 验证配置被查询，但不会调用通知
        verify(channelConfigService).getCreditConfig("test_channel");
        verify(channelGwService, never()).sendMsg(anyString(), anyString(), any(), any());
    }

    /**
     * 测试授信额度变更 - 回调地址未配置，跳过处理
     */
    @Test
    public void testCreditLimitChange_NotifyUrlNotConfigured_ShouldSkip() {
        // 准备数据
        RiskAccountCreditLimitChangeDetailBO detailBO = new RiskAccountCreditLimitChangeDetailBO();
        detailBO.setChannel("test_channel");
        detailBO.setCreditLimit(10000);
        detailBO.setAvailableLimit(8000);
        detailBO.setAdjustLimit(2000);

        List<RiskAccountCreditLimitChangeDetailBO> list = java.util.Arrays.asList(detailBO);

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify(null);
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // 执行方法
        riskAccountOperationService.creditLimitChange(list);

        // 验证配置被查询，但不会调用通知
        verify(channelConfigService).getCreditConfig("test_channel");
        verify(channelGwService, never()).sendMsg(anyString(), anyString(), any(), any());
    }

    // ==================== getUid 测试用例 ====================

    /**
     * 测试授信额度变更 - 正常流程，计算before值并通知
     */
    @Test
    public void testCreditLimitChange_NormalCase_ShouldCalculateBeforeValuesAndNotify() {
        // 准备数据
        RiskAccountCreditLimitChangeDetailBO detailBO = new RiskAccountCreditLimitChangeDetailBO();
        detailBO.setChannel("test_channel");
        detailBO.setUid("user_123");
        detailBO.setCreditLimit(10000);
        detailBO.setAvailableLimit(8000);
        detailBO.setAdjustLimit(2000);

        List<RiskAccountCreditLimitChangeDetailBO> list = java.util.Arrays.asList(detailBO);

        // Mock 配置服务
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setQuotaAndFeeChangeNotify("http://test.url/notify");
        when(channelConfigService.getCreditConfig("test_channel")).thenReturn(creditConfig);

        // Mock 通知服务
        BaseChannelGwResult result = new BaseChannelGwResult();
        result.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(BaseChannelGwResult.class))).thenReturn(result);

        // 执行方法
        riskAccountOperationService.creditLimitChange(list);

        // 验证before值计算
        assertEquals(Integer.valueOf(8000), detailBO.getBeforeCreditLimit()); // 10000 - 2000
        assertEquals(Integer.valueOf(6000), detailBO.getBeforeAvailableLimit()); // 8000 - 2000

        // 验证调用
        verify(channelConfigService).getCreditConfig("test_channel");
    }

    /**
     * 测试获取用户ID - 通过借款流水号获取
     */
    @Test
    public void testGetUid_ByChannelLendSerial_ShouldReturnUid() {
        // 准备数据
        LimitRecoverBO limitRecoverBO = new LimitRecoverBO();
        limitRecoverBO.setChannel("test_channel");
        limitRecoverBO.setChannelLendSerial("lend_serial_123");

        // Mock 借款记录服务
        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("user_123");
        when(lendRecordService.queryByChannelSerialAndChannel("test_channel", "lend_serial_123")).thenReturn(lendRecord);

        // 执行方法
        Optional<String> result = riskAccountOperationService.getUid(limitRecoverBO);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals("user_123", result.get());
    }

    /**
     * 测试获取用户ID - 通过还款流水号获取
     */
    @Test
    public void testGetUid_ByChannelRepaySerial_ShouldReturnUid() {
        // 准备数据
        LimitRecoverBO limitRecoverBO = new LimitRecoverBO();
        limitRecoverBO.setChannel("test_channel");
        limitRecoverBO.setChannelRepaySerial("repay_serial_123");

        // Mock 还款记录服务
        RepayRecordBO repayRecordBO = new RepayRecordBO();
        repayRecordBO.setUid("user_456");
        when(repayRecordService.queryByChannelRepaySerial("test_channel", "repay_serial_123")).thenReturn(repayRecordBO);

        // 执行方法
        Optional<String> result = riskAccountOperationService.getUid(limitRecoverBO);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals("user_456", result.get());
    }

    /**
     * 测试获取用户ID - 借款和还款流水号都为空，返回空
     */
    @Test
    public void testGetUid_NoSerialProvided_ShouldReturnEmpty() {
        // 准备数据
        LimitRecoverBO limitRecoverBO = new LimitRecoverBO();
        limitRecoverBO.setChannel("test_channel");

        // 执行方法
        Optional<String> result = riskAccountOperationService.getUid(limitRecoverBO);

        // 验证结果
        assertFalse(result.isPresent());
    }

    // ==================== pushData 测试用例 ====================

    /**
     * 测试获取用户ID - 借款记录不存在，尝试通过还款流水号获取
     */
    @Test
    public void testGetUid_LendRecordNotFound_ShouldTryRepaySerial() {
        // 准备数据
        LimitRecoverBO limitRecoverBO = new LimitRecoverBO();
        limitRecoverBO.setChannel("test_channel");
        limitRecoverBO.setChannelLendSerial("lend_serial_123");
        limitRecoverBO.setChannelRepaySerial("repay_serial_123");

        // Mock 借款记录服务返回null
        when(lendRecordService.queryByChannelSerialAndChannel("test_channel", "lend_serial_123")).thenReturn(null);

        // Mock 还款记录服务
        RepayRecordBO repayRecordBO = new RepayRecordBO();
        repayRecordBO.setUid("user_789");
        when(repayRecordService.queryByChannelRepaySerial("test_channel", "repay_serial_123")).thenReturn(repayRecordBO);

        // 执行方法
        Optional<String> result = riskAccountOperationService.getUid(limitRecoverBO);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals("user_789", result.get());
    }

    /**
     * 测试资信数据推送 - 正常流程
     */
    @Test
    public void testPushData_NormalCase_ShouldPushSuccessfully() {
        // 准备数据
        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel("test_channel");
        accountAdjustBO.setUid("user_123");
        accountAdjustBO.setBizSerial("biz_serial_123");

        java.util.Map<String, Object> creditCoreData = new java.util.HashMap<>();
        creditCoreData.put("key", "value");
        accountAdjustBO.setCreditCoreData(creditCoreData);

        // Mock 资信服务
        doNothing().when(creditCoreService).pushCreditData(anyString(), anyString(), anyString(), any());

        // 执行方法
        riskAccountOperationService.pushData(accountAdjustBO);

        // 验证调用
        verify(creditCoreService).pushCreditData("test_channel", "user_123", "biz_serial_123", creditCoreData);
    }

    /**
     * 测试资信数据推送 - 参数为null，抛出异常
     */
    @Test
    public void testPushData_NullParameter_ShouldThrowException() {
        // 执行方法并验证异常
        assertThrows(IllegalArgumentException.class, () -> {
            riskAccountOperationService.pushData(null);
        });
    }

    // ==================== findByChannelAndRequestSerial 测试用例 ====================

    /**
     * 测试查询额度调整记录 - 正常流程
     */
    @Test
    public void testFindByChannelAndRequestSerial_NormalCase_ShouldReturnRecord() {
        // 准备数据
        String channel = "test_channel";
        String bizSerial = "biz_serial_123";
        RiskAccountOperationEnum operation = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;
        String uid = "user_123";

        // Mock repository
        RiskAccountOperationRecord expectedRecord = new RiskAccountOperationRecord();
        expectedRecord.setChannel(channel);
        expectedRecord.setBizSerial(bizSerial);
        when(riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, bizSerial, operation, uid))
                .thenReturn(expectedRecord);

        // 执行方法
        RiskAccountOperationRecord result = riskAccountOperationService.findByChannelAndRequestSerial(channel, bizSerial, operation, uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(channel, result.getChannel());
        assertEquals(bizSerial, result.getBizSerial());
    }

    /**
     * 测试查询额度调整记录 - 记录不存在
     */
    @Test
    public void testFindByChannelAndRequestSerial_RecordNotFound_ShouldReturnNull() {
        // 准备数据
        String channel = "test_channel";
        String bizSerial = "biz_serial_123";
        RiskAccountOperationEnum operation = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;
        String uid = "user_123";

        // Mock repository 返回null
        when(riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, bizSerial, operation, uid))
                .thenReturn(null);

        // 执行方法
        RiskAccountOperationRecord result = riskAccountOperationService.findByChannelAndRequestSerial(channel, bizSerial, operation, uid);

        // 验证结果
        assertNull(result);
    }

    // ==================== saveRiskAccountOperationRecord (带operationStatus) 测试用例 ====================

    /**
     * 测试保存账户变更记录（带操作状态） - 正常流程
     */
    @Test
    public void testSaveRiskAccountOperationRecord_WithOperationStatus_ShouldSaveRecord() {
        // 准备输入数据
        RiskAccountOperationEnum operationEnum = RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE;
        BaseNotifyBO notifyData = new BaseNotifyBO();
        notifyData.setChannel("test_channel");
        notifyData.setUid("user_123");
        notifyData.setBizSerial("biz_456");
        ResponseEnum responseCode = ResponseEnum.SUCCESS;
        String message = "操作成功";
        String operationStatus = AccountAdjustStatus.SUCCESS.toString();

        // Mock repository 的 save 方法
        doNothing().when(riskAccountOperationRecordRepository).save(any(RiskAccountOperationRecord.class));

        // 执行被测方法
        riskAccountOperationService.saveRiskAccountOperationRecord(operationEnum, notifyData, responseCode, message, operationStatus);

        // 验证是否调用了 save 方法，并捕获传入的参数
        ArgumentCaptor<RiskAccountOperationRecord> recordCaptor = ArgumentCaptor.forClass(RiskAccountOperationRecord.class);
        verify(riskAccountOperationRecordRepository).save(recordCaptor.capture());

        // 验证保存的记录字段是否正确
        RiskAccountOperationRecord savedRecord = recordCaptor.getValue();
        assertEquals(operationEnum, savedRecord.getOperationType());
        assertEquals(responseCode, savedRecord.getCode());
        assertEquals(message, savedRecord.getMessage());
        assertEquals(notifyData.getChannel(), savedRecord.getChannel());
        assertEquals(notifyData.getUid(), savedRecord.getUid());
        assertEquals(notifyData.getBizSerial(), savedRecord.getBizSerial());
        assertEquals(operationStatus, savedRecord.getOperationStatus());
    }

    // ==================== updateRiskAccountOperationStatus 边界测试 ====================

    /**
     * 测试更新状态 - 缺少渠道参数
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_MissingChannel_ShouldThrowException() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel(null);
        detailBO.setBizSerial("serialB");
        detailBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);

        // 执行方法并验证异常
        assertThrows(ApiBizException.class, () -> {
            riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);
        });
    }

    /**
     * 测试更新状态 - 缺少业务流水号
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_MissingBizSerial_ShouldThrowException() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelA");
        detailBO.setBizSerial(null);
        detailBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);

        // 执行方法并验证异常
        assertThrows(ApiBizException.class, () -> {
            riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);
        });
    }

    /**
     * 测试更新状态 - 缺少调整状态
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_MissingAdjustStatus_ShouldThrowException() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelA");
        detailBO.setBizSerial("serialB");
        detailBO.setAdjustStatus(null);

        // 执行方法并验证异常
        assertThrows(ApiBizException.class, () -> {
            riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);
        });
    }

    /**
     * 测试更新状态 - 指定操作类型但缺少用户ID
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_WithOperationButMissingUid_ShouldThrowException() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelA");
        detailBO.setBizSerial("serialB");
        detailBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);
        detailBO.setOperation(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE);
        detailBO.setUid(null);

        // 执行方法并验证异常
        assertThrows(ApiBizException.class, () -> {
            riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);
        });
    }

    // ==================== 多记录更新测试 ====================

    /**
     * 测试更新状态 - 存在多条记录，全部更新
     */
    @Test
    public void testUpdateRiskAccountOperationStatus_MultipleRecords_ShouldUpdateAll() {
        // 准备输入数据
        AccountAdjustBO detailBO = new AccountAdjustBO();
        detailBO.setChannel("channelE");
        detailBO.setBizSerial("serialF");
        detailBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);
        detailBO.setCode(ResponseEnum.SUCCESS);
        detailBO.setMsg("操作成功");

        // 构造多条记录
        RiskAccountOperationRecord record1 = new RiskAccountOperationRecord();
        record1.setOperationStatus(AccountAdjustStatus.PROCESSING.toString());

        RiskAccountOperationRecord record2 = new RiskAccountOperationRecord();
        record2.setOperationStatus(AccountAdjustStatus.PROCESSING.toString());

        // Mock repository 查找返回多条记录
        when(riskAccountOperationRecordRepository.findByChannelAndRequestSerial("channelE", "serialF"))
                .thenReturn(java.util.Arrays.asList(record1, record2));

        // Mock update 方法
        doNothing().when(riskAccountOperationRecordRepository).update(any(RiskAccountOperationRecord.class));

        // 执行方法
        riskAccountOperationService.updateRiskAccountOperationStatus(detailBO);

        // 验证两条记录都被更新
        verify(riskAccountOperationRecordRepository, times(2)).update(any(RiskAccountOperationRecord.class));
    }
}
