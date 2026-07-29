package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:35
 */
public class BindCardHandlerServiceImplTest {

    @InjectMocks
    private BindCardHandlerServiceImpl bindCardHandlerService;

    @Mock
    private BindCardLocalService bindCardLocalService;

    @Mock
    private BizFlowExeService bizFlowExeService;

    @Mock
    private UserInfoLocalService userInfoLocalService;

    @Mock
    private AccountServiceImpl accountService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void handle() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        // Arrange
        BindCardRequest request = new BindCardRequest();
        request.setRequestNo("requestNo");
        request.setUserId("userId");
        request.setCardType("cardType");
        request.setMobile("mobile");

        BindCardInBo cardInBo = new BindCardInBo();
        cardInBo.setBusinessType("businessType");

        BizflowResp<BizContext> bizFlowResp = new BizflowResp<>();
        bizFlowResp.setFacts(Maps.newHashMap());

        // mock dependencies
        Mockito.when(bindCardLocalService.getCardBySerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(bizFlowExeService.runBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyMap())).thenReturn(bizFlowResp);

        UserInfo userInfo = new UserInfo();
        Mockito.when(userInfoLocalService.getUserByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(userInfo);

        UserTradBusineTypeOutBo userTradBusineTypeOutBo = new UserTradBusineTypeOutBo();
        Mockito.when(accountService.routeTradBusType(Mockito.any())).thenReturn(userTradBusineTypeOutBo);

        // Act
        BindCardResponse response = bindCardHandlerService.handle(request);

        System.out.println(JSON.toJSONString(response));
    }
}