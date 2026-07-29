package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.insure.common.msg.SimpleInsureMsg;
import cn.caijiajia.loanproduct.common.constant.insure.InsureConstant;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class InsureProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendSimpleInsureMsg(SimpleInsureMsg simpleInsureMsg) {
        try {
            rabbitTemplate.convertAndSend(InsureConstant.INSURE_EXCHANGE_SIMPLE_INSURE, null, simpleInsureMsg);
        } catch (Exception e) {
            log.error("保险承保消息发送失败, 消息内容:{}", JSON.toJSONString(simpleInsureMsg), e);
            throw e;
        }

    }
}
