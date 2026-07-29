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
 * @date 2024/9/24 18:18
 */
public class VerifyCardTest {

    @InjectMocks
    private VerifyCard verifyCard;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private BindCardServiceImpl bindCardServiceImpl;

    @Mock
    private ApplicationContext applicationContext;

    @Spy
    private SpringContextHelper springContextHelper;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;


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

        Mockito.when(configsUtil.getStartNode(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return "11111";
                });
    }

    @Test
    public void process() {

        Map<String, Object> facts = Maps.newHashMap();
        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext context = BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();
        bizContext.setBindCardInBo(new BindCardInBo());

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> false);
        verifyCard.process(context,bizContext);

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);
        verifyCard.process(context,bizContext);
    }
}