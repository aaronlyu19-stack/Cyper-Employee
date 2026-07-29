package cn.caijiajia.payment.payconfig.init.devinit;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.payconfig.db.tool.bizcodeinfo.BizCodeInfoFactory;
import cn.caijiajia.payment.payconfig.db.tool.merchantidfield.MerchantIdInfoFactory;
import cn.caijiajia.payment.payconfig.init.BizCodeGather;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class JdPayChannelConfigInitTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void JdPayInitOne() {
        jdPayChannelInit();
        merchantIdInit();
    }

    public void jdPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.jdPay();
        payChannelRepository.save(payChannelInfo);
    }


    public void merchantIdInit() {
        BizCodeGather.merchPay().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.MERCH_PAY, "110081855010");
        });
        BizCodeGather.normal().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "110081855010");
        });
        BizCodeGather.normalShare().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "110081855010");
        });
        BizCodeGather.normalLanShan().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "110081855010");
        });

        addMerchantId("110081855010", "2017121200256590906", "360080004001119323", "360080004001119323abc", "test123", "cert.pfx", "123123");
        addMerchantId("110252424001001", "2017041700205847158", "360080004001471211", "360080004001471211abc", "huanbei4321", "cert_110252424.pfx", "321654");
    }

    private void addMerchantId(String merchantId, String agreementNo, String customerNo, String signKey, String md5key, String priKeyStoreName, String keyStorePassWord) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.JDPAY, merchantId)
                .addText("agreementNo", agreementNo)
                .addText("customerNo", customerNo)
                .addText("md5key", md5key)
                .addText("signKey", signKey)
                .addText("keyStorePassWord", keyStorePassWord)
                .addFile("priKeyStoreName", priKeyStoreName)
                .build();
        merchantIdInfo.setMerchantName("京东「交易成功」提示：若要失败可直接去掉左侧的勾选");
        merchantIdInfo.setMerchantDesc("该商户号由核心账务平台 - 交易支付组维护，未明确配置的含义时，禁止修改此项配置");
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.JDPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
