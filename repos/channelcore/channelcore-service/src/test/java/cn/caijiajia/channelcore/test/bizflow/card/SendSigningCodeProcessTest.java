package cn.caijiajia.channelcore.test.bizflow.card;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.processor.bizflow.card.SendSigningCodeProcess;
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
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-11 11:36:37
*/
public class SendSigningCodeProcessTest   {

    @InjectMocks
    private SendSigningCodeProcess sendSigningCodeProcess;

    @Mock
    private BindCardServiceImpl iBindCardService;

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
    public void doProcessing() throws Exception {
        Map<String,Object> facts=Maps.newHashMap();
        ProcessInfo processInfo=new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext context=BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();
        bizContext.setBindCardInBo(new BindCardInBo());

        sendSigningCodeProcess.doProcessing(context,bizContext);
    }
}

