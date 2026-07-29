package cn.caijiajia.loancore.component.gateway;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
/**
 * Mq客户端
 */
@Component
public class MqClient {
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CjjRabbitTemplate rabbitTemplate;
    /**
     * 发送消息到指定的RabbitMQ交换机。
     * @param exchange 消息交换机名称
     * @param message  待发送的消息对象
     * @param <T>      消息对象的泛型类型
     */
    public  <T> void sendMq(String exchange,T message) {
        /**
         * 需要处理异常场景
         */
        try {
            rabbitTemplate.convertAndSend(exchange, null, message);
        } catch (Exception e) {
            String errorMessage = String.format("Failed to send MQ message. Exchange: %s, Message: %s", exchange, message);
            log.error(errorMessage, e);
        }
    }
}
