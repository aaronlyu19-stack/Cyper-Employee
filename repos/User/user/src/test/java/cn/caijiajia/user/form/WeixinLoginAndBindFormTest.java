package cn.caijiajia.user.form;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class WeixinLoginAndBindFormTest extends BaseTest {

    @Test
    public void test() {
        WeixinLoginAndBindForm form = new WeixinLoginAndBindForm();

        try {
            form.validate();
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }
        try {
            form.setMobile(mobile());
            form.validate();
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }
        try {
            form.setCipherLoginPwd("A");
            form.validate();
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }

        try {
            form.setAppId("appid");
            form.validate();
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }

        try {
            form.setOpenId("openId");
            form.validate();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }

    }
}
