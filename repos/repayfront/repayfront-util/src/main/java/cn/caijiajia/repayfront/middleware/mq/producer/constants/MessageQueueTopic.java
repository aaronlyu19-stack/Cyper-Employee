package cn.caijiajia.repayfront.middleware.mq.producer.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
public enum MessageQueueTopic {
    /**
     * messageQueueTopic
     */
    REPAY_AUDIT_MONITOR("repayfront.exchange.repayAuditMonitor", "还款审核监控"),
    REPAY_AUDIT_RESULT("repayfront.exchange.repayAuditResult", "还款审核结果，对客短信"),
    ;

    @Getter
    private String exchange;

    @Getter
    private String caption;

    MessageQueueTopic(String exchange, String caption) {
        this.exchange = exchange;
        this.caption = caption;
    }
}
