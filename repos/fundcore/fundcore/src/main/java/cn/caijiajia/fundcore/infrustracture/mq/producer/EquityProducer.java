package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.bankgateway.common.bo.EquityOrderInfoBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 *  权益消息生产者
 *  @auth  ：majc
 *  @date  ：2025/6/24
 **/
@Slf4j
@Service
public class EquityProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_EQUITY_CHANGE_NOTIFY = "fundcore.equity.order.change.notify";


    public void sendEquityChangeNotify(EquityOrderInfoBo equityOrderInfoBo) {
        try {
            log.info("Send equity change notify msg into queue:,{}" , JSON.toJSONString(equityOrderInfoBo));
            rabbitTemplate.convertAndSend(EXCHANGE_EQUITY_CHANGE_NOTIFY, null, equityOrderInfoBo);
        } catch (Exception e) {
            log.warn("Failed to send equity change notify into queue: " + JSON.toJSONString(equityOrderInfoBo), e);
        }
    }

}
