package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/12/20 18:53
 */
public class LendBindCardPreHandleProcess003Test {

    @InjectMocks
    private LendBindCardPreHandleProcess003 lendBindCardPreHandleProcess003;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3,6,12));
        lendConfig.setLendSubmitMaxTimes(1);
        channelConfig.setLendConfig(lendConfig);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        BindCard bindCard = new BindCard();
        bindCard.setSignStatus(CardSignStatusEnum.Y.name());

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(bindCard);
    }

    @Test
    public void process() {
        Map<String,Object> facts= Maps.newHashMap();
        ProcessInfo<BizContext> processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        BizContext bizContext = new BizContext();
        LendParams lendParams = new LendParams();
        lendParams.setChannel("testChannel");
        bizContext.setLendParams(lendParams);
        bizContext.setUserInfo(new UserInfo());
        bizContext.setLendSubmitRequest(new LendSubmitRequest());
        bizContext.setLendRouteOutBo(new LendRouteOutBo());

        processInfo.setRequestParam(bizContext);

        BizflowProcessContext<BizContext> processContext = BizflowProcessContext.<BizContext>builder().build();

        BizFlowTask bizFlowTask = new NewBizFlowTask();
        bizFlowTask.setRequestParam(bizContext);
        processContext.setBizFlowTask(bizFlowTask);

        ProcessResult result = lendBindCardPreHandleProcess003.process(processContext, bizContext);
    }
}