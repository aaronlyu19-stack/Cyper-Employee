package cn.caijiajia.payment.test;

import cn.caijiajia.payment.service.common.paychannel.wechat.WeChatImpl;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@PropertySource("classpath:spring-config.properties")
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class AsyncRepayTest {

    @Autowired
    private WeChatImpl wechatImpl;

    @Test
    public void test01() {
        wechatImpl.getPayBizSerial();
    }
}
