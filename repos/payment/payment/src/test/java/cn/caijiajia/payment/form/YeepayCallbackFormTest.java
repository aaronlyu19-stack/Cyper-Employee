package cn.caijiajia.payment.form;

import cn.caijiajia.payment.Application;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;


@SpringBootTest(classes = Application.class)
public class YeepayCallbackFormTest {

    @Test
    public void test1(){
        System.out.println( new YeepayCallbackForm().toString());
    }

}
