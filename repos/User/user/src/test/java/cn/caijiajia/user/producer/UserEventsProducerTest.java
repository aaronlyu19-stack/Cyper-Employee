package cn.caijiajia.user.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.common.msg.DoubleWriteMsg;
import cn.caijiajia.user.common.msg.LoginMsg;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@RunWith(MockitoJUnitRunner.class)
public class UserEventsProducerTest extends BaseTest {

    @InjectMocks
    private UserEventsProducer userEventsProducer;
    @Mock
    private CjjRabbitTemplate rabbitTemplate;


    @Before
    public void convertAndSend() {
        PowerMockito.doNothing().when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    public void testSendSignUp2() throws Exception {
        try {
            userEventsProducer.sendSignUp(uid(), mobile(), "");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendSignUp1() throws Exception {
        try {
            userEventsProducer.sendSignUp(uid(), mobile(), "", null, null, null, null);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSignUpWithApi() throws Exception {
        try {
            userEventsProducer.signUpWithApi(uid(), mobile());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendRegisteredUserSignUpAgain() throws Exception {
        try {
            userEventsProducer.sendRegisteredUserSignUpAgain(uid(), mobile(), new Date());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendDeviceActivationMsg() throws Exception {
        try {
            userEventsProducer.sendDeviceActivationMsg(Collections.emptyMap());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendFistLoginOnApp() throws Exception {
        try {
            userEventsProducer.sendFistLoginOnApp(uid(), appName(), mobile(), System.currentTimeMillis(), deviceInfo(), "");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendWeixinBindAccount() throws Exception {
        try {
            userEventsProducer.sendWeixinBindAccount(uid(), "", "", "");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendWeixinFollow() throws Exception {
        try {
            userEventsProducer.sendWeixinFollow(Collections.emptyMap());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendLoginMsg() throws Exception {
        try {
            LoginMsg loginMsg = new LoginMsg();
            loginMsg.setCjjid(cjjId());
            userEventsProducer.sendLoginMsg(loginMsg);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testCreateLatteUser() throws Exception {
        try {
            userEventsProducer.createLatteUser(appName(), uid(), mobile(), deviceInfo());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testLatteLogin() throws Exception {
        try {
            userEventsProducer.latteLogin(appName(), uid(), mobile(), deviceInfo());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testCloseAccount() throws Exception {
        try {
            userEventsProducer.closeAccount(new HashMap<>());
            userEventsProducer.closeAccount(new HashMap<>(Collections.singletonMap(uid(), mobile())));
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testSendFillDeviceOaidMsg() throws Exception {
        try {
            userEventsProducer.sendFillDeviceOaidMsg(new HashMap<>());
            userEventsProducer.sendFillDeviceOaidMsg(new HashMap<>(Collections.singletonMap(uid(), mobile())));
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testWrongPswdNoti() throws Exception {
        try {
            userEventsProducer.wrongPswdNoti(uid(), 1);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testDoubleWrite() throws Exception {
        try {
            DoubleWriteMsg doubleWriteMsg = new DoubleWriteMsg();
            userEventsProducer.doubleWrite(doubleWriteMsg);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


}
