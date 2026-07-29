package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.bo.LendStepMsg;
import cn.caijiajia.loanproduct.common.constant.MsgTopic;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * LendStepMsgProducer
 *
 * @author: huang_jiangling
 * @date: 2019-05-31
 **/
@Component
@Slf4j
public class LendStepMsgProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendLendStepMsg(LendStepMsg lendStepMsg) {
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LEND_STEP_INFO, null, lendStepMsg);
        } catch (Exception e) {
            log.error("Failed to send msg for lendStep,message content is:{}: " + JSON.toJSONString(lendStepMsg), e);
        }
    }
}
