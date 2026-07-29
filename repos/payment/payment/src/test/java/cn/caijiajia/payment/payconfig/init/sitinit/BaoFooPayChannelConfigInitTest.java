package cn.caijiajia.payment.payconfig.init.sitinit;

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
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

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

    private List<String> merchantIdList = Lists.newArrayList("100000276", "100025773", "100000749");

    @Test
    public void baoFooPayInitOne() {
        baoFooPayPayChannelInit();
        merchantIdInit();
        temp();
    }

    public void temp() {
        addBizCode("TEST", BizTypeEnum.WITHHOLD, merchantIdList.get(index()));
        addBizCode("TEST", BizTypeEnum.CONTRACT_WITHHOLD, "100000276");
    }

    public void baoFooPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.baoFooPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        BizCodeGather.normal().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, merchantIdList.get(index()));
            addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "100000276");
        });

        BizCodeGather.normalShare().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, merchantIdList.get(index()));
            addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "100000276");
        });

        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "100025773");
        addBizCode("LANSHAN_CARD", BizTypeEnum.CONTRACT_CERTIFICATION, "100025773");

        addMerchantId("商户号「交易成功+协议共享」", "100025773", "200001173", "100025773_286941", "bfkey_100025773@@200001173.pfx", "bfkey_100025773@@200001173.cer");
        addMerchantId("商户号「交易成功+协议共享」", "100000276", "100000990", "123456", "bfkey_100000276@@100000990.pfx", "bfkey_100000276@@100000990.cer");
        addMerchantId("商户号「交易成功+普通用途」", "100000749", "100000933", "100000749_272769", "bfkey_100000749@@100000933.pfx", "bfkey_100000749@@100000933.cer");
        addMerchantId("商户号「交易失败」", "100000178", "100000916", "100000178_204500", "bfkey_100000178@@100000916.pfx", "baofoo_pub2.cer");
    }

    private int index() {
        return ThreadLocalRandom.current().nextInt(3);
    }

    private void addMerchantId(String merchantName, String merchantId, String terminalId, String keyStorePassWord, String priKeyFileName, String pubKeyStoreName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.BAOFOOPAY, merchantId)
                .addText("terminalId", terminalId)
                .addText("keyStorePassWord", keyStorePassWord)
                .addFile("pubKeyStoreName", pubKeyStoreName)
                .addFile("priKeyStoreName", priKeyFileName)
                .build();
        merchantIdInfo.setMerchantName(merchantName);
        merchantIdInfo.setMerchantDesc("该商户号由核心账务平台 - 交易支付组维护，未明确配置的含义时，禁止修改此项配置");
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.BAOFOOPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
