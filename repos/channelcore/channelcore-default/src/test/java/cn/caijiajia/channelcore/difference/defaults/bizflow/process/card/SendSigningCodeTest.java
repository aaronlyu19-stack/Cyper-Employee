package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BindCardScene;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/12/20 18:23
 */
public class SendSigningCodeTest {

    @InjectMocks
    private SendSigningCode sendSigningCode;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Spy
    private SpringContextHelper springContextHelper;
    @Mock
    private ApplicationContext applicationContext;
    @Mock
    private BindCardServiceImpl bindCardServiceImpl;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        springContextHelper.setApplicationContext(applicationContext);
        Mockito.when(applicationContext.getBean(Mockito.any(), (Class<Object>) Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return bindCardServiceImpl;
                });

        Mockito.when(bindCardServiceImpl.sendCardSigningCodeV2(Mockito.any()))
                .thenAnswer(invocationOnMock -> "1111");
    }

    @Test
    public void process() {

        Map<String, Object> facts = Maps.newHashMap();
        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext context = BizflowProcessContext.builder().processInfo(processInfo).build();

        BindCardInBo bindCardInBo = new BindCardInBo();
        BizContext bizContext = new BizContext();
        bizContext.setBindCardInBo(bindCardInBo);
        sendSigningCode.process(context,bizContext);

        bindCardInBo.setScene(BindCardScene.LEND_BIND_CARD.name());
        sendSigningCode.process(context,bizContext);

    }


}