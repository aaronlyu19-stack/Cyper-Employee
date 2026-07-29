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
public class BaoFooPayChannelConfigInitTest {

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

        CommonInitTest.SHU_HE_BAOFOO_BIZCODE.forEach(this::shuHe);

        addBizCode("FOCUS_LOAN", BizTypeEnum.WITHHOLD, "1189459");
        addBizCode("ENJOY_FOCUS_LOAN", BizTypeEnum.CONTRACT_WITHHOLD, "1189459");
        addBizCode("BQD", BizTypeEnum.WITHHOLD, "1189459");
        addBizCode("INSURE", BizTypeEnum.CONTRACT_WITHHOLD, "985052");
        addBizCode("VIPSHIP", BizTypeEnum.CONTRACT_WITHHOLD, "985052");
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "985052");
        addBizCode("BOSC_V2", BizTypeEnum.WITHHOLD, "1109695");
        addBizCode("BOSC_V2", BizTypeEnum.CONTRACT_WITHHOLD, "985052");

        addBizCode("HFB_V2", BizTypeEnum.WITHHOLD, "1228829");
        addBizCode("HFB_V2", BizTypeEnum.CONTRACT_WITHHOLD, "1228829");
        addBizCode("WCXD", BizTypeEnum.WITHHOLD, "1228829");
        addBizCode("WCXD", BizTypeEnum.CONTRACT_WITHHOLD, "1228829");
        addBizCode("NJCB", BizTypeEnum.WITHHOLD, "1189459");
        addBizCode("NJCB", BizTypeEnum.CONTRACT_WITHHOLD, "1189459");
    }

    public void baoFooPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.baoFooPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        addMerchantId("985052", "32301", "MIICSzCCAbSgAwIBAgIGAVcHvsA2MA0GCSqGSIb3DQEBDQUAMGkxFjAUBgNVBAMMDTk4NTA1MkBAMzIzMDExETAPBgNVBAcMCHNoYW5naGFpMREwDwYDVQQIDAhTaGFuZ0hhaTELMAkGA1UEBhMCQ04xCzAJBgNVBAoMAmJmMQ8wDQYDVQQLDAZiYW9mb28wHhcNMTYwOTA4MDMwMjA0WhcNMTYwOTA4MDMwMjA0WjBpMRYwFAYDVQQDDA05ODUwNTJAQDMyMzAxMREwDwYDVQQHDAhzaGFuZ2hhaTERMA8GA1UECAwIU2hhbmdIYWkxCzAJBgNVBAYTAkNOMQswCQYDVQQKDAJiZjEPMA0GA1UECwwGYmFvZm9vMIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCGUoXdjCvafy3iSDt+aYYM6s20TpX6xFGXiV550D3dwVYeZfKCtDcr2iEvJ0tHjMzw4FjdWI+fSSECumZlhhgTKe6QV/N7yMB0jsX7JsIjk//XrwuT7U6y4HNnCMdgtPjITGdg7UcPToYJr3Cb7f4upe9gDydLJYyZJipR3rsj2QIDAQABMA0GCSqGSIb3DQEBDQUAA4GBAFH31nLobMQCU0hC/FwRGy6MAsp7U1WXpCl+973bG9PFCK0RtRgUsctdFEGVQPHepDwtGkXnbXMujFPa1FrwKx65J6Jkh74GPsNb6a1VWA1/VdmxYUR4nSOtAti2qNalEtWqlbN/ZgsIFHAGaq0+/7KDEDVk/D/Tm+v0ZdjQbOgR", "985052-withhold_pri.pfx", "bfkey_985052@@32301.cer");
        addMerchantId("1189459", "36244", "666666", "bfkey_1189459@@36244_pri.pfx", "bfkey_1189459@@36244.cer");
        addMerchantId("1228829", "43691", "666666", "bfkey_1228829@43691_pri.pfx", "bfkey_1228829@43691pub.cer");
        addMerchantId("1109695", "33083", "666666", "1109695@33083_pri.pfx", "1109695@33083pub.cer");
        addMerchantId("1184393", "35821", "mOC2WprfdxV1hPeNO26IeNvDHuBmInun", "bfkey_1184393@@35821_pri.pfx", "bfkey_1184393@@35821.cer");
        addMerchantId("1184390", "35817", "OgXCIHzM5rQqSlup1Ra0LBcKqSvmpObQ", "bfkey_1184390@@35817_pri.pfx", "bfkey_1184390@@35817.cer");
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

    private void shuHe(String bizCode) {
        addBizCode(bizCode, BizTypeEnum.WITHHOLD, "985052");
        addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "985052");

    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.BAOFOOPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
