package cn.caijiajia.payment.payconfig.channeltest.baofoopay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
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
public class BaoFooPayChannelFetchTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Test
    public void merchantIdInitialize() {
        Optional<String> merchantId1 = payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.BAOFOOPAY, BizTypeEnum.WITHHOLD);
        Assert.assertEquals("100000178", merchantId1.get());
        Optional<String> merchantId2 = payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.BAOFOOPAY, BizTypeEnum.CONTRACT_WITHHOLD);
        Assert.assertEquals("100025773", merchantId2.get());
    }

    @Test
    public void safetyBaoFooPayProperty() {
        BaoFooPayProperty property1 = payChannelConfigGather.safetyBaoFooPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.BAOFOOPAY, BizTypeEnum.CONTRACT_WITHHOLD).orElse(null));
        Assert.assertEquals("100025773", property1.getMerchantId());
        BaoFooPayProperty property2 = payChannelConfigGather.safetyBaoFooPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.BAOFOOPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertEquals("100000749", property2.getMerchantId());
        BaoFooPayProperty property3 = payChannelConfigGather.safetyBaoFooPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("CCREPAY", PayChannelEnum.BAOFOOPAY, BizTypeEnum.CONTRACT_CERTIFICATION).orElse(null));
        Assert.assertEquals("100025773", property3.getMerchantId());
    }

    @Test
    public void safetyBaoFooPayPropertyByMerchantId() {
        BaoFooPayProperty property1 = payChannelConfigGather.safetyBaoFooPayPropertyByMerchantId("100000178");
        Assert.assertEquals("100000178", property1.getMerchantId());
        BaoFooPayProperty property2 = payChannelConfigGather.safetyBaoFooPayPropertyByMerchantId("100025773");
        Assert.assertEquals("100025773", property2.getMerchantId());
        BaoFooPayProperty property3 = payChannelConfigGather.safetyBaoFooPayPropertyByMerchantId("100000749");
        Assert.assertEquals("100000749", property3.getMerchantId());
    }
}
