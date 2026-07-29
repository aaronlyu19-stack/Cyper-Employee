package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LoanLifeToken;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendCheckOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendCheckServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 15:43
 */
public class LendCheckHandlerServiceTest {

    @InjectMocks
    private LendCheckHandlerService handlerService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private AccountServiceImpl accountServiceImpl;
    @Mock
    private LendCheckServiceImpl lendCheckService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(configsUtil.getStartNode(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return "11111";
                });

        Mockito.when(loanLifeTokenWrapMapper.queryLastByUidChannelBizCode(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LoanLifeToken loanLifeToken = new LoanLifeToken();
                    loanLifeToken.setStartTime(new Date());
                    return loanLifeToken;
                });
        Mockito.when(userApplyWrapMapper.getUserApplyPass(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();
                    return userApply;
                });
    }

    @Test
    public void verifyParameter() {
        HttpReqContextLocal.creation();

        String request = "{\"channel\":\"TCJR\",\"uid\":\"1ca91302-0609-4c30-807e-e63eb08e44bf\"}";
        LendCheckRequest lendCheckRequest = JSON.parseObject(request,LendCheckRequest.class);
        handlerService.verifyParameter(lendCheckRequest);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        Mockito.when(accountServiceImpl.routeTradBusType(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String request = "{\"busineType\":\"API_ASSET\",\"creditLimit\":10000000,\"leafNodebusType\":\"API_ASSET_VIVO\",\"productCd\":\"API_ASSET_SELF\"}";
                    return JSON.parseObject(request, UserTradBusineTypeOutBo.class);
                });

        Mockito.when(lendCheckService.lendCheckV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock ->{
                    LendCheckOutBo lendCheckOutBo = new LendCheckOutBo();
                    lendCheckOutBo.setCanLoan(true);
                    return lendCheckOutBo;
                }).thenAnswer(invocationOnMock -> {
                    LendCheckOutBo lendCheckOutBo = new LendCheckOutBo();
                    lendCheckOutBo.setCanLoan(false);
                    lendCheckOutBo.setReason(RejectReasonEnum.EXCEED);
                    return lendCheckOutBo;
                });

        String request = "{\"channel\":\"TCJR\",\"uid\":\"1ca91302-0609-4c30-807e-e63eb08e44bf\"}";
        LendCheckRequest lendCheckRequest = JSON.parseObject(request,LendCheckRequest.class);
        handlerService.handle(lendCheckRequest);

    }
}