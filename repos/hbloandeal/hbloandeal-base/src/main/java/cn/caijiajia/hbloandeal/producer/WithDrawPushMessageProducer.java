package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class WithDrawPushMessageProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    private static String SEND_MSG_TYPE_WITHDRAW_MSG = "hbloandeal.exchange.withDrawPushMsg";


    public void sendMessage(Object msg) {
        try {
            rabbitTemplate.convertAndSend(SEND_MSG_TYPE_WITHDRAW_MSG, null, msg);
        } catch (Exception e) {
            log.error("提现成功通知失败,消息内容:{}", JSON.toJSONString(msg), e);
        }
    }

}
