package cn.caijiajia.payment.payconfig.channeltest.kuaiqianpay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.KuaiQianPayProperty;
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
public class KuaiQianPayChannelFetchTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Test
    public void merchantIdInitialize() {
        Optional<String> merchantId1 = payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.KUAIQIANPAY, BizTypeEnum.WITHHOLD);
        Assert.assertEquals("999351045110006", merchantId1.get());
        Optional<String> merchantId2 = payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.KUAIQIANPAY, BizTypeEnum.CONTRACT_WITHHOLD);
        Assert.assertEquals("104110045112012", merchantId2.get());
    }

    @Test
    public void safetyKuaiQianPayProperty() {
        KuaiQianPayProperty property1 = payChannelConfigGather.safetyKuaiQianPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.KUAIQIANPAY, BizTypeEnum.CONTRACT_WITHHOLD).orElse(null));
        Assert.assertEquals("104110045112012", property1.getMerchantId());
        KuaiQianPayProperty property2 = payChannelConfigGather.safetyKuaiQianPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.KUAIQIANPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertEquals("999351045110006", property2.getMerchantId());
        KuaiQianPayProperty property3 = payChannelConfigGather.safetyKuaiQianPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("CCREPAY", PayChannelEnum.KUAIQIANPAY, BizTypeEnum.CONTRACT_CERTIFICATION).orElse(null));
        Assert.assertEquals("104110045112012", property3.getMerchantId());
    }

    @Test
    public void safetyKuaiQianPayPropertyByMerchantId() {
        KuaiQianPayProperty property1 = payChannelConfigGather.safetyKuaiQianPayPropertyByMerchantId("104110045112012");
        Assert.assertEquals("104110045112012", property1.getMerchantId());
        KuaiQianPayProperty property2 = payChannelConfigGather.safetyKuaiQianPayPropertyByMerchantId("999351045110006");
        Assert.assertEquals("999351045110006", property2.getMerchantId());
    }
}
