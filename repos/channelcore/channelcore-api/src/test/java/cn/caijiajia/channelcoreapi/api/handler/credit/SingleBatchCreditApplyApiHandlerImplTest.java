package cn.caijiajia.channelcoreapi.api.handler.credit;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SingleBatchCreditApplyApiHandlerImpl#doCreditApply 方法单元测试
 *
 * @author liuchenglong
 * @date 2025/11/04
 */
@ExtendWith(MockitoExtension.class)
class SingleBatchCreditApplyApiHandlerImplTest {

    @InjectMocks
    private SingleBatchCreditApplyApiHandlerImpl handler;

    @Mock
    private LockService lockService;

    @Mock
    private BizFlowService bizFlowService;

    @Mock
    private UserService userService;

    @Mock
    private CreditApplyService creditApplyService;

    @Mock
    private RiskAccountService riskAccountService;

    @Mock
    private ChannelApiConfigs channelApiConfigs;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_CHANNEL = "test_channel";
    private static final String TEST_CUID = "test_cuid_001";
    private static final String TEST_APPLY_SERIAL = "test_apply_serial_001";
    private static final String TEST_LAW_ID = "test_lawid_001";
    private static final String SINGLE_CREDIT_FLOW_KEY = "single_credit_flow";
    private static final String NORMAL_CREDIT_FLOW_KEY = "normal_credit_flow";

    private CreditApplyBO creditApplyBO;
    private CreditApplyContext creditApplyContext;
    private UserBO userBO;
    private RiskAccountLimitBO riskAccountLimitBO;
    private Map<String, String> bizFlowKeyMapping;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        UserBaseInfo userBaseInfo = new UserBaseInfo();
        userBaseInfo.setName("test_name");
        userBaseInfo.setIdentificationNo("44010119870917632X");
        userBaseInfo.setMobile("13903147021");
        creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setCuid(TEST_CUID);
        creditApplyBO.setApplySerial(TEST_APPLY_SERIAL);
        creditApplyBO.setLawId(TEST_LAW_ID);
        creditApplyBO.setAmount(100000);
        creditApplyBO.setUserBaseInfo(userBaseInfo);

        creditApplyContext = new CreditApplyContext();
        creditApplyContext.setChannel(TEST_CHANNEL);
        creditApplyContext.setApplySerial(TEST_APPLY_SERIAL);
        creditApplyContext.setChannelAccessSerial(TEST_LAW_ID); // 避免验证失败，方法内部会重新设置
        creditApplyContext.setCreditApplyBO(creditApplyBO);

        userBO = new UserBO();
        userBO.setUid(TEST_UID);
        userBO.setUserAvailable(true); // 用户有效

        riskAccountLimitBO = new RiskAccountLimitBO();
        riskAccountLimitBO.setAccountStatus(AccountStatus.ACTIVE);
        riskAccountLimitBO.setRiskAvailableAcl(200000);
        riskAccountLimitBO.setRiskCreditAcl(500000);

        // 准备 bizFlowKeyMapping
        bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.SINGLE_CREDIT_APPLY.getMethod(), SINGLE_CREDIT_FLOW_KEY);
        bizFlowKeyMapping.put(Method.CREDIT_APPLY.getMethod(), NORMAL_CREDIT_FLOW_KEY);

        // 默认 mock 行为（使用 lenient 避免 UnnecessaryStubbingException）
        lenient().when(channelApiConfigs.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock lockService 的行为：直接执行传入的 lambda
        lenient().when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Object supplier = invocation.getArgument(1);
            if (supplier instanceof java.util.function.Supplier) {
                return ((java.util.function.Supplier<?>) supplier).get();
            }
            return null;
        });

        lenient().when(userService.getUid(TEST_CHANNEL, TEST_CUID)).thenReturn(Optional.of(TEST_UID));
        lenient().when(userService.getUserInfoUidAndChannel(any(), any())).thenReturn(userBO);
        lenient().when(userService.isUserUnavailable(any(UserBO.class))).thenReturn(false);
        lenient().when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);
    }

    /**
     * 测试场景1：幂等检查 - 已存在授信记录
     * 预期：直接返回已有记录的状态信息
     */
    @Test
    void testDoCreditApply_WhenCreditApplyRecordExists_ShouldReturnExistingRecord() {
        // Given
        CreditApplyRecord existingRecord = new CreditApplyRecord();
        existingRecord.setCreditStatus(CreditApplyStatus.SUBMIT_SUCCESS);
        existingRecord.setCode(ResponseEnum.SUCCESS);
        existingRecord.setMessage("已提交");

        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL))
                .thenReturn(existingRecord);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        assertEquals(CreditApplyStatus.SUBMIT_SUCCESS, result.getCreditApplyStatus());
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals("已提交", result.getMsg());
        verify(creditApplyService).checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL);
        verify(userService, never()).getUid(anyString(), anyString());
    }

    /**
     * 测试场景2：用户不存在 - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenUserNotExists_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        when(userService.getUid(TEST_CHANNEL, TEST_CUID)).thenReturn(Optional.empty());

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(userService).getUid(TEST_CHANNEL, TEST_CUID);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
    }

    /**
     * 测试场景3：用户 uid 为空字符串 - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenUidIsBlank_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        when(userService.getUid(TEST_CHANNEL, TEST_CUID)).thenReturn(Optional.of(""));

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景4：用户已注销 - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenUserIsCancelled_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);

        // 创建一个新的 UserBO，状态为 CLOSED
        UserBO cancelledUserBO = new UserBO();
        cancelledUserBO.setUid(TEST_UID);
        cancelledUserBO.setStatus(UserStatus.CLOSED);

        // 覆盖 setUp 中的 mock
        when(userService.getUserInfoUidAndChannel(any(), any())).thenReturn(cancelledUserBO);
        when(userService.isUserUnavailable(any(UserBO.class))).thenReturn(true);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        verify(userService).getUserInfoUidAndChannel(any(), any());
        verify(userService).isUserUnavailable(cancelledUserBO);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景5：userBO 为 null - 继续执行单笔单批流程
     * 预期：userBO 为 null 时 userStatus 也为 null，不满足注销条件，继续执行单笔单批流程
     */
    @Test
    void testDoCreditApply_WhenUserBOIsNull_ShouldContinueProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        when(userService.getUserInfoUidAndChannel(any(), any())).thenReturn(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        // userBO 为 null 时，userStatus 为 null，不会触发注销逻辑，继续执行单笔单批流程
        verify(bizFlowService).runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景6：额度账户不存在 - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenRiskAccountLimitIsNull_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景7：账户状态为 INACTIVE - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenAccountStatusIsInactive_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        riskAccountLimitBO.setAccountStatus(AccountStatus.INACTIVE);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景8：可用额度为 null - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenRiskAvailableAclIsNull_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        riskAccountLimitBO.setRiskAvailableAcl(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景9：可用额度为 0 - 发起正常授信流程
     * 预期：调用正常授信流程
     */
    @Test
    void testDoCreditApply_WhenRiskAvailableAclIsZero_ShouldRunNormalCreditProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        riskAccountLimitBO.setRiskAvailableAcl(0);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景10：申请金额为 null
     * 预期：返回参数错误
     */
    @Test
    void testDoCreditApply_WhenAmountIsNull_ShouldReturnParamError() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        creditApplyBO.setAmount(null);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        assertEquals(CreditApplyStatus.SUBMIT_FAIL, result.getCreditApplyStatus());
        assertEquals(ResponseEnum.PARAM_ERROR, result.getCode());
        assertEquals("授信申请金额为空", result.getMsg());
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), any());
    }

    /**
     * 测试场景11：正常单笔单批授信流程
     * 预期：执行单笔单批授信业务流
     */
    @Test
    void testDoCreditApply_WhenNormalSingleBatchProcess_ShouldRunSingleBatchFlow() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        verify(userService).getUid(TEST_CHANNEL, TEST_CUID);
        verify(userService).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(bizFlowService).runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景12：单笔单批授信流程 - bizFlowResp 为 null
     * 预期：设置系统错误状态
     */
    @Test
    void testDoCreditApply_WhenBizFlowRespIsNull_ShouldReturnSysError() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(null);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        assertEquals(CreditApplyStatus.SUBMIT_FAIL, result.getCreditApplyStatus());
        assertEquals(ResponseEnum.SYS_ERROR, result.getCode());
        assertEquals(ResponseEnum.SYS_ERROR.getMsg(), result.getMsg());
    }

    /**
     * 测试场景13：正常授信流程 - bizFlowResp 为 null
     * 预期：设置系统错误状态
     */
    @Test
    void testDoCreditApply_WhenNormalCreditProcessAndBizFlowRespIsNull_ShouldReturnSysError() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        when(userService.getUid(TEST_CHANNEL, TEST_CUID)).thenReturn(Optional.empty());
        when(bizFlowService.runBizFlowV5(eq(NORMAL_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(null);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        assertEquals(CreditApplyStatus.SUBMIT_FAIL, result.getCreditApplyStatus());
        assertEquals(ResponseEnum.SYS_ERROR, result.getCode());
        assertEquals(ResponseEnum.SYS_ERROR.getMsg(), result.getMsg());
    }

    /**
     * 测试场景14：验证 lock 被正确调用
     * 预期：使用正确的锁 key
     */
    @Test
    void testDoCreditApply_ShouldCallLockWithCorrectKey() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(anyString(), anyString(), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        verify(lockService).lock(contains(TEST_CHANNEL), any());
        verify(lockService).lock(contains(TEST_APPLY_SERIAL), any());
    }

    /**
     * 测试场景15：验证 channelAccessSerial 被正确设置
     * 预期：设置为 lawId
     */
    @Test
    void testDoCreditApply_ShouldSetChannelAccessSerial() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(anyString(), anyString(), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertEquals(TEST_LAW_ID, creditApplyContext.getChannelAccessSerial());
    }

    /**
     * 测试场景16：账户状态为 ACTIVE 且有可用额度
     * 预期：执行单笔单批授信业务流
     */
    @Test
    void testDoCreditApply_WhenAccountStatusIsActiveWithAvailableLimit_ShouldRunSingleBatchFlow() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        riskAccountLimitBO.setAccountStatus(AccountStatus.ACTIVE);
        riskAccountLimitBO.setRiskAvailableAcl(100000);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景17：用户状态为 null（有效）
     * 预期：继续执行单笔单批授信流程，不会调用 isUserUnavailable
     */
    @Test
    void testDoCreditApply_WhenUserStatusIsNull_ShouldContinueProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        userBO.setStatus(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        // userStatus 为 null 时不会调用 isUserUnavailable
        verify(userService, never()).isUserUnavailable(any());
        verify(bizFlowService).runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景18：验证所有依赖调用（正常单笔单批流程）
     * 预期：正确调用所有服务
     */
    @Test
    void testDoCreditApply_ShouldCallDependenciesCorrectly() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(anyString(), anyString(), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        verify(lockService).lock(anyString(), any());
        verify(creditApplyService).checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL);
        verify(userService).getUid(TEST_CHANNEL, TEST_CUID);
        verify(userService).getUserInfoUidAndChannel(any(), any());
        // userStatus 为 null 时不会调用 isUserUnavailable
        verify(userService, never()).isUserUnavailable(any());
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(bizFlowService).runBizFlowV5(anyString(), anyString(), any(CreditApplyContext.class), isNull());
        verify(channelApiConfigs, atLeastOnce()).getBizFlowKeyMapping();
    }

    /**
     * 测试场景19：账户状态为 null 时的处理
     * 预期：accountStatus 为 null 不会被认为是 INACTIVE，继续执行
     */
    @Test
    void testDoCreditApply_WhenAccountStatusIsNull_ShouldContinueProcess() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        riskAccountLimitBO.setAccountStatus(null);
        riskAccountLimitBO.setRiskAvailableAcl(100000);

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }

    /**
     * 测试场景20：可用额度为正数时的处理
     * 预期：执行单笔单批授信业务流
     */
    @Test
    void testDoCreditApply_WhenRiskAvailableAclIsPositive_ShouldRunSingleBatchFlow() {
        // Given
        when(creditApplyService.checkCreditApplyIdempotent(TEST_CHANNEL, TEST_APPLY_SERIAL)).thenReturn(null);
        riskAccountLimitBO.setRiskAvailableAcl(1); // 任何正数都可以

        BizflowResp<CreditApplyContext> bizFlowResp = new BizflowResp<>();
        when(bizFlowService.runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull()))
                .thenReturn(bizFlowResp);

        // When
        CreditApplyBO result = handler.doCreditApply(creditApplyBO, creditApplyContext);

        // Then
        assertNotNull(result);
        verify(bizFlowService).runBizFlowV5(eq(SINGLE_CREDIT_FLOW_KEY), eq(TEST_LAW_ID), any(CreditApplyContext.class), isNull());
    }
}