package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.fundcore.bo.reconv2.ClearingSettlementPlanSummaryMqBo;
import cn.caijiajia.fundcore.constant.mq.RabbitProducerConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class ReconMqSender {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;



    /**
     * 发送结算分期汇总消息
     * @param clearingSettlementPlanSummaryMqBo
     */
    public void sendSettlementPlanSummaryMessage(ClearingSettlementPlanSummaryMqBo clearingSettlementPlanSummaryMqBo){
        rabbitTemplate.convertAndSend(RabbitProducerConstants.EXCHANGE_FUNDCORE_CLEARING_SETTLEMENT_PLAN_SUMMARY_MSG, null, clearingSettlementPlanSummaryMqBo);

    }
}
