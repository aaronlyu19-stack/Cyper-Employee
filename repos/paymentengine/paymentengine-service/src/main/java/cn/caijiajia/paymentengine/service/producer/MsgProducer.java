package cn.caijiajia.paymentengine.service.producer;

import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/06 17:59
 */
@Component
@Slf4j
public class MsgProducer {

    @Autowired
    private CjjRabbitTemplate rabbitTemplate;


    public void sendMessage(String msgTopic, String routeKey, Object msgBody) {
        try {
            rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody);
        } catch (Exception e) {
            log.warn(HBCode.COMMON_MESSAGE_PRODUCER_ERROR.getMsg(),msgTopic,e);
            throw PEExceptionUtils.newServerException(HBCode.COMMON_MESSAGE_PRODUCER_ERROR.getCode(),String.format(HBCode.COMMON_MESSAGE_PRODUCER_ERROR.getMsg(),msgTopic));
        }
    }
}
