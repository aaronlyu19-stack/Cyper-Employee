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
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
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
public class AllInPayChannelConfigInitTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    private List<String> merchantIdShareList = Lists.newArrayList("200604000004800", "200604000007038");

    @Test
    public void allInPayInitOne() {
        allInPayPayChannelInit();
        merchantIdInit();
        temp();
    }

    public void temp() {
        addBizCode("TEST", BizTypeEnum.WITHHOLD, "200604000006882", "200604000007038");
        addBizCode("TEST", BizTypeEnum.CONTRACT_WITHHOLD, "200604000006882", "200604000007038");
    }

    public void allInPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.allInPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        BizCodeGather.normal().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "200604000004800", null);
            addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "200604000006882", null);
        });

        BizCodeGather.normalLanShan().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "200604000006882", null);
        });

        BizCodeGather.normalShare().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "200604000006882", merchantIdShareList.get(index()));
            addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "200604000006882", merchantIdShareList.get(index()));
        });

        BizCodeGather.corporateMerchPay().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.CORPORATE_MERCH_PAY, "200604000004800", null);
        });

        addBizCode("CCREPAY", BizTypeEnum.CERTIFICATION, "200604000006882", null);
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "200604000006882", null);
        addBizCode("LANSHAN_CARD", BizTypeEnum.CONTRACT_CERTIFICATION, "200604000006882", null);

        addMerchantId("商户号「交易成功+协议共享」", "200604000006882", "20060400000688204.p12");
        addMerchantId("商户号「交易成功+协议共享」注：协议支付该商户号成功率很低", "200604000004800", "20060400000480004.p12");
        addMerchantIdBad();
    }

    private int index() {
        return ThreadLocalRandom.current().nextInt(2);
    }

    private void addMerchantIdBad() {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.ALLINPAY, "200604000000445")
                .addText("merchantId", "200604000000445")
                .addText("userName", "20060400000044502")
                .addText("userPass", "12qwe")
                .addText("keyStorePassWord", "111111")
                .addFile("priKeyStoreName", "20060400000044502.p12")
                .build();
        merchantIdInfo.setMerchantName("商户号「交易失败」");
        merchantIdInfo.setMerchantDesc("该商户号由核心账务平台 - 交易支付组维护，未明确配置的含义时，禁止修改此项配置");
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addMerchantId(String merchantName, String merchantId, String priKeyFileName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.ALLINPAY, merchantId)
                .addText("userName", merchantId + "04")
                .addText("userPass", "111111")
                .addText("keyStorePassWord", "111111")
                .addFile("priKeyStoreName", TradeUtils.nvl(priKeyFileName, merchantId + "04.p12"))
                .build();
        merchantIdInfo.setMerchantName(merchantName);
        merchantIdInfo.setMerchantDesc("该商户号由核心账务平台 - 交易支付组维护，未明确配置的含义时，禁止修改此项配置");
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId, String shareMerchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.ALLINPAY, bizType, merchantId, shareMerchantId);
        bizCodeRepository.save(bizCodeConfig);
    }
}
