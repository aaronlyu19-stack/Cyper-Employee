package cn.caijiajia.channelcoreapi.consumer;

import cn.caijiajia.channelcoreapi.api.consumer.RiskAccountBlockCodeChangeConsumer;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeChangeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;

/**
 * RiskAccountBlockCodeChangeConsumer#receive 方法单元测试
 *
 * @author liuchenglong
 * @date 2025/11/04
 */
@ExtendWith(MockitoExtension.class)
class RiskAccountBlockCodeChangeConsumerTest {

    @InjectMocks
    private RiskAccountBlockCodeChangeConsumer consumer;

    @Mock
    private UserService userService;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;

    @Mock
    private RiskAccountService riskAccountService;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_CHANNEL = "test_channel";
    private static final String TEST_CUID = "test_cuid_001";
    private static final String TEST_BUSINESS_TYPE = "API_ASSET_TEST";

    private RiskAccountBlockCodeChangeBO changeBO;
    private UserBO userBO;
    private UserMapping userMapping;
    private RiskAccountLimitBO riskAccountLimitBO;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        changeBO = new RiskAccountBlockCodeChangeBO();
        changeBO.setOperateType(RiskAccountBlockCodeChangeConsumer.BLOCKED_OPERATE_TYPE_ADD);
        changeBO.setUid(TEST_UID);

        userBO = new UserBO();
        userBO.setUid(TEST_UID);
        userBO.setStatus(null); // status 为 null 表示用户有效

        userMapping = new UserMapping();
        userMapping.setUid(TEST_UID);
        userMapping.setChannel(TEST_CHANNEL);
        userMapping.setCuid(TEST_CUID);

        riskAccountLimitBO = new RiskAccountLimitBO();
        riskAccountLimitBO.setBusinessType(TEST_BUSINESS_TYPE);

        // 默认 mock 行为（使用 lenient 避免 UnnecessaryStubbingException）
        lenient().when(userService.getUserInfoUidAndChannel(any(), any())).thenReturn(userBO);
        lenient().when(userService.isUserUnavailable(any(UserBO.class))).thenReturn(false);
        lenient().when(userService.getListByUid(TEST_UID)).thenReturn(Collections.singletonList(userMapping));
    }

    /**
     * 测试场景1：未知的管制码操作类型
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenOperateTypeIsUnknown_ShouldReturnEarly() {
        // Given
        changeBO.setOperateType("UNKNOWN_TYPE");

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景2：操作类型为 ADD
     * 预期：正常处理
     */
    @Test
    void testReceive_WhenOperateTypeIsAdd_ShouldProcess() {
        // Given
        changeBO.setOperateType(RiskAccountBlockCodeChangeConsumer.BLOCKED_OPERATE_TYPE_ADD);
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountOperationService).blockCodeChange(any(RiskAccountBlockCodeChangeBO.class));
    }

    /**
     * 测试场景3：操作类型为 DELETE
     * 预期：正常处理
     */
    @Test
    void testReceive_WhenOperateTypeIsDelete_ShouldProcess() {
        // Given
        changeBO.setOperateType(RiskAccountBlockCodeChangeConsumer.BLOCKED_OPERATE_TYPE_DELETE);
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountOperationService).blockCodeChange(any(RiskAccountBlockCodeChangeBO.class));
    }

    /**
     * 测试场景4：用户ID为空
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUidIsBlank_ShouldReturnEarly() {
        // Given
        changeBO.setUid("");

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景5：用户ID为null
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUidIsNull_ShouldReturnEarly() {
        // Given
        changeBO.setUid(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService, never()).getUserInfoUidAndChannel(any(), any());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景6：用户不存在
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUserNotExists_ShouldReturnEarly() {
        // Given
        when(userService.getUserInfoUidAndChannel(any(), any())).thenReturn(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).getUserInfoUidAndChannel(any(), any());
        verify(userService, never()).getListByUid(anyString());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景7：用户已注销
     * 预期：记录警告日志并返回，不执行后续逻辑
     */
    @Test
    void testReceive_WhenUserIsCancelled_ShouldReturnEarly() {
        // Given
        userBO.setStatus(UserStatus.CLOSED);
        when(userService.isUserUnavailable(userBO)).thenReturn(true);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).getUserInfoUidAndChannel(any(), any());
        verify(userService).isUserUnavailable(userBO);
        verify(userService, never()).getListByUid(anyString());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景8：非API渠道用户（用户映射列表为空）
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
        verify(riskAccountService, never()).queryRiskAccountLimit(anyString(), anyString());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景9：非API渠道用户（用户映射列表为null）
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
        verify(riskAccountService, never()).queryRiskAccountLimit(anyString(), anyString());
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景10：无额度账户
     * 预期：跳过该用户映射，继续处理下一个
     */
    @Test
    void testReceive_WhenRiskAccountLimitIsNull_ShouldContinue() {
        // Given
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景11：正常场景 - 单个用户映射
     * 预期：成功处理并调用管制码通知
     */
    @Test
    void testReceive_WhenSingleUserMapping_ShouldProcessSuccessfully() {
        // Given
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);

        // When
        consumer.receive(changeBO);

        // Then
        verify(userService).getUserInfoUidAndChannel(any(), any());
        verify(userService).isUserUnavailable(any(UserBO.class));
        verify(userService).getListByUid(TEST_UID);
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(riskAccountOperationService).blockCodeChange(argThat(bo ->
                TEST_CHANNEL.equals(bo.getChannel()) &&
                        TEST_CUID.equals(bo.getCuid()) &&
                        TEST_BUSINESS_TYPE.equals(bo.getBusinessType())
        ));
    }

    /**
     * 测试场景12：正常场景 - 多个用户映射
     * 预期：处理所有用户映射并调用多次管制码通知
     */
    @Test
    void testReceive_WhenMultipleUserMappings_ShouldProcessAll() {
        // Given
        UserMapping userMapping2 = new UserMapping();
        userMapping2.setUid(TEST_UID);
        userMapping2.setChannel("test_channel_2");
        userMapping2.setCuid("test_cuid_002");

        RiskAccountLimitBO riskAccountLimitBO2 = new RiskAccountLimitBO();
        riskAccountLimitBO2.setBusinessType("API_ASSET_TEST_2");

        when(userService.getListByUid(TEST_UID)).thenReturn(Arrays.asList(userMapping, userMapping2));
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);
        when(riskAccountService.queryRiskAccountLimit("test_channel_2", TEST_UID)).thenReturn(riskAccountLimitBO2);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(riskAccountService).queryRiskAccountLimit("test_channel_2", TEST_UID);
        verify(riskAccountOperationService, times(2)).blockCodeChange(any(RiskAccountBlockCodeChangeBO.class));
    }

    /**
     * 测试场景13：部分用户映射无额度账户
     * 预期：只处理有额度账户的用户映射
     */
    @Test
    void testReceive_WhenSomeUserMappingsHaveNoAccount_ShouldProcessOnlyValid() {
        // Given
        UserMapping userMapping2 = new UserMapping();
        userMapping2.setUid(TEST_UID);
        userMapping2.setChannel("test_channel_2");
        userMapping2.setCuid("test_cuid_002");

        when(userService.getListByUid(TEST_UID)).thenReturn(Arrays.asList(userMapping, userMapping2));
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);
        when(riskAccountService.queryRiskAccountLimit("test_channel_2", TEST_UID)).thenReturn(null);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountService).queryRiskAccountLimit(TEST_CHANNEL, TEST_UID);
        verify(riskAccountService).queryRiskAccountLimit("test_channel_2", TEST_UID);
        verify(riskAccountOperationService, times(1)).blockCodeChange(any(RiskAccountBlockCodeChangeBO.class));
    }

    /**
     * 测试场景14：处理过程中抛出异常
     * 预期：捕获异常并记录日志，不向外抛出
     */
    @Test
    void testReceive_WhenExceptionThrown_ShouldCatchAndLog() {
        // Given
        when(userService.getUserInfoUidAndChannel(any(), any())).thenThrow(new RuntimeException("Test exception"));

        // When
        consumer.receive(changeBO);

        // Then - 异常被捕获，不向外抛出
        verify(userService).getUserInfoUidAndChannel(any(), any());
        // 后续逻辑不执行
        verify(riskAccountOperationService, never()).blockCodeChange(any());
    }

    /**
     * 测试场景15：验证属性设置的正确性
     * 预期：复制的BO中正确设置了channel、cuid和businessType
     */
    @Test
    void testReceive_ShouldSetPropertiesCorrectly() {
        // Given
        when(riskAccountService.queryRiskAccountLimit(TEST_CHANNEL, TEST_UID)).thenReturn(riskAccountLimitBO);

        // When
        consumer.receive(changeBO);

        // Then
        verify(riskAccountOperationService).blockCodeChange(argThat(bo ->
                TEST_CHANNEL.equals(bo.getChannel()) &&
                        TEST_CUID.equals(bo.getCuid()) &&
                        TEST_BUSINESS_TYPE.equals(bo.getBusinessType())
        ));
    }
}