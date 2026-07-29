package cn.caijiajia.repayfront.middleware.mq.producer.service;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.repayfront.middleware.mq.producer.constants.MessageQueueTopic;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Slf4j
@Component
public class RepayFrontProducer {

    private static final Logger LOGGER = Logger.of(log);

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendFanout(MessageQueueTopic topic, Object msg) {
        try {
            rabbitTemplate.convertAndSend(topic.getExchange(), null, msg);
        } catch (RuntimeException e) {
            LOGGER.error(e, LogPayLoad.of("消息发送出现异常「" + topic.getExchange() + "」", msg));
            throw e;
        }
    }
}
