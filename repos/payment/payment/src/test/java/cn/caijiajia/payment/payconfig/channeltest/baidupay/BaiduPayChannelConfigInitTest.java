package cn.caijiajia.payment.payconfig.channeltest.baidupay;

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
public class BaiduPayChannelConfigInitTest {

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void kuaiQianPayInitOne() {
        baiduPayPayChannelInit();
        merchantIdInit();
    }

    @Test
    public void baiduPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.baiDuPay();
        payChannelRepository.save(payChannelInfo);
    }


    @Test
    public void merchantIdInit() {
        addBizCode("TEXT_6882", BizTypeEnum.WITHHOLD, "1500000001");
        addBizCode("TEXT_4800", BizTypeEnum.WITHHOLD, "9000100005");
        addMerchantId("1500000001", "s5jtKWmyKZDvQR97reTeG6VUPjx7zFYZ");
        addMerchantId("9000100005", "s5jtKWmyKZDvQR97reTeG6VUPjx7zFYZ");
    }

    private void addMerchantId(String merchantId, String signKey) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.BAIDUFULLCARDPAY, merchantId)
                .addText("signKey", signKey)
                .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.BAIDUFULLCARDPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
