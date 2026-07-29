package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BizCodeServiceImplTest {

    @InjectMocks
    private BizCodeServiceImpl bizCodeService;

    @Mock
    private IMerchantIdRepository merchantIdRepository;

    @Mock
    private PaymentConfigs paymentConfigs;

    private PayChannelEnum payChannelEnum = PayChannelEnum.ALLINPAY;
    private String merchId = "testMerchId";
    private String merchantSubject = "testMerchantSubject";
    private String inputCollaborativeEntity = "testCollaborativeEntity";

    @BeforeEach
    public void setUp() {
        // 清除之前的Mock配置
        reset(merchantIdRepository, paymentConfigs);
    }

    @Test
    public void testIsMatchCollaborativeEntity_InputIsNull_ShouldReturnTrue() {
        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity(null, payChannelEnum, merchId);

        // 验证结果
        assertTrue(result);

        // 验证没有调用依赖
        verifyNoInteractions(merchantIdRepository, paymentConfigs);
    }

    @Test
    public void testIsMatchCollaborativeEntity_InputIsEmpty_ShouldReturnTrue() {
        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity("", payChannelEnum, merchId);

        // 验证结果
        assertTrue(result);

        // 验证没有调用依赖
        verifyNoInteractions(merchantIdRepository, paymentConfigs);
    }

    @Test
    public void testIsMatchCollaborativeEntity_MerchantIdInfoIsNull_ShouldReturnTrue() {
        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(null);

        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);

        // 验证结果
        assertTrue(result);

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verifyNoInteractions(paymentConfigs);
    }

    @Test
    public void testIsMatchCollaborativeEntity_MerchantSubjectIsNull_ShouldReturnTrue() {
        // 准备测试数据
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setMerchantSubject(null);

        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(merchantIdInfo);

        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);

        // 验证结果
        assertTrue(result);

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verifyNoInteractions(paymentConfigs);
    }

    @Test
    public void testIsMatchCollaborativeEntity_MerchantSubjectIsEmpty_ShouldReturnTrue() {
        // 准备测试数据
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setMerchantSubject("");

        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(merchantIdInfo);

        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);

        // 验证结果
        assertTrue(result);

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verifyNoInteractions(paymentConfigs);
    }

    @Test
    public void testIsMatchCollaborativeEntity_LenderCollaborativeListIsEmpty_ShouldThrowException() {
        // 准备测试数据
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setMerchantSubject(merchantSubject);

        Map<String, List<String>> merchantLenderCollaborativeMappingConfig = new HashMap<>();
        merchantLenderCollaborativeMappingConfig.put(merchantSubject, Collections.emptyList());

        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(merchantIdInfo);
        when(paymentConfigs.getMerchantLenderCollaborativeMappingConfig()).thenReturn(merchantLenderCollaborativeMappingConfig);

        // 执行测试并验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);
        });

        // 验证异常消息包含预期内容
        String expectedMessage = ErrorRspCodeEnum.CONFIG_ERROR_MERCHANT_LENDER_COLLABORATIVE_MAPPING_CONFIG.getMsg();
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verify(paymentConfigs).getMerchantLenderCollaborativeMappingConfig();
    }

    @Test
    public void testIsMatchCollaborativeEntity_MappingConfigDoesNotContainMerchantSubject_ShouldThrowException() {
        // 准备测试数据
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setMerchantSubject(merchantSubject);

        Map<String, List<String>> merchantLenderCollaborativeMappingConfig = new HashMap<>();
        // 不包含merchantSubject

        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(merchantIdInfo);
        when(paymentConfigs.getMerchantLenderCollaborativeMappingConfig()).thenReturn(merchantLenderCollaborativeMappingConfig);

        // 执行测试并验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);
        });

        // 验证异常消息包含预期内容
        String expectedMessage = ErrorRspCodeEnum.CONFIG_ERROR_MERCHANT_LENDER_COLLABORATIVE_MAPPING_CONFIG.getMsg();
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verify(paymentConfigs).getMerchantLenderCollaborativeMappingConfig();
    }

    @Test
    public void testIsMatchCollaborativeEntity_LenderCollaborativeListContainsMerchantSubject_ShouldReturnTrue() {
        // 准备测试数据
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setMerchantSubject(merchantSubject);

        Map<String, List<String>> merchantLenderCollaborativeMappingConfig = new HashMap<>();
        merchantLenderCollaborativeMappingConfig.put(merchantSubject, Lists.newArrayList(merchantSubject));

        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(merchantIdInfo);
        when(paymentConfigs.getMerchantLenderCollaborativeMappingConfig()).thenReturn(merchantLenderCollaborativeMappingConfig);

        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);

        // 验证结果
        assertTrue(result);

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verify(paymentConfigs).getMerchantLenderCollaborativeMappingConfig();
    }

    @Test
    public void testIsMatchCollaborativeEntity_LenderCollaborativeListDoesNotContainMerchantSubject_ShouldReturnFalse() {
        // 准备测试数据
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setMerchantSubject(merchantSubject);

        Map<String, List<String>> merchantLenderCollaborativeMappingConfig = new HashMap<>();
        merchantLenderCollaborativeMappingConfig.put(merchantSubject, Lists.newArrayList("otherSubject"));

        // 配置Mock行为
        when(merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId)).thenReturn(merchantIdInfo);
        when(paymentConfigs.getMerchantLenderCollaborativeMappingConfig()).thenReturn(merchantLenderCollaborativeMappingConfig);

        // 执行测试
        boolean result = bizCodeService.isMatchCollaborativeEntity(inputCollaborativeEntity, payChannelEnum, merchId);

        // 验证结果
        assertFalse(result);

        // 验证交互
        verify(merchantIdRepository).getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        verify(paymentConfigs).getMerchantLenderCollaborativeMappingConfig();
    }

}
