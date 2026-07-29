package cn.caijiajia.payment.payconfig.channeltest.lianlianpay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.LianLianPayProperty;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Optional;

@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class LianLianPayChannelFetchTest {

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Test
    public void merchantIdInitialize() {
        Optional<String> merchantId1 = payConfigCommonGather.merchantIdInitialize("TEST_LIANLIAN", PayChannelEnum.LIANLIANPAY, BizTypeEnum.CORPORATE_MERCH_PAY);
        Assert.assertEquals("123456", merchantId1.get());
        Optional<String> merchantId2 = payConfigCommonGather.merchantIdInitialize("TEST_LIANLIAN", PayChannelEnum.LIANLIANPAY, BizTypeEnum.WITHHOLD);
        Assert.assertFalse(merchantId2.isPresent());
    }

    @Test
    public void safetyLianLianPayProperty() {
        LianLianPayProperty property1 = payChannelConfigGather.safetyLianLianPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEST_LIANLIAN", PayChannelEnum.LIANLIANPAY, BizTypeEnum.CORPORATE_MERCH_PAY).orElse(null));
        Assert.assertEquals("123456", property1.getMerchantId());
    }

    @Test
    public void safetyLianLianPayPropertyByMerchantId() {
        LianLianPayProperty property1 = payChannelConfigGather.safetyLianLianPayPropertyByMerchantId("123456");
        Assert.assertEquals("123456", property1.getMerchantId());
    }
}
