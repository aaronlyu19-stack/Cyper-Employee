package cn.caijiajia.payment.service.paychannel.baidupay;

import cn.caijiajia.payment.service.configuration.Configs;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
@PropertySource("classpath:spring-config.properties")
public class BaiduPayServiceTest {


    @Autowired
    private BaiduPayService baiduPayService;

    @Autowired
    private Configs configs;


    @Test
    public void queryPayResult() throws Exception {
        baiduPayService.queryPayResult("12345678", null, null);

    }

    @Test
    public void cancelOrder() throws Exception {
        baiduPayService.cancelOrder("12345678", null, null);
    }

}
