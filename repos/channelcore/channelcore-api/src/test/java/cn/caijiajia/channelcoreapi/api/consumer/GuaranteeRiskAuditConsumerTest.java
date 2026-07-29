package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.mq.riskbizcore.GuaranteeRiskAuditResultMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskbizcore.GuaranteeRiskAuditResultMsg.AuditResult;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * GuaranteeRiskAuditConsumer的单元测试类
 *
 * @author wangtaotao
 */
@ExtendWith(MockitoExtension.class)
class GuaranteeRiskAuditConsumerTest {

    @Mock
    private UserService userService;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;

    @InjectMocks
    private GuaranteeRiskAuditConsumer guaranteeRiskAuditConsumer;

    private GuaranteeRiskAuditResultMsg mockMessage;
    private UserBO mockUserBO;
    private UserMapping mockUserMapping;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        mockMessage = new GuaranteeRiskAuditResultMsg();
        mockMessage.setRiskType(GuaranteeRiskAuditResultMsg.RiskType.TOB_RD_AL.name());
        mockMessage.setUid("test_uid");
        mockMessage.setBizSerialNo("test_biz_serial_no");

        mockMessage.setResult(AuditResult.PASS);

        mockUserBO = new UserBO();
        mockUserBO.setStatus(UserStatus.NO_PASSWORD);

        mockUserMapping = new UserMapping();
        mockUserMapping.setChannel("test_channel");
        mockUserMapping.setUid("test_uid");
    }

    @Test
    void testReceive_whenRiskTypeNotTobRdAl_thenIgnore() {
        // 准备数据
        mockMessage.setRiskType("OTHER_TYPE");

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenResultIsNull_thenIgnore() {
        // 准备数据
        mockMessage.setResult(null);

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenUidIsBlank_thenIgnore() {
        // 准备数据
        mockMessage.setUid("");

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenUserNotExists_thenIgnore() {
        // 准备数据
        when(userService.getListByUid("test_uid")).thenReturn(null);

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenUserIsClosed_thenIgnore() {
        // 准备数据
        List<UserMapping> userMappings = Arrays.asList(mockUserMapping);
        when(userService.getListByUid("test_uid")).thenReturn(userMappings);
        when(userService.isClosed("test_uid", "test_channel")).thenReturn(true);

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verify(userService).isClosed("test_uid", "test_channel");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenNoUserMappings_thenIgnore() {
        // 准备数据
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList());

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenNormalCase_thenProcessSuccessfully() {
        // 准备数据
        List<UserMapping> userMappings = Arrays.asList(mockUserMapping);
        when(userService.getListByUid("test_uid")).thenReturn(userMappings);
        when(userService.isClosed("test_uid", "test_channel")).thenReturn(false);

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verify(userService).isClosed("test_uid", "test_channel");
        verify(riskAccountOperationService, times(2)).updateRiskAccountOperationStatus(any(AccountAdjustBO.class));
    }

    @Test
    void testReceive_whenMultipleChannels_thenProcessAllChannels() {
        // 准备数据
        UserMapping mapping1 = new UserMapping();
        mapping1.setChannel("channel1");
        mapping1.setUid("test_uid");

        UserMapping mapping2 = new UserMapping();
        mapping2.setChannel("channel2");
        mapping2.setUid("test_uid");

        List<UserMapping> userMappings = Arrays.asList(mapping1, mapping2);
        when(userService.getListByUid("test_uid")).thenReturn(userMappings);
        when(userService.isClosed("test_uid", "channel1")).thenReturn(false);
        when(userService.isClosed("test_uid", "channel2")).thenReturn(false);

        // 执行测试
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证 - 每个渠道调用两次（调额和调价）
        verify(riskAccountOperationService, times(4)).updateRiskAccountOperationStatus(any(AccountAdjustBO.class));
    }

    @Test
    void testReceive_whenExceptionOccurs_thenLogError() {
        // 准备数据
        when(userService.getListByUid("test_uid")).thenThrow(new RuntimeException("Test exception"));

        // 执行测试 - 不应该抛出异常
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verifyNoInteractions(riskAccountOperationService);
    }

    @Test
    void testReceive_whenProcessingExceptionOccurs_thenLogError() {
        // 准备数据
        List<UserMapping> userMappings = Arrays.asList(mockUserMapping);
        when(userService.getListByUid("test_uid")).thenReturn(userMappings);
        when(userService.isClosed("test_uid", "test_channel")).thenThrow(new RuntimeException("Processing exception"));

        // 执行测试 - 不应该抛出异常
        guaranteeRiskAuditConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verify(userService).isClosed("test_uid", "test_channel");
        verifyNoInteractions(riskAccountOperationService);
    }
}