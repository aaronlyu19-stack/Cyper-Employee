package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 17:01
 */
public class LendSubmitHandlerServiceTest {

    @InjectMocks
    private LendSubmitHandlerService handlerService;
    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserServiceImpl userService;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Mock
    private RiskAccountService riskAccountService;
    @Mock
    private LoanDelegator loanDelegator;
    @Mock
    private AccountServiceImpl accountServiceImpl;
    @Mock
    private CardBasicServiceImpl cardBasicService;
    @Mock
    private LendSubmitServiceImpl lendSubmitServiceImpl;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserInfo userInfo = new UserInfo();
                    userInfo.setUid("11111");
                    return userInfo;
                });


        Mockito.when(lendBasicService.queryLendingOrdersByUid(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });

        Mockito.when(riskAccountService.queryRiskAccountBlockCodeList(Mockito.any()))
                .thenAnswer(invocationOnMock -> new ArrayList<>());

        Mockito.when(accountServiceImpl.routeTradBusType(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String request = "{\"busineType\":\"API_ASSET\",\"creditLimit\":10000000,\"leafNodebusType\":\"API_ASSET_VIVO\",\"productCd\":\"API_ASSET_SELF\"}";
                    return JSON.parseObject(request, UserTradBusineTypeOutBo.class);
                });

        Mockito.when(lendBasicService.getLendRoute(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), null))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"availableLimit\":5000000,\"banksInfo\":[],\"fundLendMode\":\"NORMAL\",\"lendAccountType\":\"API_ASSET\",\"maxLend\":5000000,\"minLend\":50000,\"resultNo\":[],\"stageList\":[{\"cornerMark\":\"\",\"defaultStage\":false,\"enable\":true,\"max\":2600000,\"min\":50000,\"recommendRemark\":\"\",\"stage\":3},{\"cornerMark\":\"\",\"defaultStage\":false,\"enable\":true,\"max\":5000000,\"min\":50000,\"recommendRemark\":\"\",\"stage\":6},{\"cornerMark\":\"推荐\",\"defaultStage\":true,\"enable\":true,\"max\":5000000,\"min\":50000,\"recommendRemark\":\"借款期限越长，还款压力越小\",\"stage\":12}],\"uid\":\"c054f7e4-0be3-401c-9d68-2b87f31a00af\"}";
                    LendRouteOutBo lendRouteOutBo = JSON.parseObject(result, LendRouteOutBo.class);
                    lendRouteOutBo.setAssetBank("11111");
                    return lendRouteOutBo;
                });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setSignStatus(CardSignStatusEnum.Y.name());
                    return bindCard;
                });
        Mockito.when(lendSubmitServiceImpl.lendSubmit(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return "1111";
                });
    }

    @Test
    public void verifyParameter() {
        HttpReqContextLocal.creation();
        LendSubmitRequest request = new LendSubmitRequest();
        handlerService.verifyParameter(request);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument("lendSubmitHandlerService_request_context_userinfo", new UserInfo());
        LendSubmitRequest request = new LendSubmitRequest();
        request.setAmount(100000);
        handlerService.handle(request);
    }
}