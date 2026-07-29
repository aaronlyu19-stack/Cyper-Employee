package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrailActuator;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LendTrialServiceTest_fillLendTrialActuator_NoStaticMock {

    @InjectMocks
    private LendTrialService lendTrialService;

    @Mock
    private PricingService pricingService;

    private LendTrialApplyBO validApplyBO;
    private LendConfig validLendConfig;
    private UserPricingBO userPricingBO;
    private StagePricingBO stagePricingBO;

    @BeforeEach
    void setUp() {
        // 初始化有效请求对象 - 只包含通用属性
        validApplyBO = new LendTrialApplyBO();
        validApplyBO.setChannel("testChannel");
        validApplyBO.setUid("testUid");
        validApplyBO.setStage(12);
        validApplyBO.setUseEquityLend(Indicator.N);
        validApplyBO.setChannelSupportEquityLend(Indicator.Y);
        validApplyBO.setLendRouteSuccess(Indicator.Y);

        // 初始化有效配置
        validLendConfig = new LendConfig();
        validLendConfig.setChannelPricingUpper("0.15"); // 15%
        validApplyBO.setLendConfig(validLendConfig);

        // 初始化定价信息对象 - 但不设置stubbing
        stagePricingBO = new StagePricingBO();
        stagePricingBO.setStageNo(12);
        stagePricingBO.setFeeType("annualFeeRate");

        userPricingBO = new UserPricingBO();
        userPricingBO.setStagePricingBOList(Collections.singletonList(stagePricingBO));
    }

    @Test
    void testFillLendTrialActuator_NullInput_ReturnsNull() {
        // 此测试不需要pricingService stubbing

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(null);

        // 验证结果
        assertNull(result);
    }

    @Test
    void testFillLendTrialActuator_LendConfigNull_SetsByLE() {
        // 此测试不需要pricingService stubbing

        // 准备数据
        validApplyBO.setLendConfig(null);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_LE, result.getLendTrailActuator());
    }

    @Test
    void testFillLendTrialActuator_ChannelPricingUpperBlank_SetsByLE() {
        // 此测试不需要pricingService stubbing

        // 准备数据
        validLendConfig.setChannelPricingUpper(null);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_LE, result.getLendTrailActuator());
    }

    @Test
    void testFillLendTrialActuator_UseEquity_SetsByLE() {
        // 此测试不需要pricingService stubbing

        // 准备数据
        validApplyBO.setUseEquityLend(Indicator.Y);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_LE, result.getLendTrailActuator());
    }

    @Test
    void testFillLendTrialActuator_ChannelNotSupportEquity_SetsByLE() {
        // 此测试不需要pricingService stubbing

        // 准备数据
        validApplyBO.setChannelSupportEquityLend(Indicator.N);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_LE, result.getLendTrailActuator());
    }

    @Test
    void testFillLendTrialActuator_RouteNotSuccess_SetsBySelfWithMinRate() {
        // 仅在此测试中设置需要的stubbing
        stagePricingBO.setFeeValue(new BigDecimal("0.12")); // 12%
        when(pricingService.getUserPricingInfo("testUid", "testChannel")).thenReturn(userPricingBO);

        // 准备数据
        validApplyBO.setLendRouteSuccess(Indicator.N);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_SELF, result.getLendTrailActuator());
        assertEquals(new BigDecimal("0.120000"), result.getAnnualFeeRate());

        // 验证交互
        verify(pricingService).getUserPricingInfo("testUid", "testChannel");
    }

    @Test
    void testFillLendTrialActuator_UserRateGreaterThanChannel_SetsBySelfWithChannelRate() {
        // 仅在此测试中设置需要的stubbing
        stagePricingBO.setFeeValue(new BigDecimal("0.20")); // 20%
        when(pricingService.getUserPricingInfo("testUid", "testChannel")).thenReturn(userPricingBO);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_SELF, result.getLendTrailActuator());
        assertEquals(new BigDecimal("0.001500"), result.getAnnualFeeRate());

        // 验证交互
        verify(pricingService).getUserPricingInfo("testUid", "testChannel");
    }

    @Test
    void testFillLendTrialActuator_NormalRouteSuccess_SetsByLE() {
        // 仅在此测试中设置需要的stubbing
        stagePricingBO.setFeeValue(new BigDecimal("0.10")); // 10%
        when(pricingService.getUserPricingInfo("testUid", "testChannel")).thenReturn(userPricingBO);

        // 执行测试
        LendTrialApplyBO result = lendTrialService.fillLendTrialActuator(validApplyBO);

        // 验证结果
        assertEquals(LendTrailActuator.BY_LE, result.getLendTrailActuator());

        // 验证交互
        verify(pricingService).getUserPricingInfo("testUid", "testChannel");
    }

    @Test
    void testFillLendTrialActuator_EmptyStagePricing_ThrowsException() {
        // 仅在此测试中设置需要的stubbing
        userPricingBO.setStagePricingBOList(Collections.emptyList());
        when(pricingService.getUserPricingInfo("testUid", "testChannel")).thenReturn(userPricingBO);

        // 执行并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> lendTrialService.fillLendTrialActuator(validApplyBO));

        assertEquals(ResponseEnum.CREDIT_ACCOUNT_PRICING_NULL.getCode(), exception.getErrorCode());

        // 验证交互
        verify(pricingService).getUserPricingInfo("testUid", "testChannel");
    }
}