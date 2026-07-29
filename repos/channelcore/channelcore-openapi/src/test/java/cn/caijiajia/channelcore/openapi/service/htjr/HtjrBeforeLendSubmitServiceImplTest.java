package cn.caijiajia.channelcore.openapi.service.htjr;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 15:23
 */
public class HtjrBeforeLendSubmitServiceImplTest {

    @InjectMocks
    private HtjrBeforeLendSubmitServiceImpl service;

    @Mock
    private FeatureQueryService featureQueryService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(featureQueryService.featureQuery(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn("20301210");
    }

    @Test
    public void beforeLendSubmit() {
        String request = "{\"repayCardId\":\"728a49a2-2446-44f8-a1b5-afb991f6422f\",\"channel\":\"HTJR\",\"lendPurpose\":\"1\",\"bizSerial\":\"8af8a469-60b7-40b2-8329-5e0357b96917\",\"principal\":900000,\"uid\":\"bcef9409-8574-458e-9509-fb26aaeb24d5\",\"bank\":\"NJBANK\",\"assetId\":\"NJBANK_ZHX_FDB_36\",\"lendCardId\":\"728a49a2-2446-44f8-a1b5-afb991f6422f\",\"lendReq\":{\"cuid\":\"539365370\",\"channel\":\"HTJR\",\"mobile\":\"187***08\",\"lendPurpose\":\"1\",\"cardNo\":\"622***68\",\"principal\":900000,\"uid\":\"bcef9409-8574-458e-9509-fb26aaeb24d5\",\"stage\":12,\"serial\":\"LOANG492412231448530539365370aa1\",\"name\":\"綦静静\"},\"mobile\":\"187***08\",\"innerSerial\":\"6b05ad60-bfaf-423a-a14b-29ed5fedffe8\",\"stage\":12,\"serial\":\"LOANG492412231448530539365370aa1\",\"fundLendMode\":\"NORMAL\",\"name\":\"綦静静\",\"businessType\":\"API_ASSET\"}";
        LendParams lendParams = JSON.parseObject(request,LendParams.class);
        service.beforeLendSubmit(lendParams);
    }
}