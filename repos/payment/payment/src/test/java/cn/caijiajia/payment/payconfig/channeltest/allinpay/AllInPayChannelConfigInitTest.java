package cn.caijiajia.payment.payconfig.channeltest.allinpay;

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
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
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
public class AllInPayChannelConfigInitTest {

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void allInPayInitOne() {
        allInPayPayChannelInit();
        merchantIdInit();
    }

    @Test
    public void allInPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.allInPay();
        payChannelRepository.save(payChannelInfo);
    }



    @Test
    public void merchantIdInit() {
        addBizCode("TEXT_6882", BizTypeEnum.MERCH_PAY, "200604000006882", null);
        addBizCode("TEXT_6882", BizTypeEnum.WITHHOLD, "200604000006882", "200604000007038");
        addBizCode("TEXT_6882", BizTypeEnum.CONTRACT_WITHHOLD, "200604000006882", "200604000007038");
        addBizCode("TEXT_4800", BizTypeEnum.WITHHOLD, "200604000004800", null);
        addBizCode("TEXT_4800", BizTypeEnum.CONTRACT_WITHHOLD, "200604000004800", null);
        addBizCode("TEXT_4800", BizTypeEnum.CORPORATE_MERCH_PAY, "200604000004800", null);
        addBizCode("CCREPAY", BizTypeEnum.CERTIFICATION, "200604000006882", null);
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "200604000006882", null);
        addMerchantId("200604000006882", "20060400000480004.p12");
        addMerchantId("200604000004800", "20060400000480004.p12");
        addMerchantIdSpecial();
    }

    private void addMerchantIdSpecial() {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.ALLINPAY, "200604000000445")
                .addText("merchantId", "200604000000445")
                .addText("userName", "20060400000044502")
                .addText("userPass", "12qwe")
                .addText("keyStorePassWord", "111111")
                .addFile("priKeyStoreName", "20060400000044502.p12")
                .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addMerchantId(String merchantId, String priKeyFileName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.ALLINPAY, merchantId)
                .addText("userName", merchantId + "04")
                .addText("userPass", "111111")
                .addText("keyStorePassWord", "111111")
                .addFile("priKeyStoreName", TradeUtils.nvl(priKeyFileName, merchantId + "04.p12"))
                .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId, String shareMerchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.ALLINPAY, bizType, merchantId, shareMerchantId);
        bizCodeRepository.save(bizCodeConfig);
    }
}
