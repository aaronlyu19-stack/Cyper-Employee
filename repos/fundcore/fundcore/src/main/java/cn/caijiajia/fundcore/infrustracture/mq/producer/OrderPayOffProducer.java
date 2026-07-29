package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.infrustracture.mq.constant.MqExchangeConstant;
import cn.caijiajia.fundcore.infrustracture.mq.info.OrderPayOff;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author Zack
 * @since 2020-07-21
 */
@Component
@Slf4j
public class OrderPayOffProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public boolean sendOrderPayOffMessage(String orderNo) {
        return send(buildOrderPayOff(orderNo));
    }

    private OrderPayOff buildOrderPayOff(String orderNo) {
        return OrderPayOff.builder()
                .orderNo(orderNo)
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .orderStatus(StageOrderStatus.PAY_OFF.toString()).build();
    }

    /**
     * 发送轻资产订单结清清消息
     *
     * @param message
     * @return true:推送成功；false:推送失败
     */
    public boolean send(OrderPayOff message) {
        try {
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_ORDER_PAYOFF, null, message);
            return true;
        } catch (Exception e) {
            log.warn("推送结清消息失败: {}", JSON.toJSONString(message), e);
            return false;
        }
    }
}
