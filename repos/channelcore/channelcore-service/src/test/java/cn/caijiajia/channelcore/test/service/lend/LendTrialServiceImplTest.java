package cn.caijiajia.channelcore.test.service.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.config.LendRouteConfig;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendTrialServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:27
 */
public class LendTrialServiceImplTest {
    @InjectMocks
    private LendTrialServiceImpl lendTrialServiceImpl;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendengineDelegator lendengineDelegator;
    @Mock
    private LendTrailLogMapper lendTrailLogMapper;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Mock
    private Configs configs;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(configs.getLendRouteConfig())
                .thenAnswer(invocationOnMock -> {
                    Map<String, LendRouteConfig> lendRouteConfigMap = Maps.newHashMap();

                    LendRouteConfig lendRouteConfig = new LendRouteConfig();
                    lendRouteConfigMap.put("test",lendRouteConfig);

                    return lendRouteConfigMap;
                });

        Mockito.when(lendBasicService.getLendRoute(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), null))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"availableLimit\":5000000,\"banksInfo\":[],\"fundLendMode\":\"NORMAL\",\"lendAccountType\":\"API_ASSET\",\"maxLend\":5000000,\"minLend\":50000,\"resultNo\":[],\"stageList\":[{\"cornerMark\":\"\",\"defaultStage\":false,\"enable\":true,\"max\":2600000,\"min\":50000,\"recommendRemark\":\"\",\"stage\":3},{\"cornerMark\":\"\",\"defaultStage\":false,\"enable\":true,\"max\":5000000,\"min\":50000,\"recommendRemark\":\"\",\"stage\":6},{\"cornerMark\":\"推荐\",\"defaultStage\":true,\"enable\":true,\"max\":5000000,\"min\":50000,\"recommendRemark\":\"借款期限越长，还款压力越小\",\"stage\":12}],\"uid\":\"c054f7e4-0be3-401c-9d68-2b87f31a00af\"}";
                    LendRouteOutBo lendRouteOutBo = JSON.parseObject(result, LendRouteOutBo.class);
                    lendRouteOutBo.setAssetBank("11111");
                    return lendRouteOutBo;
                });



        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            ChannelConfig channelConfig = new ChannelConfig();
            AccessConfig accessConfig = new AccessConfig();
            accessConfig.setAccessStrategy(true);
            channelConfig.setAccessConfig(accessConfig);

            LendConfig lendConfig = new LendConfig();
            lendConfig.setStageList(Lists.newArrayList(3,6,12));
            lendConfig.setLendSubmitMaxTimes(1);
            channelConfig.setLendConfig(lendConfig);

            return channelConfig;
        });
    }

    @Test
    public void lendTrial() throws Exception {

        LendSchemeTrailResp trailResp = new LendSchemeTrailResp();
        trailResp.setRespCode(200);
        RepayPlanBo planBo = new RepayPlanBo();
        planBo.setRepayDate(new Date());
        List<RepayPlanBo> repayPlanBos = Lists.newArrayList(planBo);
        trailResp.setRepayPlans(repayPlanBos);
        trailResp.setTotalRepayAmount(10);
        trailResp.setTotalLendAmount(2);
        trailResp.setTotalLendAmount(2);
        when(lendengineDelegator, "trailLendScheme", any()).thenReturn(trailResp);

        LendTrialReq trialReq = new LendTrialReq();
        trialReq.setAmount(111);
        lendTrialServiceImpl.lendTrial(trialReq, new UserTradBusineTypeOutBo());
    }
}

