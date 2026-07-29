package cn.caijiajia.payment.service.common.notify;

import cn.caijiajia.payment.domain.bo.common.SendNotifyInput;
import cn.caijiajia.payment.domain.bo.common.SendNotifyOutput;
import cn.caijiajia.payment.service.common.INotifyService;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.common.producer.bo.NotifyMsg;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotifyServiceImpl implements INotifyService {

    @Autowired
    private PaymentProducer paymentProducer;

    @Override
    public SendNotifyOutput send(SendNotifyInput sendNotifyInput) {
        List<String> uidList = sendNotifyInput.getUidList();

        for (String uid : uidList) {
            NotifyMsg notifyMsg = new NotifyMsg();
            notifyMsg.setNotifyEventEnum(sendNotifyInput.getNotifyEventEnum());
            notifyMsg.setMsgData(sendNotifyInput.getMessageData());
            notifyMsg.setUserId(uid);
            paymentProducer.sendNotify(notifyMsg);
        }

        SendNotifyOutput sendNotifyOutput = SendNotifyOutput.builder().build();
        return sendNotifyOutput;
    }

}
