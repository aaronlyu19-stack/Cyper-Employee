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
public class JdPayChannelConfigInitTest {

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

        CommonInitTest.SHU_HE_JD_BIZCODE.forEach(bizCode ->
                addBizCode(bizCode, BizTypeEnum.WITHHOLD, "110600300002"));
        CommonInitTest.ZHI_HE_JD_BIZCODE.forEach(bizCode ->
                addBizCode(bizCode, BizTypeEnum.WITHHOLD, "111304235003"));

        addBizCode("HFB", BizTypeEnum.WITHHOLD, "110252424001");
        addBizCode("BOSC", BizTypeEnum.WITHHOLD, "110259630001");
        addBizCode("BOSC_V2", BizTypeEnum.WITHHOLD, "110259630001");
        addBizCode("FOCUS_LOAN", BizTypeEnum.WITHHOLD, "110355041002");
        addBizCode("ENJOY_FOCUS_LOAN", BizTypeEnum.WITHHOLD, "110355041002");
        addBizCode("NJCB", BizTypeEnum.WITHHOLD, "110355041002");
        addBizCode("BQD", BizTypeEnum.WITHHOLD, "111213297002");
        addBizCode("HFB_V2", BizTypeEnum.WITHHOLD, "111213297002");
        addBizCode("WCXD", BizTypeEnum.WITHHOLD, "111213297002");
        addBizCode("BALANCE_WITHDRAW", BizTypeEnum.MERCH_PAY, "110355041001");
        addBizCode("FOCUS_LOAN", BizTypeEnum.MERCH_PAY, "110355041001");
        addBizCode("CCREPAY", BizTypeEnum.MERCH_PAY, "110259630002");
        addBizCode("CT_REFUND", BizTypeEnum.MERCH_PAY, "110259630002");
        addBizCode("VIP_REFUND", BizTypeEnum.MERCH_PAY, "110259630002");
        addBizCode("INSURE_REFUND", BizTypeEnum.MERCH_PAY, "110259630002");
    }

    public void jdPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.jdPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        addMerchantId("110600300002", "2017111500248795724", "360080004003738948", "9cc98e649b268a627fdf7458cfe4761c88e8c6377c354e4a7c6368de54e2027d", "huanbei5678", "cert_110600300.pfx", "666666");
        addMerchantId("111304235003", "2019012220817812008", "360080004008306543", "5bb51ac74587f2ea91158b44d928e6472019d1a8e1cb51c115dd8547bed261ba", "dk8adpcqhoIYwq5pzSPDk7MwvjnkXdnb", "111304235003.pfx", "666666");
        addMerchantId("110252424001", "2017041700205847158", "360080004001471211", "360080004001471211abc", "huanbei4321", "cert_110252424.pfx", "666666");
        addMerchantId("110259630001", "2017041700205847099", "360080004001512394", "360080004001512394abc", "huanbei5678", "cert_110259630.pfx", "666666");
        addMerchantId("110355041002", "2017072600221081976", "360080004002550252", "tnmJzBphbYmwklzHfC7KMAKMHGIw1avm", "huanbei5678", "cert_110252424.pfx", "666666");
        addMerchantId("111213297002", "2018121420269611823", "360080004007974952", "5a7512b1b8dca5d514032eb3007e69564f1dbb03e5af7dfc764f2274fdea6f66", "4RktOlItt8kVcvkhcoXghhjjmoPctqYq", "cert_111213297.pfx", "666666");
        addMerchantId("110355041001", "-", "360080004002548363", "360080004002548363abc", "huanbei5678", "cert_110252424.pfx", "666666");
        addMerchantId("110259630002", "-", "360080004001516189", "16c5b0d3e50fb155dec8098893df9b0f6cb46bfd3681b383c145cfae13a2438f", "huanbei5678", "cert_110259630.pfx", "666666");
        addMerchantId("110905778002", "20180312200710329326", "360080004005374908", "f9dc4ee7961a570329c110e7d9bd86f4a750aa3d10dc93f8e0d2e05c7d44cd65", "huanbei1109057780021234", "cert_110905778002.pfx", "666666");
        addMerchantId("110600315002", "2017111500248792622", "360080004003738971", "3860375b34347e7035c92be53909ce53a403b6c117642e661ae8648595c50c2e", "huanbei5678", "cert_110600315002.pfx", "785634");
        addMerchantId("110338999002", "2017072400220672579", "360080004002478421", "agnyznHyznRs5UeWMpgvuvGaoZQpUtKq", "huanbei5678", "cert_110338999.pfx", "666666");
        addMerchantId("110377767002", "2017082900229240084", "360080004002789173", "360080004002789173abc", "huanbei4321", "cert_110338999.pfx", "666666");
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
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.JDPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
