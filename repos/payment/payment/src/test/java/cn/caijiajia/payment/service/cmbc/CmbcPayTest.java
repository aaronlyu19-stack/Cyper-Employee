package cn.caijiajia.payment.service.cmbc;

import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author liMingLiang
 * @date 2019-03-08
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class CmbcPayTest {

    @Autowired
    private RateLimiterClient rateLimiterClient;

//    @Before
//    public void setBefore(){
//        InitParameters.setContextPath("payment");
//    }

    @Test
    public void testClient(){

        rateLimiterClient.acquire("cmbc");
    }
    @Test
    public void testMerchPay() {
        MerchPayForm merchPayForm = new MerchPayForm();

        merchPayForm.setAmount(520);
        merchPayForm.setBizCode("FOCUS_LOAN");
        merchPayForm.setProduct("FLASH_PAY");
        merchPayForm.setName("李明亮");
        merchPayForm.setCardNo("6227002480810162425");
        merchPayForm.setCardType(CardTypeEnum.DEBIT);
        merchPayForm.setUid("mock_lml_uid");
        merchPayForm.setIdCardNo("410802199212020016");
        merchPayForm.setBizSerial("mock_biz_serial");

//        cmbcPay.merchPay();
//        TransResult transResult = paymentService.merchPay(merchPayForm);
//        System.out.println(JSON.toJSON(transResult));
    }

}
