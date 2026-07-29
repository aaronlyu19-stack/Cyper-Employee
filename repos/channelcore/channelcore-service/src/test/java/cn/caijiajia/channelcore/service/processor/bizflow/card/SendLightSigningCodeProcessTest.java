package cn.caijiajia.channelcore.service.processor.bizflow.card;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/12/24 13:53
 */
public class SendLightSigningCodeProcessTest {

    @InjectMocks
    private SendLightSigningCodeProcess process;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private BindCardServiceImpl bindCardService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void doProcessing() {
        BizflowProcessContext<BizContext> processContext = BizflowProcessContext.<BizContext>builder().build();

        ProcessInfo<BizContext> processInfo = new ProcessInfo<BizContext>();
        processContext.setProcessInfo(processInfo);

        Map<String,Object> facts = Maps.newHashMap();
        processContext.getProcessInfo().setFacts(facts);

        BizContext bizContext = new BizContext();
        bizContext.setBindCardInBo(new BindCardInBo());

        process.doProcessing(processContext, bizContext);
    }
}