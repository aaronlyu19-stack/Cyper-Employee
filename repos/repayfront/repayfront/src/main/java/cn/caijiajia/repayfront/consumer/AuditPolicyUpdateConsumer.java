package cn.caijiajia.repayfront.consumer;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayfront.audit.dto.bpm.input.BpmResultMsgInput;
import cn.caijiajia.repayfront.audit.dto.bpm.output.BpmResultMsgOutput;
import cn.caijiajia.repayfront.audit.service.IBpmResultService;
import cn.caijiajia.repayfront.constants.TradeStatus;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.middleware.mq.consumer.dto.RepayAuditBpmResultMsg;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Slf4j
@Component
public class AuditPolicyUpdateConsumer {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IBpmResultService bpmResultService;

    @Autowired
    private RepayPropertyValidator validator;

    public void accepted(@Payload RepayAuditBpmResultMsg msg) {
        LOGGER.info(LogPayLoad.of("审批规则更新BPM工单审批结果消息：审批通过", msg));
        resultUpdate(BpmResultMsgInput.builder()
            .bizSerial(msg.getBizSerial())
            .operator(msg.getOperator())
            .bpmAuditStatus(BpmStatus.STATUS_APPROVED)
            .build());
    }

    public void rejected(@Payload RepayAuditBpmResultMsg msg) {
        LOGGER.info(LogPayLoad.of("审批规则更新BPM工单审批结果消息：审批拒绝", msg));
        resultUpdate(BpmResultMsgInput.builder()
            .bizSerial(msg.getBizSerial())
            .operator(msg.getOperator())
            .bpmAuditStatus(BpmStatus.STATUS_REJECTED)
            .build());
    }

    public void expired(@Payload RepayAuditBpmResultMsg msg) {
        LOGGER.info(LogPayLoad.of("审批规则更新BPM工单审批结果消息：审批过期", msg));
        resultUpdate(BpmResultMsgInput.builder()
            .bizSerial(msg.getBizSerial())
            .operator(msg.getOperator())
            .bpmAuditStatus(BpmStatus.STATUS_EXPIRED)
            .build());
    }

    private void resultUpdate(BpmResultMsgInput input) {
        try {
            validator.validate(input);
            BpmResultMsgOutput output = bpmResultService.bpmAuditPolicyUpdateResult(input);
            if (output.getStatus() != TradeStatus.SUCCESS) {
                LOGGER.error(null, LogPayLoad.of("消息消费失败，请排查", output));
            }
        } catch (CjjClientException e) {
            LOGGER.warn(e, LogPayLoad.of("消息消费异常", input));
            throw e;
        } catch (Exception e) {
            LOGGER.error(e, LogPayLoad.of("消息消费异常", input));
            throw e;
        }
    }
}
