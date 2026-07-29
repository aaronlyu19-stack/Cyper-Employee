package cn.caijiajia.payment.payconfig.channeltest.baofoopay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.payconfig.db.tool.bizcodeinfo.BizCodeInfoFactory;
import cn.caijiajia.payment.payconfig.db.tool.merchantidfield.MerchantIdInfoFactory;
import cn.caijiajia.payment.payconfig.init.sitinit.PayChannelBuilder;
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
public class BaoFooPayChannelConfigInitTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void baoFooPayInitOne() {
        baoFooPayPayChannelInit();
        merchantIdInit();
    }

    @Test
    public void baoFooPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.baoFooPay();
        payChannelRepository.save(payChannelInfo);
    }



    @Test
    public void merchantIdInit() {
        addBizCode("TEXT_6882", BizTypeEnum.WITHHOLD, "100000178");
        addBizCode("TEXT_6882", BizTypeEnum.CONTRACT_WITHHOLD, "100025773");
        addBizCode("TEXT_4800", BizTypeEnum.WITHHOLD, "100000749");
        addBizCode("TEXT_4800", BizTypeEnum.CONTRACT_WITHHOLD, "100025773");
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "100025773");
        addMerchantId("100025773", "200001173", "100025773_286941", "bfkey_100025773@@200001173.pfx", "bfkey_100025773@@200001173.cer");
        addMerchantId("100000178", "100000916", "100000178_204500", "bfkey_100000178@@100000916.pfx", "baofoo_pub2.cer");
        addMerchantId("100000749", "100000933", "100000749_272769", "bfkey_100000749@@100000933.pfx", "bfkey_100000749@@100000933.cer");
    }

    private void addMerchantId(String merchantId, String terminalId, String keyStorePassWord, String priKeyFileName, String pubKeyStoreName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.BAOFOOPAY, merchantId)
                .addText("terminalId", terminalId)
                .addText("keyStorePassWord", keyStorePassWord)
                .addFile("pubKeyStoreName", pubKeyStoreName)
                .addFile("priKeyStoreName", priKeyFileName)
                .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.BAOFOOPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
