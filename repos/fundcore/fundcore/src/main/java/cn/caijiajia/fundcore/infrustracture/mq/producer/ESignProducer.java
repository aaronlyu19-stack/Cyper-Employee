package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.infrustracture.mq.constant.MqExchangeConstant;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * esign消息发送
 *
 * @Author wangjingyuan
 * @Date 2019-06-19 19:22
 * @Version 1.0
 **/
@Slf4j
@Service
public class ESignProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * esign消息推送
     *
     * @param eSignMsg
     */
    public void sendESignMessage(List<EsignMsg> eSignMsg) {
        try {
            rabbitTemplate.convertAndSend(MqExchangeConstant.ESIGN_EXCHANGE_NAME, null, eSignMsg);
        } catch (Exception e) {
            log.warn("推送ESign消息失败: " + JSON.toJSONString(eSignMsg), e);
        }
    }

    /**
     * 二次回签
     *
     * @param map
     */
    public void sendEsignSecond(EsignSecondSign map) {
        try {
            log.info("发送回灌消息：{}",JSON.toJSONString(map));
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_ESIGN_SECOND, null, map);
        } catch (Exception e) {
            log.warn("Failed to send lend fail reason msg into queue: " + JSON.toJSONString(map), e);
        }
    }
}
