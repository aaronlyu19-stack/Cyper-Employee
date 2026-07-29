package cn.caijiajia.user.form;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class WeixinRegisterAndBindFormTest extends BaseTest {


    @Test
    public void test() {
        WeixinRegisterAndBindForm form = new WeixinRegisterAndBindForm();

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
        } catch (Exception e) {
            // unit test
        }

        try {
            form.setVcode("A");
            form.validate();
        } catch (Exception e) {
            // unit test
        }

        try {
            form.setSeqNo("A");
            form.validate();
        } catch (Exception e) {
            // unit test
        }

        try {
            form.setAppId("appid");
            form.validate();
        } catch (Exception e) {
            // unit test
        }

        form.setOpenId("openId");
        form.validate();

    }
}
