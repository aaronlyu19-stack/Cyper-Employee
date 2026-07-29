package cn.caijiajia.channelcoreapi.consumer;

import cn.caijiajia.channelcoreapi.api.consumer.RiskAccountCreditLimitChangeConsumer;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * RiskAccountCreditLimitChangeConsumer#receive 方法单元测试
 *
 * @author liuchenglong
 * @date 2025/11/04
 */
@ExtendWith(MockitoExtension.class)
class RiskAccountCreditLimitChangeConsumerTest {

    @InjectMocks
    private RiskAccountCreditLimitChangeConsumer consumer;

    @Mock
    private UserService userService;

    @Mock
    private CreditQueryService creditQueryService;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_CHANNEL = "test_channel";
    private static final String TEST_CUID = "test_cuid_001";
    private static final String ADJUST_SOURCE = "ADJUST_LIMIT";
    private static final String OPEN_ACCOUNT_SOURCE = "OPEN_ACCOUNT";

    private RiskAccountCreditLimitChangeBO changeBO;
    private RiskAccountCreditLimitChangeDetailBO detailBO;
    private UserBO userBO;
    private UserMapping userMapping;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        changeBO = new RiskAccountCreditLimitChangeBO();
        changeBO.setSource(ADJUST_SOURCE);
        changeBO.setUid(TEST_UID);

        detailBO = new RiskAccountCreditLimitChangeDetailBO();
        detailBO.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        detailBO.setAdjustLimit(10000);
        detailBO.setAvailableLimit(100000);
        detailBO.setCreditLimit(200000);

        changeBO.setRiskAccountCreditLimitChangeDetailBOS(Collections.singletonList(detailBO));

        userBO = new UserBO();
        userBO.setUid(TEST_UID);
        userBO.setStatus(null); // status 为 null 表示用户有效

        userMapping = new UserMapping();
        userMapping.setUid(TEST_UID);
        userMapping.setChannel(TEST_CHANNEL);
        userMapping.setCuid(TEST_CUID);

        // 默认 mock 行为（使用 lenient 避免 UnnecessaryStubbingException）
        lenient().when(userService.getUserInfoUidAndChannel(any(), any())).thenReturn(userBO);
        lenient().when(userService.isUserUnavailable(any(UserBO.class))).thenReturn(false);
        lenient().when(userService.getListByUid(TEST_UID)).thenReturn(Collections.singletonList(userMapping));
    }

    /**
     * 测试场景1：source 不是 ADJUST_LIMIT
     * 预期：记录日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenSourceIsNotAdjustLimit_ShouldReturnEarly() {
        // Given
        changeBO.setSource(OPEN_ACCOUNT_SOURCE);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景2：source 为 null
     * 预期：返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenSourceIsNull_ShouldReturnEarly() {
        // Given
        changeBO.setSource(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景3：明细列表为空
     * 预期：返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenDetailListIsEmpty_ShouldReturnEarly() {
        // Given
        changeBO.setRiskAccountCreditLimitChangeDetailBOS(Collections.emptyList());

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景4：明细列表为 null
     * 预期：返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenDetailListIsNull_ShouldReturnEarly() {
        // Given
        changeBO.setRiskAccountCreditLimitChangeDetailBOS(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景5：过滤条件 - adjustLimit 为 0 且 expiredDate 为 null
     * 预期：被过滤掉，不执行后续逻辑
     */
    @Test
    void testReceive_WhenAdjustLimitIsZeroAndExpiredDateIsNull_ShouldReturnEarly() {
        // Given
        detailBO.setAdjustLimit(0);
        detailBO.setExpiredDate(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景6：过滤条件 - availableLimit 为 0
     * 预期：被过滤掉，不执行后续逻辑
     */
    @Test
    void testReceive_WhenAvailableLimitIsZero_ShouldReturnEarly() {
        // Given
        detailBO.setAvailableLimit(0);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景7：过滤条件 - availableLimit 为负数
     * 预期：被过滤掉，不执行后续逻辑
     */
    @Test
    void testReceive_WhenAvailableLimitIsNegative_ShouldReturnEarly() {
        // Given
        detailBO.setAvailableLimit(-1000);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景8：过滤条件 - businessType 不是 API 业务
     * 预期：被过滤掉，不执行后续逻辑
     */
    @Test
    void testReceive_WhenBusinessTypeIsNotApiAsset_ShouldReturnEarly() {
        // Given
        detailBO.setBusinessType("NON_API_BUSINESS");

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景9：uid 为空字符串
     * 预期：返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUidIsBlank_ShouldReturnEarly() {
        // Given
        changeBO.setUid("");

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景10：uid 为 null
     * 预期：返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUidIsNull_ShouldReturnEarly() {
        // Given
        changeBO.setUid(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景11：用户不存在
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUserNotExists_ShouldReturnEarly() {
        // Given
        when(userService.isClosed(any(), any())).thenReturn(true);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).isClosed(any(), any());
        verify(userService).getListByUid(anyString());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景12：用户已注销
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUserIsCancelled_ShouldReturnEarly() {
        // Given
        userBO.setStatus(UserStatus.CLOSED);
        when(userService.isClosed(eq(TEST_UID), isNull())).thenReturn(true);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).isClosed(eq(TEST_UID), isNull());
        verify(userService).getListByUid(anyString());
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景13：非API渠道用户（用户映射列表为空）
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUserMappingListIsEmpty_ShouldReturnEarly() {
        // Given
        when(userService.getListByUid(TEST_UID)).thenReturn(Collections.emptyList());

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).getListByUid(TEST_UID);
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景14：非API渠道用户（用户映射列表为null）
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUserMappingListIsNull_ShouldReturnEarly() {
        // Given
        when(userService.getListByUid(TEST_UID)).thenReturn(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).getListByUid(TEST_UID);
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景15：正常场景 - 重资产业务（API_ASSET）
     * 预期：成功处理并调用调额通知
     */
    @Test
    void testReceive_WhenApiAssetBusiness_ShouldProcessSuccessfully() {
        // Given
        detailBO.setBusinessType("API_ASSET_" + TEST_CHANNEL);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).isClosed(any(), any());
        verify(userService).getListByUid(TEST_UID);
        verify(riskAccountOperationService).creditLimitChange(argThat(list ->
                list.size() == 1 &&
                        TEST_CHANNEL.equals(list.get(0).getChannel())
        ));
    }

    /**
     * 测试场景16：正常场景 - 轻资产业务（API_LIGHT）
     * 预期：成功处理并调用调额通知
     */
    @Test
    void testReceive_WhenApiLightBusiness_ShouldProcessSuccessfully() {
        // Given
        String assetBank = "BANK_TEST";
        detailBO.setBusinessType("API_LIGHT_" + assetBank);

        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setChannel(TEST_CHANNEL);
        creditApplyRecord.setCuid(TEST_CUID);
        creditApplyRecord.setAssetBank(assetBank);
        creditApplyRecord.setRequestSerial("test_serial_001");

        when(creditQueryService.findAcceptListByUid(TEST_UID))
                .thenReturn(Collections.singletonList(creditApplyRecord));

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).isClosed(any(), any());
        verify(userService).getListByUid(TEST_UID);
        verify(creditQueryService).findAcceptListByUid(TEST_UID);
        verify(riskAccountOperationService).creditLimitChange(argThat(list ->
                list.size() == 1 &&
                        TEST_CHANNEL.equals(list.get(0).getChannel()) &&
                        TEST_CUID.equals(list.get(0).getCuid()) &&
                        "test_serial_001".equals(list.get(0).getChannelCreditSerial())
        ));
    }

    /**
     * 测试场景17：轻资产业务 - 未找到对应的进件
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenApiLightBusinessAndCreditApplyRecordNotFound_ShouldReturnEarly() {
        // Given
        detailBO.setBusinessType("API_LIGHT_BANK_TEST");
        when(creditQueryService.findAcceptListByUid(TEST_UID)).thenReturn(Collections.emptyList());

        // When
        consumer.receive(changeBO);

        // Then
        verify(creditQueryService).findAcceptListByUid(TEST_UID);
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景18：轻资产业务 - 进件列表为 null
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenApiLightBusinessAndCreditApplyRecordListIsNull_ShouldReturnEarly() {
        // Given
        detailBO.setBusinessType("API_LIGHT_BANK_TEST");
        when(creditQueryService.findAcceptListByUid(TEST_UID)).thenReturn(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(creditQueryService).findAcceptListByUid(TEST_UID);
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景19：轻资产业务 - assetBank 为空
     * 预期：无法匹配，不设置渠道信息
     */
    @Test
    void testReceive_WhenApiLightBusinessAndAssetBankIsBlank_ShouldNotSetChannel() {
        // Given
        detailBO.setBusinessType("API_LIGHT_BANK_TEST");

        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setChannel(TEST_CHANNEL);
        creditApplyRecord.setCuid(TEST_CUID);
        creditApplyRecord.setAssetBank(""); // assetBank 为空

        when(creditQueryService.findAcceptListByUid(TEST_UID))
                .thenReturn(Collections.singletonList(creditApplyRecord));

        // When
        consumer.receive(changeBO);

        // Then
        verify(creditQueryService).findAcceptListByUid(TEST_UID);
        // 由于无法设置渠道，apiChangesDomList 为空，不会调用 creditLimitChange
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景20：轻资产业务 - businessType 不包含 assetBank
     * 预期：无法匹配，不设置渠道信息
     */
    @Test
    void testReceive_WhenApiLightBusinessAndBusinessTypeNotContainsAssetBank_ShouldNotSetChannel() {
        // Given
        detailBO.setBusinessType("API_LIGHT_BANK_A");

        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setChannel(TEST_CHANNEL);
        creditApplyRecord.setCuid(TEST_CUID);
        creditApplyRecord.setAssetBank("BANK_B"); // 不匹配

        when(creditQueryService.findAcceptListByUid(TEST_UID))
                .thenReturn(Collections.singletonList(creditApplyRecord));

        // When
        consumer.receive(changeBO);

        // Then
        verify(creditQueryService).findAcceptListByUid(TEST_UID);
        // 由于无法设置渠道，apiChangesDomList 为空，不会调用 creditLimitChange
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景21：重资产业务 - businessType 不包含任何用户渠道
     * 预期：无法匹配渠道，不设置渠道信息
     */
    @Test
    void testReceive_WhenApiAssetBusinessAndBusinessTypeNotContainsChannel_ShouldNotSetChannel() {
        // Given
        detailBO.setBusinessType("API_ASSET_OTHER_CHANNEL");

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).getListByUid(TEST_UID);
        // 由于无法设置渠道，apiChangesDomList 为空，不会调用 creditLimitChange
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景22：多个明细，部分满足条件
     * 预期：只处理满足条件的明细
     */
    @Test
    void testReceive_WhenMultipleDetailsWithPartialValid_ShouldProcessOnlyValid() {
        // Given
        RiskAccountCreditLimitChangeDetailBO validDetail = new RiskAccountCreditLimitChangeDetailBO();
        validDetail.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        validDetail.setAdjustLimit(10000);
        validDetail.setAvailableLimit(100000);

        RiskAccountCreditLimitChangeDetailBO invalidDetail1 = new RiskAccountCreditLimitChangeDetailBO();
        invalidDetail1.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        invalidDetail1.setAdjustLimit(0); // 不满足条件：adjustLimit 为 0
        invalidDetail1.setExpiredDate(null);
        invalidDetail1.setAvailableLimit(100000);

        RiskAccountCreditLimitChangeDetailBO invalidDetail2 = new RiskAccountCreditLimitChangeDetailBO();
        invalidDetail2.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        invalidDetail2.setAdjustLimit(10000);
        invalidDetail2.setAvailableLimit(0); // 不满足条件：availableLimit 为 0

        changeBO.setRiskAccountCreditLimitChangeDetailBOS(Arrays.asList(validDetail, invalidDetail1, invalidDetail2));

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountOperationService).creditLimitChange(argThat(list -> list.size() == 1));
    }

    /**
     * 测试场景23：expiredDate 不为 null 但 adjustLimit 为 0
     * 预期：满足过滤条件，继续处理
     */
    @Test
    void testReceive_WhenExpiredDateIsNotNullAndAdjustLimitIsZero_ShouldProcess() {
        // Given
        detailBO.setAdjustLimit(0);
        detailBO.setExpiredDate("2025-12-31");

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountOperationService).creditLimitChange(argThat(list -> list.size() == 1));
    }

    /**
     * 测试场景24：处理过程中抛出异常
     * 预期：捕获异常并记录日志，不向外抛出
     */
    @Test
    void testReceive_WhenExceptionThrown_ShouldCatchAndLog() {
        // Given
        when(userService.isClosed(any(), any())).thenThrow(new RuntimeException("Test exception"));

        // When
        consumer.receive(changeBO);

        // Then - 异常被捕获，不向外抛出
        verify(userService).isClosed(any(), any());
        // 后续逻辑不执行
        verify(riskAccountOperationService, never()).creditLimitChange(anyList());
    }

    /**
     * 测试场景25：多个用户映射，匹配到正确的渠道
     * 预期：成功匹配并设置渠道
     */
    @Test
    void testReceive_WhenMultipleUserMappings_ShouldMatchCorrectChannel() {
        // Given
        UserMapping userMapping1 = new UserMapping();
        userMapping1.setChannel("channel_1");

        UserMapping userMapping2 = new UserMapping();
        userMapping2.setChannel(TEST_CHANNEL);

        when(userService.getListByUid(TEST_UID)).thenReturn(Arrays.asList(userMapping1, userMapping2));

        detailBO.setBusinessType("API_ASSET_" + TEST_CHANNEL);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountOperationService).creditLimitChange(argThat(list ->
                list.size() == 1 && TEST_CHANNEL.equals(list.get(0).getChannel())
        ));
    }

    /**
     * 测试场景26：多个明细，重资产和轻资产混合
     * 预期：分别处理重资产和轻资产业务
     */
    @Test
    void testReceive_WhenMixedApiAssetAndApiLight_ShouldProcessBoth() {
        // Given
        RiskAccountCreditLimitChangeDetailBO apiAssetDetail = new RiskAccountCreditLimitChangeDetailBO();
        apiAssetDetail.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        apiAssetDetail.setAdjustLimit(10000);
        apiAssetDetail.setAvailableLimit(100000);

        String assetBank = "BANK_TEST";
        RiskAccountCreditLimitChangeDetailBO apiLightDetail = new RiskAccountCreditLimitChangeDetailBO();
        apiLightDetail.setBusinessType("API_LIGHT_" + assetBank);
        apiLightDetail.setAdjustLimit(20000);
        apiLightDetail.setAvailableLimit(200000);

        changeBO.setRiskAccountCreditLimitChangeDetailBOS(Arrays.asList(apiAssetDetail, apiLightDetail));

        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setChannel(TEST_CHANNEL);
        creditApplyRecord.setCuid(TEST_CUID);
        creditApplyRecord.setAssetBank(assetBank);
        creditApplyRecord.setRequestSerial("test_serial_001");

        when(creditQueryService.findAcceptListByUid(TEST_UID))
                .thenReturn(Collections.singletonList(creditApplyRecord));

        // When
        consumer.receive(changeBO);

        // Then
        verify(creditQueryService).findAcceptListByUid(TEST_UID);
        verify(riskAccountOperationService).creditLimitChange(argThat(list -> list.size() == 2));
    }

    /**
     * 测试场景27：验证所有依赖调用
     * 预期：正确调用所有服务
     */
    @Test
    void testReceive_ShouldCallDependenciesCorrectly() {
        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).isClosed(any(), any());
        verify(userService).getListByUid(TEST_UID);
        verify(riskAccountOperationService).creditLimitChange(anyList());
    }
}