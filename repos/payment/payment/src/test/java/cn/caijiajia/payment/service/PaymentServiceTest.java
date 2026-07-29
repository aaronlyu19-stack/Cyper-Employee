package cn.caijiajia.payment.service;

import cn.caijiajia.payment.common.req.UserPayReq;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.service.channel.PaymentService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

/**
 * @author LiLinZhi
 * @date 2018-02-23 上午10:37
 */
@Ignore
public class PaymentServiceTest {

    @Mock
    Configs configs;

    @InjectMocks
    private PaymentService paymentService = new PaymentService();

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void processUserPayFormTest() throws Exception {
        UserPayReq userPayReq = UserPayReq.builder().cardType(CardTypeEnum.DEBIT.toString()).build();
        UserPayForm form = new UserPayForm();

        Method method = PowerMockito.method(PaymentService.class, "processUserPayForm");
        method.invoke(paymentService, userPayReq, form);

        Assert.assertSame(1, form.getShareAmounts().size());
        Assert.assertSame(0, form.getShareAmounts().get(0));
        Assert.assertSame(CertificateType.ID_CARD, form.getCertificateType());
        Assert.assertSame(CardTypeEnum.DEBIT, form.getCardType());
    }

    @Test
    public void getRealBizCode() throws Exception {
        MerchPayForm form = new MerchPayForm();
        form.setBizCode("FOCUS_LOAN");

        Method method = PowerMockito.method(PaymentService.class, "getRealBizCode");

        when(configs.getPaymentMerchPayBizCodeProduct()).thenReturn(null);
        String realBizCode = (String)method.invoke(paymentService, form);
        Assert.assertEquals(form.getBizCode(), realBizCode);

        form.setProduct("");
        when(configs.getPaymentMerchPayBizCodeProduct()).thenReturn(null);
        realBizCode = (String)method.invoke(paymentService, form);
        Assert.assertEquals(form.getBizCode(), realBizCode);

        form.setProduct("STORE_PAY");
        when(configs.getPaymentMerchPayBizCodeProduct()).thenReturn(null);
        realBizCode  = (String)method.invoke(paymentService, form);
        Assert.assertEquals(form.getBizCode(), realBizCode);

        form.setProduct("FLASH_PAY");
        Map<String,String> map = new HashMap<>();
        map.put("FOCUS_LOAN_FLASH_PAY","CMBC");
        when(configs.getPaymentMerchPayBizCodeProduct()).thenReturn(map);
        realBizCode =  (String)method.invoke(paymentService, form);
        Assert.assertEquals("CMBC", realBizCode);

    }
}
