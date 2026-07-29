package cn.caijiajia.payment.service.common.producer;

import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.NotifyEventEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.domain.bo.common.mail.EmailMsg;
import cn.caijiajia.payment.domain.bo.userpay.UserPayResultMsg;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayCallback;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.service.common.producer.bo.MerchPayResultMsg;
import cn.caijiajia.payment.common.constant.MessageQueueTopic;
import cn.caijiajia.payment.service.common.producer.bo.NotifyMsg;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Created by roderickWang on 2/23/17.
 */
@Slf4j
@Component
public class PaymentProducer {

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    /**
     * 老集群
     */
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendAppPayCallback(AppPayCallback message) {
        rabbitTemplate.convertAndSend(MessageQueueTopic.APP_PAY_CALLBACK, null, message);
    }

    public void sendMerchPayResult(MerchPayResultMsg message) {
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_RESULT)) {
            rabbitTemplate.convertAndSend(MessageQueueTopic.MERCH_PAY_RESULT, null, message);
        }
    }

    /**
     * 代收结果消息
     *
     * @param userPayResultMsg
     */
    public void sendUserPayResult(UserPayResultMsg userPayResultMsg) {
        rabbitTemplate.convertAndSend(MessageQueueTopic.USER_PAY_RESULT, null, userPayResultMsg);
    }

    public void handleMerchPayResult(PaymentTrans dbTransLog,PaymentTrans reqTransLog){
        if(TransType.MERCH_PAY.toString().equals(dbTransLog.getTransType())){
            sendMerchPayResult(MerchPayResultMsg.builder().bizSerial(dbTransLog.getBizSerial()).status(reqTransLog.getResult()).message(reqTransLog.getThirdPartyMessage()).build());
        }
    }

    /**
     * 发送通知消息
     *
     * @param notifyMsg
     */
    public void sendNotify(NotifyMsg notifyMsg) {
        NotifyEventEnum notifyEventEnum = notifyMsg.getNotifyEventEnum();
        Map<String, Object> msgData = notifyMsg.getMsgData();
        msgData.put("trigger", notifyEventEnum.getTrigger());
        msgData.put("userId", notifyMsg.getUserId());
        rabbitTemplate.convertAndSend(notifyEventEnum.getExchange(), null, msgData);
    }

    public void sendEmail(EmailMsg emailMsg) {
        rabbitTemplate.convertAndSend(MessageQueueTopic.EMAIL, null, emailMsg);
    }

}
