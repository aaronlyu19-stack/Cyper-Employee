package cn.caijiajia.channelcoreapi.service.credit;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * CreditQueryService 单元测试类
 */
@ExtendWith(MockitoExtension.class)
public class CreditQueryServiceTest {

    private final String channel = "test";
    private final String uid = "123";
    @InjectMocks
    private CreditQueryService creditQueryService;
    @Mock
    private RiskAccountService riskAccountService;
    @Mock
    private UserService userService;
    @Mock
    private PricingService pricingService;
    @Mock
    private ChannelConfigService channelConfigService;
    @Mock
    private LendCheckService lendCheckService;
    @Mock
    private ConfigUtil configUtil;

    @Test
    public void testQueryCreditLimit_RiskAccountIsNull_ThrowsException() {
        // Arrange
        when(riskAccountService.queryRiskAccountLimit(channel, uid)).thenReturn(null);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(new UserPricingBO());
        when(userService.getUserInfoUidAndChannel(uid, channel)).thenReturn(new UserBO());

        // Act & Assert
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            creditQueryService.queryCreditLimit(channel, uid);
        });
        assertEquals(ResponseEnum.USER_NO_CREDIT.getCode(), exception.getCode());

        // Verify
        verify(riskAccountService, times(1)).queryRiskAccountLimit(channel, uid);
        verify(pricingService, times(1)).getUserPricingInfo(uid, channel);
        verify(userService, times(1)).getUserInfoUidAndChannel(uid, channel);
    }

    @Test
    public void testQueryCreditLimit_UserPricingIsNull_ThrowsException() {
        // Arrange
        when(riskAccountService.queryRiskAccountLimit(channel, uid)).thenReturn(new RiskAccountLimitBO());
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(null);
        when(userService.getUserInfoUidAndChannel(uid, channel)).thenReturn(new UserBO());

        // Act & Assert
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            creditQueryService.queryCreditLimit(channel, uid);
        });
        assertEquals(ResponseEnum.USER_NO_CREDIT.getCode(), exception.getCode());

        // Verify
        verify(riskAccountService, times(1)).queryRiskAccountLimit(channel, uid);
        verify(pricingService, times(1)).getUserPricingInfo(uid, channel);
        verify(userService, times(1)).getUserInfoUidAndChannel(uid, channel);
    }

    @Test
    public void testQueryCreditLimit_UserInfoIsNull_ThrowsException() {
        // Arrange
        when(riskAccountService.queryRiskAccountLimit(channel, uid)).thenReturn(new RiskAccountLimitBO());
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(new UserPricingBO());
        when(userService.getUserInfoUidAndChannel(uid, channel)).thenReturn(null);

        // Act & Assert
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            creditQueryService.queryCreditLimit(channel, uid);
        });
        assertEquals(ResponseEnum.USER_NO_CREDIT.getCode(), exception.getCode());

        // Verify
        verify(riskAccountService, times(1)).queryRiskAccountLimit(channel, uid);
        verify(pricingService, times(1)).getUserPricingInfo(uid, channel);
        verify(userService, times(1)).getUserInfoUidAndChannel(uid, channel);
    }

    @Test
    public void testQueryCreditLimit_AllDependenciesValid_ReturnsCreditLimitBO() {
        // Arrange
        RiskAccountLimitBO riskAccountLimitBO = new RiskAccountLimitBO();
        UserPricingBO userPricingBO = new UserPricingBO();
        UserBO userBO = new UserBO();
        LendConfig lendConfig = new LendConfig();
        List<Integer> stageList = Lists.newArrayList(1, 2, 3);

        when(riskAccountService.queryRiskAccountLimit(channel, uid)).thenReturn(riskAccountLimitBO);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(userPricingBO);
        when(userService.getUserInfoUidAndChannel(uid, channel)).thenReturn(userBO);
        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);
        when(lendCheckService.supportStageList(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(stageList);

        // Act
        CreditLimitBO result = creditQueryService.queryCreditLimit(channel, uid);

        // Assert
        assertNotNull(result);
        verify(riskAccountService, times(1)).queryRiskAccountLimit(channel, uid);
        verify(pricingService, times(1)).getUserPricingInfo(uid, channel);
        verify(userService, times(1)).getUserInfoUidAndChannel(uid, channel);
    }

}
