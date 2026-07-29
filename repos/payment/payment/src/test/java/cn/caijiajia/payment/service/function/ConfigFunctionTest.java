package cn.caijiajia.payment.service.function;

import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import org.junit.Assert;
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
public class ConfigFunctionTest {

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Test
    public void test() {
        String str = configFunctions.replaceSerialToken("kq1234567", 2);
        Assert.assertEquals("kq1234567", str);

        String str2 = configFunctions.replaceSerialToken("201912301114567", 0);
        Assert.assertEquals("201912301114567", str2);
    }
}
