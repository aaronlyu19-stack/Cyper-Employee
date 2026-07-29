package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/9/2 18:28
 */
public class HelloCreditResultRabbitMqHandlerTest {

    @InjectMocks
    private HelloCreditResultRabbitMqHandler handler;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        handler.handle(new CreditResultRabbitMqRequest());
    }
}