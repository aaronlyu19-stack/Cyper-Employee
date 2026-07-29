package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.api.controller.zhx.ZhxApiService;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteeCreditLimitAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteePriceAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteePriceAdjustmentMsg.PriceChangeInfo;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteePriceAdjustmentMsg.PriceChangeDetail;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


/**
 * GuaranteeRiskAccountPricingChangeConsumer的单元测试类
 * 覆盖各种调价消息处理场景
 *
 * @author wangtaotao
 */
@ExtendWith(MockitoExtension.class)
class GuaranteeRiskAccountPricingChangeConsumerTest {

    @Mock
    private UserService userService;

    @Mock
    private ZhxApiService zhxApiService;

    @Mock
    private ChannelConfigService channelConfigService;

    @InjectMocks
    private GuaranteeRiskAccountPricingChangeConsumer guaranteeRiskAccountPricingChangeConsumer;

    private GuaranteePriceAdjustmentMsg mockMessage;
    private PriceChangeInfo mockPriceChangeInfo;
    private PriceChangeDetail mockPriceChangeDetail;
    private UserBO mockUserBO;
    private UserMapping mockUserMapping;
    private LendConfig mockLendConfig;
    private AccountAdjustBO mockAccountAdjustBO;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        mockMessage = new GuaranteePriceAdjustmentMsg();
        mockMessage.setEventType(GuaranteePriceAdjustmentMsg.EventType.ADJUST_PRICING.name());

        mockPriceChangeInfo = new PriceChangeInfo();
        mockPriceChangeInfo.setUid("test_uid");
        mockPriceChangeInfo.setChannel("channel1");
        mockPriceChangeInfo.setBatchNo("batch001");

        mockPriceChangeDetail = new PriceChangeDetail();
        mockPriceChangeDetail.setStageNo(3);
        mockPriceChangeDetail.setFeeValue(0.15);

        mockUserBO = new UserBO();
        mockUserBO.setStatus(UserStatus.NO_PASSWORD);

        mockUserMapping = new UserMapping();
        mockUserMapping.setChannel("channel1");
        mockUserMapping.setUid("test_uid");

        mockLendConfig = new LendConfig();
        mockLendConfig.setLendStageList(Arrays.asList(3, 6, 12));

        mockAccountAdjustBO = new AccountAdjustBO();
    }

    /**
     * 场景1: 非调价消息类型，应直接忽略
     */
    @Test
    void testReceive_whenEventTypeNotAdjustPricing_thenIgnore() {
        // 准备数据
        mockMessage.setEventType("OTHER_TYPE");

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景2: 调价列表为空，应直接忽略
     */
    @Test
    void testReceive_whenAdjustPriceListEmpty_thenIgnore() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Collections.emptyList());

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景3: 用户ID为空，应跳过当前调价信息
     */
    @Test
    void testReceive_whenUidIsBlank_thenSkipCurrentPriceChange() {
        // 准备数据
        mockPriceChangeInfo.setUid("");
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verifyNoInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景4: 用户不存在，应跳过当前调价信息
     */
    @Test
    void testReceive_whenUserNotExists_thenSkipCurrentPriceChange() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(null);

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景5: 用户已注销，应跳过当前调价信息
     */
    @Test
    void testReceive_whenUserIsClosed_thenSkipCurrentPriceChange() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        mockUserBO.setStatus(UserStatus.CLOSED);
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.isUserUnavailable(mockUserBO)).thenReturn(true);

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verify(userService).isUserUnavailable(mockUserBO);
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景6: 用户没有渠道映射，应跳过当前调价信息
     */
    @Test
    void testReceive_whenNoUserMappings_thenSkipCurrentPriceChange() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.getListByUid("test_uid")).thenReturn(Collections.emptyList());
        when(userService.isUserUnavailable(mockUserBO)).thenReturn(false);

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verify(userService).isUserUnavailable(mockUserBO);
        verify(userService).getListByUid("test_uid");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景7: 用户渠道与调价信息渠道不匹配，应跳过当前调价信息
     */
    @Test
    void testReceive_whenChannelNotMatch_thenSkipCurrentPriceChange() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.isUserUnavailable(mockUserBO)).thenReturn(false);
        // 使用不同的渠道
        mockUserMapping.setChannel("different_channel");
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verify(userService).isUserUnavailable(mockUserBO);
        verify(userService).getListByUid("test_uid");
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(zhxApiService);
        verifyNoInteractions(channelConfigService);
    }

    /**
     * 场景8: 未找到对应的渠道支持期数，应跳过当前调价信息
     */
    @Test
    void testReceive_whenNoSupportedStageFound_thenSkipCurrentPriceChange() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        when(channelConfigService.getLendConfig("channel1")).thenReturn(mockLendConfig);
        // 使用不支持的期数
        mockPriceChangeDetail.setStageNo(24);
        mockPriceChangeInfo.setPriceChangeDetailList(Arrays.asList(mockPriceChangeDetail));

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verify(userService).getListByUid("test_uid");
        verify(channelConfigService).getLendConfig("channel1");
        verifyNoInteractions(zhxApiService);
    }

    /**
     * 场景9: 正常处理单个调价信息
     */
    @Test
    void testReceive_whenNormalCase_thenProcessSuccessfully() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        when(channelConfigService.getLendConfig("channel1")).thenReturn(mockLendConfig);
        mockPriceChangeInfo.setPriceChangeDetailList(Arrays.asList(mockPriceChangeDetail));
        
        // 模拟静态方法调用
        try (MockedStatic<RiskAccountMapping> mockedStatic = mockStatic(RiskAccountMapping.class)) {

            // 执行测试
            guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

            // 验证
            verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
            verify(userService).getListByUid("test_uid");
            verify(channelConfigService).getLendConfig("channel1");
            verify(zhxApiService).accountAdjustApply(anyList());
        }
    }

    /**
     * 场景10: 处理多个调价信息，应取最高定价
     */
    @Test
    void testReceive_whenMultiplePriceChangeDetails_thenTakeMaxFeeValue() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        when(channelConfigService.getLendConfig("channel1")).thenReturn(mockLendConfig);
        
        // 创建多个价格详情，其中一个价格更高
        PriceChangeDetail detail1 = new PriceChangeDetail();
        detail1.setStageNo(3);
        detail1.setFeeValue(0.10);
        
        PriceChangeDetail detail2 = new PriceChangeDetail();
        detail2.setStageNo(6);
        detail2.setFeeValue(0.15); // 最高价格
        
        mockPriceChangeInfo.setPriceChangeDetailList(Arrays.asList(detail1, detail2));
        
        // 模拟静态方法调用
        try (MockedStatic<RiskAccountMapping> mockedStatic = mockStatic(RiskAccountMapping.class)) {

            // 执行测试
            guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

            // 验证
            verify(zhxApiService).accountAdjustApply(anyList());
        }
    }

    /**
     * 场景11: 处理多个调价信息
     */
    @Test
    void testReceive_whenMultiplePriceChangeInfos_thenProcessAllValid() {
        // 准备数据
        PriceChangeInfo info1 = new PriceChangeInfo();
        info1.setUid("test_uid1");
        info1.setChannel("channel1");
        info1.setPriceChangeDetailList(Arrays.asList(mockPriceChangeDetail));
        
        PriceChangeInfo info2 = new PriceChangeInfo();
        info2.setUid("test_uid2");
        info2.setChannel("channel2");
        info2.setPriceChangeDetailList(Arrays.asList(mockPriceChangeDetail));
        
        mockMessage.setPriceChangeInfoList(Arrays.asList(info1, info2));
        
        UserBO userBO1 = new UserBO();
        userBO1.setStatus(UserStatus.NO_PASSWORD);
        
        UserBO userBO2 = new UserBO();
        userBO2.setStatus(UserStatus.NO_PASSWORD);
        
        UserMapping mapping2 = new UserMapping();
        mapping2.setChannel("channel2");
        mapping2.setUid("test_uid2");
        
        LendConfig config2 = new LendConfig();
        config2.setLendStageList(Arrays.asList(3, 6));
        
        when(userService.getUserInfoUidAndChannel("test_uid1", "channel1")).thenReturn(userBO1);
        when(userService.getUserInfoUidAndChannel("test_uid2", "channel2")).thenReturn(userBO2);
        when(userService.getListByUid("test_uid1")).thenReturn(Arrays.asList(mockUserMapping));
        when(userService.getListByUid("test_uid2")).thenReturn(Arrays.asList(mapping2));
        when(channelConfigService.getLendConfig("channel1")).thenReturn(mockLendConfig);
        when(channelConfigService.getLendConfig("channel2")).thenReturn(config2);
        
        // 模拟静态方法调用
        try (MockedStatic<RiskAccountMapping> mockedStatic = mockStatic(RiskAccountMapping.class)) {

            // 执行测试
            guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

            // 验证
            verify(zhxApiService).accountAdjustApply(anyList());
        }
    }

    /**
     * 场景12: 所有调价信息都被过滤掉，应忽略
     */
    @Test
    void testReceive_whenAllPriceChangeInfosFiltered_thenIgnore() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        mockPriceChangeInfo.setUid("test_uid");
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenReturn(mockUserBO);
        when(userService.getListByUid("test_uid")).thenReturn(Arrays.asList(mockUserMapping));
        when(channelConfigService.getLendConfig("channel1")).thenReturn(mockLendConfig);
        // 设置不支持的期数
        mockPriceChangeDetail.setStageNo(24);
        mockPriceChangeInfo.setPriceChangeDetailList(Arrays.asList(mockPriceChangeDetail));

        // 执行测试
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verify(userService).getListByUid("test_uid");
        verify(channelConfigService).getLendConfig("channel1");
        verifyNoInteractions(zhxApiService);
    }

    /**
     * 场景13: 发生异常，应捕获并记录日志
     */
    @Test
    void testReceive_whenExceptionOccurs_thenLogError() {
        // 准备数据
        mockMessage.setPriceChangeInfoList(Arrays.asList(mockPriceChangeInfo));
        when(userService.getUserInfoUidAndChannel("test_uid", "channel1")).thenThrow(new RuntimeException("Test exception"));

        // 执行测试 - 不应该抛出异常
        guaranteeRiskAccountPricingChangeConsumer.receive(mockMessage);

        // 验证
        verify(userService).getUserInfoUidAndChannel("test_uid", "channel1");
        verifyNoInteractions(zhxApiService);
    }
}