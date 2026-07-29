package cn.caijiajia.paymentengine.service.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/14 16:23
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class MsgProducerTest {

    @InjectMocks
    private MsgProducer msgProducer;

    @Mock
    private CjjRabbitTemplate rabbitTemplate;

    @Test
    public void jTest(){
        msgProducer.sendMessage("","",null);
    }
}
