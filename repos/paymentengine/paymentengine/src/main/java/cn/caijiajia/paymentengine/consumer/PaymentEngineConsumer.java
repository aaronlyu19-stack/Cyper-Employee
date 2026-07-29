package cn.caijiajia.paymentengine.consumer;

import cn.caijiajia.bankgateway.common.dto.ValidationLogDto;
import cn.caijiajia.paymentengine.domain.bo.consumer.PayNotifyMessageBo;
import cn.caijiajia.paymentengine.domain.bo.pay.CloseTradeRequstBo;
import cn.caijiajia.paymentengine.service.card.IBindCardBizFlowService;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * @description payment engine 消费者
 * @date 2021-10-22
 */
@Component
@Slf4j
public class PaymentEngineConsumer {

    @Setter
    @Autowired
    private IPayService payService;
    @Setter
    @Autowired
    private IBindCardBizFlowService bindCardBizFlowService;

    /**
     * 接收支付消息
     *
     * @param message
     */
    public void receivePayNotify(@Payload Object message) {
        log.info("收到支付消息内容:{}", message instanceof String ? message : JSONObject.toJSONString(message));

        PayNotifyMessageBo payNotifyMessageBo;
        if (message instanceof String) {
            payNotifyMessageBo = JSONObject.parseObject(String.valueOf(message), PayNotifyMessageBo.class);
        } else {
            payNotifyMessageBo = JSONObject.parseObject(JSONObject.toJSONString(message), PayNotifyMessageBo.class);
        }

        if (PayNotifyMessageBo.PAY_NOTIFY_MESS_STATUS_CANCEL.equals(payNotifyMessageBo.getStatus())) {
            // 交易取消
            CloseTradeRequstBo closeTradeRequstBo = CloseTradeRequstBo.payNotifyMessage2CloseTradeRequest(payNotifyMessageBo);
            payService.closeTradeNotify(closeTradeRequstBo);
        }
    }

    public void receiveBindCardResult(@Payload Object message) {
        log.info("收到绑卡结果消息内容:{}", message instanceof String ? message : JSONObject.toJSONString(message));

        ValidationLogDto validationLogDto;
        if (message instanceof String) {
            validationLogDto = JSONObject.parseObject(String.valueOf(message), ValidationLogDto.class);
        } else {
            validationLogDto = JSONObject.parseObject(JSONObject.toJSONString(message), ValidationLogDto.class);
        }
        //拉起流程。
        bindCardBizFlowService.receiveBindCardResult(validationLogDto.getUid(),validationLogDto.getTransSerialNo());

    }

}
