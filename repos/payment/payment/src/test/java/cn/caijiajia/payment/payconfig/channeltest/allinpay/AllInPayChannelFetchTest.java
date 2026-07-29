package cn.caijiajia.payment.payconfig.channeltest.allinpay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.AllInPayProperty;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.manage.payconfig.impl.FileLoader;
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
public class AllInPayChannelFetchTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Autowired
    private FileLoader fileLoader;

    @Test
    public void merchantIdInitialize() {
        Optional<String> merchantId1 = payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.ALLINPAY, BizTypeEnum.WITHHOLD);
        Assert.assertTrue(merchantId1.isPresent());
        Optional<String> merchantId2 = payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.ALLINPAY, BizTypeEnum.WITHHOLD);
        Assert.assertTrue(merchantId2.isPresent());
    }

    @Test
    public void safetyAllInPayProperty() {
        AllInPayProperty allInPayProperty1 = payChannelConfigGather.safetyAllInPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_6882", PayChannelEnum.ALLINPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertNotNull(allInPayProperty1);
        AllInPayProperty allInPayProperty2 = payChannelConfigGather.safetyAllInPayPropertyByMerchantId(payConfigCommonGather.merchantIdInitialize("TEXT_4800", PayChannelEnum.ALLINPAY, BizTypeEnum.WITHHOLD).orElse(null));
        Assert.assertNotNull(allInPayProperty2);
    }

    @Test
    public void merchPayChannelByBizCode() {
        Optional<BizCodeConfig> payChannel1 = payConfigCommonGather.merchPayChannelByBizCode("TEXT_6882", BizTypeEnum.MERCH_PAY);
        Assert.assertTrue(payChannel1.isPresent());
        Assert.assertSame(PayChannelEnum.ALLINPAY, payChannel1.get().getPayChannel());

        Optional<BizCodeConfig> payChannel2 = payConfigCommonGather.merchPayChannelByBizCode("TEXT_4800", BizTypeEnum.CORPORATE_MERCH_PAY);
        Assert.assertTrue(payChannel2.isPresent());
        Assert.assertSame(PayChannelEnum.ALLINPAY, payChannel2.get().getPayChannel());

        Optional<BizCodeConfig> payChannel3 = payConfigCommonGather.merchPayChannelByBizCode("TEXT_4800", BizTypeEnum.MERCH_PAY);
        Assert.assertFalse(payChannel3.isPresent());
    }

    @Test
    public void safetyAllInPayPropertyByMerchantId() {
        AllInPayProperty allInPayProperty1 = payChannelConfigGather.safetyAllInPayPropertyByMerchantId("200604000004800");
        Assert.assertNotNull(allInPayProperty1);
        AllInPayProperty allInPayProperty2 = payChannelConfigGather.safetyAllInPayPropertyByMerchantId("200604000006882");
        Assert.assertNotNull(allInPayProperty2);
        AllInPayProperty allInPayProperty3 = payChannelConfigGather.safetyAllInPayPropertyByMerchantId("200604000000445");
        Assert.assertNotNull(allInPayProperty3);
    }

    @Test
    public void fileList() {
        fileLoader.loadAllInPayKeyFile();
    }
}
