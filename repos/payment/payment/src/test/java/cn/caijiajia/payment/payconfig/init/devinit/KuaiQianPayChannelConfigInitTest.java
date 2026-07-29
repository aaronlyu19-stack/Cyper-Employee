package cn.caijiajia.payment.payconfig.init.devinit;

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
public class KuaiQianPayChannelConfigInitTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void kuaiQianPayInitOne() {
        kuaiQianPayPayChannelInit();
        merchantIdInit();
        temp();
    }

    public void temp() {
        addBizCode("TEST", BizTypeEnum.WITHHOLD, "104110045112012");
        addBizCode("TEST", BizTypeEnum.CONTRACT_WITHHOLD, "104110045112012");
    }

    public void kuaiQianPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.kuaiQianPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        BizCodeGather.normal().forEach(bizCode -> {
            addBizCode(bizCode, BizTypeEnum.WITHHOLD, "104110045112012");
            addBizCode(bizCode, BizTypeEnum.CONTRACT_WITHHOLD, "104110045112012");
        });
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "104110045112012");

        // 普通
        addMerchantId("104110045112012", "快钱商户号「交易成功」", "00002012", "kuaiqiankey_10411004511201290.jks");
        // 非足额代扣专用
        addMerchantId("999351045110006", "快钱商户号「非足额代扣专用」", "35100125", "kuaiqiankey_99935104511000690.jks");
    }

    private void addMerchantId(String merchantId, String merchantName, String terminalId, String priKeyFileName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.KUAIQIANPAY, merchantId)
                .addText("terminalId", terminalId)
                .addText("keyStorePassWord", "vpos123")
                .addFile("priKeyStoreName", priKeyFileName)
                .build();
        merchantIdInfo.setMerchantName(merchantName);
        merchantIdInfo.setMerchantDesc("该商户号由核心账务平台 - 交易支付组维护，未明确配置的含义时，禁止修改此项配置");
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.KUAIQIANPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
