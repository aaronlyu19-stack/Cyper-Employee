package cn.caijiajia.payment.payconfig.channeltest.baidupay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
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
public class BaiduPayChannelFetchTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Test
    public void merchantIdInitialize() {
        Optional<String> merchantId1 = payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.BAIDUFULLCARDPAY, BizTypeEnum.WITHHOLD);
        Assert.assertEquals("1500000001", merchantId1.get());
        Optional<String> merchantId2 = payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.BAIDUFULLCARDPAY, BizTypeEnum.WITHHOLD);
        Assert.assertEquals("9000100005", merchantId2.get());
    }

    @Test
    public void safetyBaiduPayProperty() {
        BaiduPayProperty property1 = payChannelConfigGather.safetyBaiduPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.BAIDUFULLCARDPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertEquals("1500000001", property1.getMerchantId());
        BaiduPayProperty property2 = payChannelConfigGather.safetyBaiduPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.BAIDUFULLCARDPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertEquals("9000100005", property2.getMerchantId());
    }

    @Test
    public void safetyBaiduPayPropertyByMerchantId() {
        BaiduPayProperty property1 = payChannelConfigGather.safetyBaiduPayPropertyByMerchantId("1500000001");
        Assert.assertEquals("1500000001", property1.getMerchantId());
        BaiduPayProperty property2 = payChannelConfigGather.safetyBaiduPayPropertyByMerchantId("9000100005");
        Assert.assertEquals("9000100005", property2.getMerchantId());
    }
}
