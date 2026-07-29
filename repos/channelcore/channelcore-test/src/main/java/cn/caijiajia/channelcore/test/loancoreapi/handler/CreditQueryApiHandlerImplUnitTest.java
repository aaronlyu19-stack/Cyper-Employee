package cn.caijiajia.channelcore.test.loancoreapi.handler;

import cn.caijiajia.channelcore.test.loancoreapi.BaseUnitTest;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditLimitQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditLimitQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.credit.QueryCreditLimitApiHandlerImpl;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.SystemOrg;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.IDelegator;
import cn.caijiajia.channelcoreapi.integration.user.impl.HbUserDelegator;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 撞库单元测试
 *
 * @author wangtaotao
 * @date 2025/1/24
 */
public class CreditQueryApiHandlerImplUnitTest extends BaseUnitTest {

    @InjectMocks
    private QueryCreditLimitApiHandlerImpl creditQueryApiHandler;

    @Spy
    private CreditQueryService creditQueryService;

    @Mock
    private RiskAccountService riskAccountService;

    @Spy
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Spy
    private DelegatorFactory delegatorFactory;

    @Mock
    private HbUserDelegator hbUserDelegator;



    @Mock
    private ChannelConfigService channelConfigService;

    @Test
    public void testMethod() {
        assertEquals(Method.CREDIT_LIMIT.getMethod(), creditQueryApiHandler.method());
    }

    @Test
    public void testHandleWhenBizflowRespIsNull() throws IllegalAccessException {
        CreditLimitQueryReq creditLimitQueryReq = new CreditLimitQueryReq();
        creditLimitQueryReq.setCuid("123123");
        when(channelConfigService.getLendConfig(any())).thenReturn(super.parseObject("creditQuery/lend_config.json", LendConfig.class));
        ReflectionTestUtils.setField(creditQueryService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(creditQueryService, "riskAccountService", riskAccountService);
        ReflectionTestUtils.setField(creditQueryService, "userService", userService);

        when(userRepository.findByChannelAndCuid(any(), any())).thenReturn(super.parseObject("creditQuery/user_mapping.json", UserMapping.class));
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
        when(riskAccountService.queryRiskAccountLimit(any(), any())).thenReturn(super.parseObject("creditQuery/credit_account.json", RiskAccountLimitBO.class));
//        when(riskAccountService.getUserPricingInfo(any(), any(), any())).thenReturn(super.parseObject("creditQuery/user_pricing_info.json", UserPricingBo.class));
        when(hbUserDelegator.getUserInfoUid(any())).thenReturn(super.parseObject("creditQuery/user_bo.json", UserBO.class));
        when(hbUserDelegator.org()).thenReturn(SystemOrg.HB);
        List<IDelegator> delegatorList = Lists.list(hbUserDelegator);
        ReflectionTestUtils.setField(delegatorFactory, "delegatorList", delegatorList);
        ReflectionTestUtils.setField(userService, "delegatorFactory", delegatorFactory);
        Field org = ReflectionUtils.findField(delegatorFactory.getClass(), "systemOrg");
        ReflectionUtils.makeAccessible(org);
        org.set(delegatorFactory, SystemOrg.HB.name());
        CreditLimitQueryResp resp = creditQueryApiHandler.handle(creditLimitQueryReq);
        assertEquals(4000000, resp.getAvailableLimit());
        assertEquals(5000000, resp.getCreditLimit());
        assertEquals(4000000, resp.getMaxLoanAmount());
        assertEquals(10000, resp.getLoanAmountStep());
        assertEquals(3, resp.getSupportPeriods().size());
    }

}