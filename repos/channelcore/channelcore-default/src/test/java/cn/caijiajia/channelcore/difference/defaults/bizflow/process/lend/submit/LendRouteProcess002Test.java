package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.LendRouteConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 16:23
 */
public class LendRouteProcess002Test {

    @InjectMocks
    private LendRouteProcess002 process;
    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private Configs configs;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Mock
    private AccountServiceImpl accountServiceImpl;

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

        Mockito.when(lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LendTrailLog lendTrailLog = new LendTrailLog();
                    return lendTrailLog;
                });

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
    }

    @Test
    public void process() {
        Map<String, Object> facts = Maps.newHashMap();
        ProcessInfo<BizContext> processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        BizContext bizContext = new BizContext();
        LendParams lendParams = new LendParams();
        lendParams.setChannel("testChannel");
        bizContext.setLendParams(lendParams);
        processInfo.setRequestParam(bizContext);

        BizflowProcessContext<BizContext> processContext = BizflowProcessContext.<BizContext>builder().build();
        processContext.setProcessInfo(processInfo);

        processContext.getFacts().put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), String.valueOf(11111));

        BizFlowTask bizFlowTask = new NewBizFlowTask();
        bizFlowTask.setRequestParam(bizContext);

        processContext.setBizFlowTask(bizFlowTask);

        UserInfo userInfo = new UserInfo();
        userInfo.setChannel("test");
        bizContext.setUserInfo(userInfo);

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();

        lendSubmitRequest.setAmount(100000);

        bizContext.setLendSubmitRequest(lendSubmitRequest);

        process.process(processContext,bizContext);
    }
}