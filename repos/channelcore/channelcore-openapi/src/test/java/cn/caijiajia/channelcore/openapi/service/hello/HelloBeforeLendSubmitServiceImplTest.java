package cn.caijiajia.channelcore.openapi.service.hello;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/10/17 14:06
 */
public class HelloBeforeLendSubmitServiceImplTest {

    @InjectMocks
    private HelloBeforeLendSubmitServiceImpl helloBeforeLendSubmitService;

    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;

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
    }

    @Test
    public void beforeLendSubmit() {
        String param = "{\"repayCardId\":\"878c30eb-8e49-400b-905a-a8dd58fcce72\",\"userBaseInfoBO\":{\"companyName\":\"就是觉得男的女的你电脑的公司\",\"marriageEnum\":\"MARRIAGED\",\"companyAddress\":\"null null null null\",\"workType\":\"专业技术人员\"},\"channel\":\"HELLO\",\"lendPurpose\":\"9\",\"bizSerial\":\"d4aacf8f-f9c1-449a-a270-bccad6807edd\",\"principal\":130000,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"bank\":\"HTBANK\",\"assetId\":\"HTBANK\",\"lbsInfoBO\":{\"meridian\":\"114.193027\",\"parallel\":\"30.59852\"},\"lendCardId\":\"878c30eb-8e49-400b-905a-a8dd58fcce72\",\"lendReq\":{\"cuid\":\"-VCHNTntdXmpQEXk82Sleq3D_l7Quz_7\",\"userBaseInfoBO\":{\"companyName\":\"就是觉得男的女的你电脑的公司\",\"marriageEnum\":\"MARRIAGED\",\"companyAddress\":\"null null null null\",\"workType\":\"专业技术人员\"},\"channel\":\"HELLO\",\"mobile\":\"166***40\",\"lendPurpose\":\"9\",\"cardNo\":\"621***95\",\"principal\":130000,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"stage\":12,\"serial\":\"7276643340141003577\",\"lbsInfoBO\":{\"meridian\":\"114.193027\",\"parallel\":\"30.59852\"},\"name\":\"莫富旭\"},\"mobile\":\"166***40\",\"innerSerial\":\"3dfa243c-b891-489b-b5bb-6ae67eb09694\",\"stage\":12,\"serial\":\"7276643340141003577\",\"fundLendMode\":\"NORMAL\",\"name\":\"莫富旭\",\"businessType\":\"API_ASSET\"}";
        LendParams lendParams = JSON.parseObject(param,LendParams.class);
        helloBeforeLendSubmitService.beforeLendSubmit(lendParams);
    }
}