package cn.caijiajia.repayfront.middleware.mq.producer.impl;

import cn.caijiajia.repayfront.middleware.mq.producer.IRepayMqProducer;
import cn.caijiajia.repayfront.middleware.mq.producer.constants.MessageQueueTopic;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditMonitorMsg;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditResultMsg;
import cn.caijiajia.repayfront.middleware.mq.producer.service.RepayFrontProducer;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Service
public class RepayMqProducerImpl implements IRepayMqProducer {

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private RepayFrontProducer repayFrontProducer;

    @Override
    public void sendRepayAuditMonitorMsg(RepayAuditMonitorMsg msg) {
        validator.validate(msg);
        repayFrontProducer.sendFanout(MessageQueueTopic.REPAY_AUDIT_MONITOR, msg);
    }

    @Override
    public void sendRepayAuditResultMsg(RepayAuditResultMsg msg) {
        validator.validate(msg);
        repayFrontProducer.sendFanout(MessageQueueTopic.REPAY_AUDIT_RESULT, msg);
    }
}
