package cn.caijiajia.payment.payconfig.channeltest.jdpay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.JdPayProperty;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Optional;

@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class JdPayChannelFetchTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Test
    public void merchantIdInitialize() {
        Optional<String> merchantId1 = payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.JDPAY, BizTypeEnum.WITHHOLD);
        Assert.assertEquals("110081855010", merchantId1.get());
        Optional<String> merchantId2 = payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.JDPAY, BizTypeEnum.WITHHOLD);
        Assert.assertEquals("110252424001001", merchantId2.get());
        Optional<String> merchantId3 = payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.JDPAY, BizTypeEnum.MERCH_PAY);
        Assert.assertEquals("110081855010", merchantId3.get());
        Optional<String> merchantId4 = payConfigCommonGather.merchantIdInitialize("TEXT_1001", PayChannelEnum.JDPAY, BizTypeEnum.MERCH_PAY);
        Assert.assertEquals("110252424001001", merchantId4.get());
        Optional<String> merchantId5 = payConfigCommonGather.merchantIdInitialize("TEXT_1001", PayChannelEnum.JDPAY, BizTypeEnum.WITHHOLD);
        Assert.assertFalse(merchantId5.isPresent());
    }

    @Test
    public void safetyJdPayProperty() {
        JdPayProperty property1 = payChannelConfigGather.safetyJdPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.JDPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertEquals("110081855010", property1.getMerchantId());
        JdPayProperty property2 = payChannelConfigGather.safetyJdPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.JDPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertEquals("110252424001001", property2.getMerchantId());
        JdPayProperty property3 = payChannelConfigGather.safetyJdPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.JDPAY, BizTypeEnum.MERCH_PAY).orElse(null));
        Assert.assertEquals("110081855010", property3.getMerchantId());
        JdPayProperty property4 = payChannelConfigGather.safetyJdPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_1001", PayChannelEnum.JDPAY, BizTypeEnum.MERCH_PAY).orElse(null));
        Assert.assertEquals("110252424001001", property4.getMerchantId());
    }

    @Test
    public void safetyJdPayPropertyByMerchantId() {
        JdPayProperty property1 = payChannelConfigGather.safetyJdPayPropertyByMerchantId("110081855010");
        Assert.assertEquals("110081855010", property1.getMerchantId());
        JdPayProperty property2 = payChannelConfigGather.safetyJdPayPropertyByMerchantId("110252424001001");
        Assert.assertEquals("110252424001001", property2.getMerchantId());
    }
}
