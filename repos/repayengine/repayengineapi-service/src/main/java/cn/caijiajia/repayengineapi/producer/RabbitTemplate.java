package cn.caijiajia.repayengineapi.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 消息发送
 * @description: 消息发送
 * @author: wuqingwu
 * @create: 2024/09/24 18:49
 */
@Slf4j
@Component("repayengineapiRabbitTemplate")
public class RabbitTemplate {


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送消息
     * @param msgTopic topic
     * @param routeKey routeKey
     * @param msgBody 消息体
     */
    public void sendMessage(String msgTopic, String routeKey, Object msgBody) {
        sendMessageWithAsyncSupported(rabbitTemplate, msgTopic, routeKey, msgBody);
    }


    /**
     * 发送消息
     * @param rabbitTemplate MQ实例对象
     * @param msgTopic topic
     * @param routeKey routeKey
     * @param msgBody 消息体
     */
    private void sendMessageWithAsyncSupported(CjjRabbitTemplate rabbitTemplate, String msgTopic, String routeKey, Object msgBody) {
        rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody);
    }
}
