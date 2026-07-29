package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.accountsettlement.common.bo.msg.SpecialSettlementNoticeMsg;
import cn.caijiajia.fundcore.infrustracture.mq.constant.MqExchangeConstant;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 待结清消息推送
 *
 * @Author wangjingyuan
 * @Date 2019-09-26 13:49
 * @Version 1.0
 **/
@Slf4j
@Service
public class SettlementProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 待结清消息推送
     *
     * @param settlementNoticeMsg
     * @return true:推送成功；false:推送失败
     */
    public boolean sendSettlementMessage(SpecialSettlementNoticeMsg settlementNoticeMsg) {
        try {
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_SETTLEMENT, null, settlementNoticeMsg);
            return true;
        } catch (Exception e) {
            log.warn("推送待结清消息失败: " + JSON.toJSONString(settlementNoticeMsg), e);
            return false;
        }
    }

}
