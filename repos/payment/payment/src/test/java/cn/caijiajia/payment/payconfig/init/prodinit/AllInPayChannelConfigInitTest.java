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

        CommonInitTest.SHU_HE_ALLIN_BIZCODE.forEach(this::shuhe);
        CommonInitTest.ZHI_HE_ALLIN_BIZCODE.forEach(this::zhiHe);

        addBizCode("BOSC", BizTypeEnum.WITHHOLD, "200290000018631", null);
        addBizCode("BOSC", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", null);

        addBizCode("FOCUS_LOAN", BizTypeEnum.WITHHOLD, "200290000020153", null);
        addBizCode("FOCUS_LOAN", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020153", null);
        addBizCode("ENJOY_FOCUS_LOAN", BizTypeEnum.WITHHOLD, "200290000020153", null);
        addBizCode("ENJOY_FOCUS_LOAN", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020153", null);
        addBizCode("NJCB", BizTypeEnum.WITHHOLD, "200290000020153", null);
        addBizCode("NJCB", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020153", null);

        addBizCode("BQD", BizTypeEnum.WITHHOLD, "200290000024687", null);
        addBizCode("BQD", BizTypeEnum.CONTRACT_WITHHOLD, "200290000024687", null);
        addBizCode("ZAB", BizTypeEnum.WITHHOLD, "200290000020068", "200290000016928");
        addBizCode("ZAB", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", "200290000016928");

        addBizCode("CCREPAY", BizTypeEnum.CERTIFICATION, "200290000018631", null);
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "200290000020068", null);
        addBizCode("INSURE", BizTypeEnum.WITHHOLD, "200290000020068", null);
        addBizCode("INSURE", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", null);
        addBizCode("VIPSHIP", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", null);
        addBizCode("BOSC_V2", BizTypeEnum.WITHHOLD, "200290000018631", null);
        addBizCode("BOSC_V2", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", null);
        addBizCode("LANSHAN_CARD", BizTypeEnum.CONTRACT_CERTIFICATION, "200290000025087", null);
        addBizCode("HFB_V2", BizTypeEnum.WITHHOLD, "200290000024687", null);
        addBizCode("HFB_V2", BizTypeEnum.CONTRACT_WITHHOLD, "200290000024687", null);
        addBizCode("WCXD", BizTypeEnum.WITHHOLD, "200290000024687", null);
        addBizCode("WCXD", BizTypeEnum.CONTRACT_WITHHOLD, "200290000024687", null);
        addBizCode("YUECAI_1", BizTypeEnum.WITHHOLD, "200290000020068", "200290000026368");
        addBizCode("YUECAI_1", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", "200290000026368");
        addBizCode("YUECAI_2", BizTypeEnum.WITHHOLD, "200290000020068", "200290000026367");
        addBizCode("YUECAI_2", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", "200290000026367");
        addBizCode("YUECAI_3", BizTypeEnum.WITHHOLD, "200290000020068", "200290000027547");
        addBizCode("YUECAI_3", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", "200290000027547");
        addBizCode("YUECAI_4", BizTypeEnum.WITHHOLD, "200290000020068", "200290000028448");
        addBizCode("YUECAI_4", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", "200290000028448");
        addBizCode("HB-2", BizTypeEnum.WITHHOLD, "200290000020068", "200821000002837");
        addBizCode("HB-2", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", "200821000002837");
        addBizCode("HFB", BizTypeEnum.WITHHOLD, "200290000018632", null);
        addBizCode("HFB", BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", null);

        addBizCode("SNCFC_MERCH_PAY", BizTypeEnum.CORPORATE_MERCH_PAY, "200290000020068", null);

    }

    public void allInPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.allInPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        addMerchantId("200290000020068", "20029000002006804.p12");
        addMerchantId("200290000025087", "20029000002508704.p12");
        addMerchantId("200290000018631", "20029000001863104.p12");
        addMerchantId("200290000020153", "20029000002015304.p12");
        addMerchantId("200290000024687", "20029000002468704.p12");
        addMerchantId("200290000018629", "20029000001862904.p12");
        addMerchantId("200290000018632", "20029000001863204.p12");
        addMerchantId("200290000018628", "20029000001862804.p12");
    }

    public void shuhe(String bizCode) {
        addBizCode(bizCode, BizTypeEnum.WITHHOLD, "200290000020068", null);
        addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "200290000020068", null);
    }

    public void zhiHe(String bizCode) {
        addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "200290000025087", null);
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
