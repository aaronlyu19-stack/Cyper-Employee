package cn.sunline.cls.own.batch.message;

import cn.sunline.cls.base.facility.message.consumer.bo.LoanArchRollbackMsg;
import cn.sunline.cls.own.batch.datamigrate.arch.LoanArchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * desc:消息消费
 *
 * @author 1+7
 * @date 2025/9/11 6:11 PM
 */
@Component
public class LoanCommonConsumer {

    Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanArchService loanArchService;

    /**
     * 接收订单解除归档消息
     *
     * @param msg 订单解除归档消息体
     */
    public void loanArchRollback(@Payload LoanArchRollbackMsg msg) {
        try {
            loanArchService.rollbackLoanInfo(msg.getOrderNo());
        } catch (Exception e) {
            log.warn("uid:{},billNo:{} 归档捞回失败，失败信息:{}", msg.getUid(), msg.getOrderNo(), e.getMessage(), e);
        }

    }
}
