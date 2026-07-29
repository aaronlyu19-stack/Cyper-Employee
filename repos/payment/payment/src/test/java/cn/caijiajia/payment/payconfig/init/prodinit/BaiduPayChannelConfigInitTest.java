package cn.caijiajia.payment.payconfig.init.prodinit;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.payconfig.db.tool.bizcodeinfo.BizCodeInfoFactory;
import cn.caijiajia.payment.payconfig.db.tool.merchantidfield.MerchantIdInfoFactory;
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
    public void baiduPayInitOne() {
        baiduPayPayChannelInit();
        merchantIdInit();

        CommonInitTest.SHU_HE_BAIDU_BIZCODE.forEach(bizCode ->
                addBizCode(bizCode, BizTypeEnum.WITHHOLD, "1002876123"));
        CommonInitTest.ZHI_HE_BAIDU_BIZCODE.forEach(bizCode ->
                addBizCode(bizCode, BizTypeEnum.WITHHOLD, "1003303991"));

        addBizCode("FOCUS_LOAN", BizTypeEnum.WITHHOLD, "1002866147");
        addBizCode("ENJOY_FOCUS_LOAN", BizTypeEnum.WITHHOLD, "1002866147");
        addBizCode("NJCB", BizTypeEnum.WITHHOLD, "1002866147");

    }

    public void baiduPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.baiDuPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        addMerchantId("1002876123", "sgUxC8QQNGsgtKz2prHp3kz6Xq2VQYgh");
        addMerchantId("1003303991", "3Ea5DXSrjbPcvqm2eZArvuXckQmdgCZi");
        addMerchantId("1002866147", "34vcCC2av6MM6LPTkjg5HjwyWRbTRBNT");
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
