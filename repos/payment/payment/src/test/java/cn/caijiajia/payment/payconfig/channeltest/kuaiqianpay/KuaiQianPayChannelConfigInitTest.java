package cn.caijiajia.payment.payconfig.channeltest.kuaiqianpay;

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
    }

    public void kuaiQianPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.kuaiQianPay();
        payChannelRepository.save(payChannelInfo);
    }

    public void merchantIdInit() {
        addBizCode("TEXT_6882", BizTypeEnum.WITHHOLD, "999351045110006");
        addBizCode("TEXT_6882", BizTypeEnum.CONTRACT_WITHHOLD, "104110045112012");
        addBizCode("TEXT_4800", BizTypeEnum.WITHHOLD, "999351045110006");
        addBizCode("TEXT_4800", BizTypeEnum.CONTRACT_WITHHOLD, "104110045112012");
        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "104110045112012");
        addMerchantId("999351045110006", "35100125", "kuaiqiankey_99935104511000690.jks");
        addMerchantId("104110045112012", "00002012", "kuaiqiankey_10411004511201290.jks");
    }

    private void addMerchantId(String merchantId, String terminalId, String priKeyFileName) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.KUAIQIANPAY, merchantId)
                .addText("terminalId", terminalId)
                .addText("keyStorePassWord", "vpos123")
                .addFile("priKeyStoreName", priKeyFileName)
                .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.KUAIQIANPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
