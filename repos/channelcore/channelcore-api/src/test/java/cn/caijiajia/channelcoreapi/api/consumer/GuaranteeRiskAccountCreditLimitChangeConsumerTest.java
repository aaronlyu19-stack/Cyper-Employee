package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.api.controller.zhx.ZhxApiService;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteeCreditLimitAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteeCreditLimitAdjustmentMsg.CreditLimitChangesDom;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * GuaranteeRiskAccountCreditLimitChangeConsumer的单元测试类
 *
 * @author wangtaotao
 */
@ExtendWith(MockitoExtension.class)
class GuaranteeRiskAccountCreditLimitChangeConsumerTest {

    @Mock
    private UserService userService;

    @Mock
    private ZhxApiService zhxApiService;

    @InjectMocks
    private GuaranteeRiskAccountCreditLimitChangeConsumer guaranteeRiskAccountCreditLimitChangeConsumer;

    private GuaranteeCreditLimitAdjustmentMsg mockMessage;
    private CreditLimitChangesDom mockCreditLimitChangesDom;
    private UserBO mockUserBO;
    private UserMapping mockUserMapping;
    private AccountAdjustBO mockAccountAdjustBO;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        mockMessage = new GuaranteeCreditLimitAdjustmentMsg();
        mockMessage.setAdjustType(GuaranteeCreditLimitAdjustmentMsg.AdjustType.LIMIT_CHANGE.name());
        mockMessage.setUid("test_uid");

        mockCreditLimitChangesDom = new CreditLimitChangesDom();
        mockCreditLimitChangesDom.setAdjustCreditLimit(1000);
        mockCreditLimitChangesDom.setBusinessType("ZHX_API_CREDIT_GUARANTEE_TYPE");
        mockCreditLimitChangesDom.setNodeCode("test_node_code_channel1");
        
        mockUserBO = new UserBO();
        mockUserBO.setStatus(UserStatus.NO_PASSWORD);

        mockUserMapping = new UserMapping();
        mockUserMapping.setChannel("channel1");
        mockUserMapping.setUid("test_uid");

        mockAccountAdjustBO = new AccountAdjustBO();
    }

    @Test
    void testReceive_whenAdjustTypeNotLimitChange_thenIgnore() {
        // 准备数据
        mockMessage.setAdjustType("OTHER_TYPE");

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenCreditLimitChangesDomListEmpty_thenIgnore() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList());

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenNoQualifiedChangesDom_thenIgnore() {
        // 准备数据 - 调整额度为0
        mockCreditLimitChangesDom.setAdjustCreditLimit(0);
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenBusinessTypeNotStartWithZhxApiCreditGuarantee_thenIgnore() {
        // 准备数据
        mockCreditLimitChangesDom.setBusinessType("OTHER_TYPE");
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenUidIsBlank_thenIgnore() {
        // 准备数据
        mockMessage.setUid("");
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenUserIsClosed_thenIgnore() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        when(userService.isClosed("test_uid", "channel1")).thenReturn(true);

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verify(userService).isClosed("test_uid", "channel1");
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenNoUserMappings_thenIgnore() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList());

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenNoChannelFound_thenIgnore() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        // 修改nodeCode使其不包含channel1
        mockCreditLimitChangesDom.setNodeCode("different_node_code");

        // 执行测试
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenNormalCase_thenProcessSuccessfully() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        when(userService.isClosed("test_uid", "channel1")).thenReturn(false);

        // 模拟静态方法调用
        try (MockedStatic<RiskAccountMapping> mockedStatic = mockStatic(RiskAccountMapping.class)) {
            mockedStatic.when(() -> RiskAccountMapping.INSTANCE.convertAccountAdjustBO(any(CreditLimitChangesDom.class), any(GuaranteeCreditLimitAdjustmentMsg.class)))
                    .thenReturn(mockAccountAdjustBO);

            // 执行测试
            guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

            // 验证
            verify(userService).getListByUid("test_uid");
            verify(userService).isClosed("test_uid", "channel1");
            verify(zhxApiService).accountAdjustApply(anyList());
        }
    }

    @Test
    void testReceive_whenMultipleChannelsAndChangesDom_thenProcessAll() {
        // 准备数据
        CreditLimitChangesDom dom1 = new CreditLimitChangesDom();
        dom1.setAdjustCreditLimit(1000);
        dom1.setBusinessType("ZHX_API_CREDIT_GUARANTEE_TYPE");
        dom1.setNodeCode("test_node_code_channel1");

        CreditLimitChangesDom dom2 = new CreditLimitChangesDom();
        dom2.setAdjustCreditLimit(2000);
        dom2.setBusinessType("ZHX_API_CREDIT_GUARANTEE_TYPE");
        dom2.setNodeCode("test_node_code_channel2");

        UserMapping mapping2 = new UserMapping();
        mapping2.setChannel("channel2");
        mapping2.setUid("test_uid");

        mockMessage.setCreditLimitChangesDoms(Arrays.asList(dom1, dom2));
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping, mapping2));
        when(userService.isClosed("test_uid", "channel1")).thenReturn(false);
        when(userService.isClosed("test_uid", "channel2")).thenReturn(false);

        // 模拟静态方法调用
        try (MockedStatic<RiskAccountMapping> mockedStatic = mockStatic(RiskAccountMapping.class)) {
            mockedStatic.when(() -> RiskAccountMapping.INSTANCE.convertAccountAdjustBO(any(CreditLimitChangesDom.class), any(GuaranteeCreditLimitAdjustmentMsg.class)))
                    .thenReturn(mockAccountAdjustBO);

            // 执行测试
            guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

            // 验证
            verify(zhxApiService).accountAdjustApply(anyList());
            verify(userService).isClosed("test_uid", "channel1");
            verify(userService).isClosed("test_uid", "channel2");
        }
    }

    @Test
    void testReceive_whenExceptionOccurs_thenLogError() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));
        when(userService.getListByUid("test_uid")).thenThrow(new RuntimeException("Test exception"));

        // 执行测试 - 不应该抛出异常
        guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getListByUid("test_uid");
        verifyNoInteractions(zhxApiService);
    }

    @Test
    void testReceive_whenProcessingExceptionOccurs_thenLogError() {
        // 准备数据
        mockMessage.setCreditLimitChangesDoms(Arrays.asList(mockCreditLimitChangesDom));
        when(userService.getUserInfoUidAndChannel("test_uid", "test_channel")).thenReturn(mockUserBO);
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));

        // 模拟静态方法调用抛出异常
        try (MockedStatic<RiskAccountMapping> mockedStatic = mockStatic(RiskAccountMapping.class)) {
            mockedStatic.when(() -> RiskAccountMapping.INSTANCE.convertAccountAdjustBO(any(CreditLimitChangesDom.class), any(GuaranteeCreditLimitAdjustmentMsg.class)))
                    .thenThrow(new RuntimeException("Mapping exception"));

            // 执行测试 - 不应该抛出异常
            guaranteeRiskAccountCreditLimitChangeConsumer.receive(mockMessage);

            // 验证
            verify(userService).getUserInfoUidAndChannel("test_uid", "test_channel");
            verify(userService).getListByUid("test_uid");
            verifyNoInteractions(zhxApiService);
        }
    }
}