package cn.caijiajia.repayfront.middleware.mq.producer;

import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditMonitorMsg;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditResultMsg;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
public interface IRepayMqProducer {

    /**
     * 还款审核监控消息
     */
    void sendRepayAuditMonitorMsg(RepayAuditMonitorMsg msg);

    /**
     * 还款审核结果消息，用于对客短信
     */
    void sendRepayAuditResultMsg(RepayAuditResultMsg msg);
}
