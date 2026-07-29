package cn.caijiajia.payment.service.test;

import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.service.channel.PaymentService;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class PaymentServiceTest {

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Autowired
    @InjectMocks
    private PaymentService paymentService;


    @Test
    public void userPay() {

        UserPayForm form = new UserPayForm();
        form.setUid("sit00000-49d2-4af1-adae-be57fb57fdfd");
        form.setBizSerial("SIT20180419000010102");
        form.setAmount(1);
        form.setBizCode("HNBHFB");
        form.setCardNo("6228480038951759976");
        form.setCardType(CardTypeEnum.DEBIT);
        form.setCertificateNo("371122199104061836");
        form.setName("李林志");
        paymentService.userPay(form);
    }
}
