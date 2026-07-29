package cn.caijiajia.payment.payconfig.channeltest.cpcn;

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
public class CpcnPayChannelConfigInitTest {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void cpcnPayInitOne() {
//        cpcnPayPayChannelInit();
        merchantIdInit();
    }

    @Test
    public void cpcnPayPayChannelInit() {
        PayChannelInfo payChannelInfo = PayChannelBuilder.cpcnPay();
        payChannelRepository.save(payChannelInfo);
    }
    
    @Test
    public void merchantIdInit() {
//        addBizCode("TEXT_CPCN", BizTypeEnum.WITHHOLD, "006459");
//        addBizCode("TEXT_CPCN", BizTypeEnum.CONTRACT_WITHHOLD, "006459");
//        addBizCode("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION, "006459");

        addMerchantId("006459");

    }

    private void addMerchantId(String merchantId) {
        MerchantIdInfo merchantIdInfo = MerchantIdInfoFactory.create(PayChannelEnum.CPCNPAY, merchantId)
                .build();
        merchantIdRepository.save(merchantIdInfo);
    }

    private void addBizCode(String bizCode, BizTypeEnum bizType, String merchantId) {
        BizCodeConfig bizCodeConfig = BizCodeInfoFactory.build(bizCode, PayChannelEnum.CPCNPAY, bizType, merchantId, null);
        bizCodeRepository.save(bizCodeConfig);
    }
}
