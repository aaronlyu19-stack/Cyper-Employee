package cn.caijiajia.channelcore.test.rabbitmq;

import cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq.HellWordRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.HellWordRabbitMqRequest;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-11 15:18:12
*/
@Ignore
public class HellWordRabbitMqHandlerTest extends PowerMockBaseTest {
@InjectMocks
private HellWordRabbitMqHandler hellWordRabbitMqHandler;

    @Test
    public void handle() throws Exception {
        HellWordRabbitMqRequest mqRequest=new HellWordRabbitMqRequest();
        mqRequest.setName("");
        hellWordRabbitMqHandler.handle(mqRequest);
    }
}

