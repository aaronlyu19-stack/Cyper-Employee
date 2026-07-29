package cn.caijiajia.payment.payconfig.commontest;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.payconfig.commontest.builder.CommonBuilder;
import cn.caijiajia.payment.service.common.channel.ChannelService;
import cn.caijiajia.payment.util.decisionroute.DecisionRoute;
import cn.caijiajia.tradecommon.tradeutil.mock.BeanMockUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.HashMap;

/**
 * @author liMingLiang
 * @date 2019-06-28
 */
@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class RouterTest {

    @Autowired
    private ChannelService channelService;

    @Mock
    private Configs configs;

    @Mock
    private DecisionRoute decisionRoute;

    @Before
    public void setUp() throws IllegalAccessException {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configs.getPayRouter()).then(invocationOnMock -> new HashMap<String, Object>());
        Mockito.when(configs.getBizCodeSupportChannels()).then(invocationOnMock -> CommonBuilder.buildForBizCodeSupportChannels());
//        Mockito.when(decisionRoute.getDecisionResult(Mockito.any(), Mockito.any())).then(invocationOnMock -> CommonBuilder.buildForDecisionResult());
//        Mockito.when(decisionRoute.getDecisionResult(Mockito.any(), Mockito.any())).then(invocationOnMock -> CommonBuilder.buildForDecisionResult());

        BeanMockUtils.setPackageList(Lists.newArrayList("cn.caijiajia.payment.service"));
        BeanMockUtils.replaceMockServices(channelService, Arrays.asList(
                configs,
                decisionRoute
        ));
    }

    @Test
    public void testChoosePayChannel() {
        UserPayForm form = JSON.parseObject("{\n" +
                "\"amount\": 11819,\n" +
                "\"bizCode\": \"BOSC_V2\",\n" +
                "\"bizSerial\": \"80f79a81-b38d-4741-9365-5c8116f2eeba\",\n" +
                "\"cardNo\": \"6228480220741291714\",\n" +
                "\"cardType\": \"DEBIT\",\n" +
                "\"certificateNo\": \"610426199308063340\",\n" +
                "\"certificateType\": \"ID_CARD\",\n" +
                "\"firstChannelNeedChange\": false,\n" +
                "\"name\": \"孙媛静\",\n" +
                "\"needChange\": true,\n" +
                "\"uid\": \"a268030a-9d79-473d-9eb4-86f6cdedfc70\"\n" +
                "}", UserPayForm.class);
        channelService.preUserPay(form);
    }

}
