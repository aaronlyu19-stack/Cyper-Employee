package cn.caijiajia.payment.service.corporatemerchpay;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.service.channel.PaymentService;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author liMingLiang
 * @date 2019-02-22
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class CorporateMerchPayTest {

    @Autowired
    private PaymentService paymentService;

    @Test
    public void testMerchPay() {
        MerchPayForm form = new MerchPayForm();
        form.setUid("corporate-merch-pay-sncfc");
        form.setName("苏宁消金公对公打款");
        form.setLargeAmount(30000000L);
        form.setBizSerial("mock_biz_serial");
        form.setAccountType(AccountTypeEnum.TO_C);
        form.setCardType(CardTypeEnum.DEBIT);
        form.setBizCode("SNCFC_MERCH_PAY");
        form.setCardNo("0");
//        paymentService.merchPay(form);
    }
}
