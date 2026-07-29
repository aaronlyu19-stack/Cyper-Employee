package cn.caijiajia.payment.payconfig.channeltest.lianlianpay;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.payconfig.db.tool.bizcodeinfo.BizCodeInfoFactory;
import cn.caijiajia.payment.payconfig.db.tool.merchantidfield.MerchantIdInfoFactory;
import cn.caijiajia.payment.payconfig.init.sitinit.PayChannelBuilder;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
@AutoConfigureMockMvc
public class LianLianPayChannelConfigInitTest {

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void lianLianPayInitOne() {
        lianLianPayChannelInit();
        merchantIdInit();
    }

    public void lianLianPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.lianLianPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        addBizCode("TEST_LIANLIAN", BizTypeEnum.CORPORATE_MERCH_PAY, "123456");
        addMerchantId("123456", "publicKey", "privateKey");
    }

    private void addMerchantId(String merchantId, String publicKey, String privateKey) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.LIANLIANPAY, merchantId)
            .addText("publicKey", publicKey)
            .addText("privateKey", privateKey)
            .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.LIANLIANPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
