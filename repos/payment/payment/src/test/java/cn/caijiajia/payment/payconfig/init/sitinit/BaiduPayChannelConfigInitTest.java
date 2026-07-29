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

    private static final PayLog PAY_LOG = PayLog.of(log);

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
        temp();
    }

    public void temp() {
        addBizCode("TEST", BizTypeEnum.WITHHOLD, "1000132454");
    }

    public void baiduPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.baiDuPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        BizCodeGather.normal().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "1000132454");
        });

        BizCodeGather.normalLanShan().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "1000132454");
        });

        BizCodeGather.normalShare().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "1000132454");
        });

        addMerchantId("1000132454", "n7SHGuJyxaXx5P5vfTDTtesNrfBXyDcU", "商户号「交易成功」");
        addMerchantId("1500000001", "s5jtKWmyKZDvQR97reTeG6VUPjx7zFYZ", "商户号「交易失败」");
        addMerchantId("9000100005", "s5jtKWmyKZDvQR97reTeG6VUPjx7zFYZ", "商户号「交易失败」");
    }

    private void addMerchantId(String merchantId, String signKey, String merchantName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.BAIDUFULLCARDPAY, merchantId)
                .addText("signKey", signKey)
                .build();
        merchantIdInfo.setMerchantName("商户号「交易成功」");
        merchantIdInfo.setMerchantDesc("该商户号由核心账务平台 - 交易支付组维护，未明确配置的含义时，禁止修改此项配置");
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.BAIDUFULLCARDPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
