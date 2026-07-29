package cn.caijiajia.payment.payconfig.commontest;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.tradecommon.tradeutil.mock.BeanMockUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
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

import static cn.caijiajia.payment.payconfig.commontest.builder.CommonBuilder.buildFlagChannelMap;

/**
 * @author liMingLiang
 * @date 2019-06-28
 */
@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class AnalysisForUserPayTest {

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Mock
    private Configs configs;

    @Before
    public void setUp() throws IllegalAccessException {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configs.getFlagChannelMap()).then(invocationOnMock -> buildFlagChannelMap());

        BeanMockUtils.setPackageList(Lists.newArrayList("cn.caijiajia.payment.service"));
        BeanMockUtils.replaceMockServices(payConfigFunctions, Arrays.asList(
                configs
        ));
    }

    @Test
    public void testAnalysisForUserPay() {
        Pair<PayChannelEnum, BizTypeEnum> pair1 = payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.KUAIQIANPAY).get();
        Assert.assertEquals(PayChannelEnum.KUAIQIANPAY, pair1.getLeft());
        Assert.assertEquals(BizTypeEnum.WITHHOLD, pair1.getRight());

        Pair<PayChannelEnum, BizTypeEnum> pair3 = payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.ALLINPAY).get();
        Assert.assertEquals(PayChannelEnum.ALLINPAY, pair3.getLeft());
        Assert.assertEquals(BizTypeEnum.WITHHOLD, pair3.getRight());

        Pair<PayChannelEnum, BizTypeEnum> pair4 = payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.ALLINCONTRACTPAY).get();
        Assert.assertEquals(PayChannelEnum.ALLINPAY, pair4.getLeft());
        Assert.assertEquals(BizTypeEnum.CONTRACT_WITHHOLD, pair4.getRight());

        Pair<PayChannelEnum, BizTypeEnum> pair6 = payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.BAOFOOPAY).get();
        Assert.assertEquals(PayChannelEnum.BAOFOOPAY, pair6.getLeft());
        Assert.assertEquals(BizTypeEnum.WITHHOLD, pair6.getRight());

        Pair<PayChannelEnum, BizTypeEnum> pair7 = payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.BAOFOOCONTRACTPAY).get();
        Assert.assertEquals(PayChannelEnum.BAOFOOPAY, pair7.getLeft());
        Assert.assertEquals(BizTypeEnum.CONTRACT_WITHHOLD, pair7.getRight());

        Pair<PayChannelEnum, BizTypeEnum> pair5 = payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.JDPAY).get();
        Assert.assertEquals(PayChannelEnum.JDPAY, pair5.getLeft());
        Assert.assertEquals(BizTypeEnum.WITHHOLD, pair5.getRight());
    }


    @Test
    public void testAnalysisForUserPay2() {
        ThirdPartyChannel channel1 = payConfigFunctions.parseChannelForUserPay(PayChannelEnum.ALLINPAY, BizTypeEnum.WITHHOLD).get();
        Assert.assertEquals(ThirdPartyChannel.ALLINPAY, channel1);

        ThirdPartyChannel channel2 = payConfigFunctions.parseChannelForUserPay(PayChannelEnum.ALLINPAY, BizTypeEnum.CONTRACT_WITHHOLD).get();
        Assert.assertEquals(ThirdPartyChannel.ALLINCONTRACTPAY, channel2);

        ThirdPartyChannel channel3 = payConfigFunctions.parseChannelForUserPay(PayChannelEnum.KUAIQIANPAY, BizTypeEnum.WITHHOLD).get();
        Assert.assertEquals(ThirdPartyChannel.KUAIQIANPAY, channel3);

        ThirdPartyChannel channel5 = payConfigFunctions.parseChannelForUserPay(PayChannelEnum.BAOFOOPAY, BizTypeEnum.WITHHOLD).get();
        Assert.assertEquals(ThirdPartyChannel.BAOFOOPAY, channel5);

        ThirdPartyChannel channel6 = payConfigFunctions.parseChannelForUserPay(PayChannelEnum.BAOFOOPAY, BizTypeEnum.CONTRACT_WITHHOLD).get();
        Assert.assertEquals(ThirdPartyChannel.BAOFOOCONTRACTPAY, channel6);

        ThirdPartyChannel channel7 = payConfigFunctions.parseChannelForUserPay(PayChannelEnum.JDPAY, BizTypeEnum.WITHHOLD).get();
        Assert.assertEquals(ThirdPartyChannel.JDPAY, channel7);
    }
}
