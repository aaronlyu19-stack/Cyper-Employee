package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/3/15 14:13
 */
@Ignore
public class BeforeLendSubmitProcess005Test {
    @InjectMocks
    private BeforeLendSubmitProcess005 beforeLendSubmitProcess005;

    @Mock
    private List<IBeforeLendSubmitService> beforeLendSubmitServiceList;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ILendBasicService lendBasicService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Before
    public void setUp() {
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

        processInfo.setRequestParam(bizContext);

        BizflowProcessContext processContext = BizflowProcessContext.builder().build();
        processContext.setProcessInfo(processInfo);


        ProcessResult result = beforeLendSubmitProcess005.process(processContext, bizContext);
    }

    @Test
    public void exceptionCaught() {
        Map<String,Object> facts= Maps.newHashMap();
        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();
        BizContext bizContext = new BizContext();
        LendParams lendParams = new LendParams();
        bizContext.setLendParams(lendParams);
        beforeLendSubmitProcess005.exceptionCaught(processContext, bizContext,new Exception());
    }
}