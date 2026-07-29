package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/12/24 14:07
 */
public class SigningCardHandlerServiceTest {

    @InjectMocks
    private SigningCardHandlerService handlerService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserInfoLocalService userInfoLocalService;

    @Mock
    private BindCardServiceImpl bindCardService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(userInfoLocalService.getUserByCuidAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new UserInfo();
                });
    }

    @Test
    public void verifyParameter() {
   }

    @Test
    public void handle(){
        SigningCardRequest cardRequest = new SigningCardRequest();
        handlerService.handle(cardRequest);

        Mockito.when(configsUtil.inCardSignGrayNew(Mockito.any(),Mockito.any())).thenReturn(true);
        handlerService.handle(cardRequest);
    }
}