package cn.caijiajia.payment.test;

import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.service.common.paychannel.nowpay.NowPayImpl;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Created by roderickWang on 3/6/17.
 */
@Ignore
public class NowPayTest {
    @InjectMocks
    private NowPayImpl nowPay;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetPayParams() throws NoSuchFieldException, IllegalAccessException {

        setPrivateProp("notifyUrl", "http://openapi");
        setPrivateProp("appId", "appId");
        setPrivateProp("secretKey", "123");


        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBody("body");
        Map<String, String> payParams = nowPay.getPayParams(form);
    }

    private void setPrivateProp(String key, String val) throws NoSuchFieldException, IllegalAccessException {
        Field field = NowPayImpl.class.getDeclaredField(key);
        field.setAccessible(true);
        field.set(nowPay, val);
    }

}
