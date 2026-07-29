package cn.caijiajia.repayengine.service.producer;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.MessageTopic;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.msg.*;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradebase.msg.EventHandleFailedMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author roderickWang
 * @date 2/23/17
 */
@Component
@Slf4j
public class RepayEngineProducer {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RabbitTemplate repayengineRabbitTemplate;

    @Autowired
    private Configs configs;

    /**
     * 统一还款结果消息
     */
    public void sendRepayResultMsg(RepayApplyResultMsg repayApplyResultMsg) {
        try {
            repayengineRabbitTemplate.sendMessage(MessageTopic.EXCHANGE_REPAY_RESULT, null, repayApplyResultMsg);
        } catch (Exception e) {
            String errorMessage = String.format(ErrorCode.COMMON_MESSAGE_PRODUCER_ERROR.getMsg(), MessageTopic.EXCHANGE_REPAY_RESULT);
            RE_LOG.error(e, LogPayLoad.of(errorMessage, repayApplyResultMsg));
            throw REExceptionUtils.newServerException(ErrorCode.COMMON_MESSAGE_PRODUCER_ERROR, MessageTopic.EXCHANGE_REPAY_RESULT);
        }
    }

    /**
     * 消息发送开关配置
     */
    public boolean canSenderMsg(String repayWay) {
        List<String> repayWayList = configs.getMessageSenderSwitch();
        if (CollectionUtils.isEmpty(repayWayList)) {
            return Boolean.FALSE;
        }
        return repayWayList.contains(repayWay);
    }

    /**
     * 统一还款返现结果消息
     * 暂支持结清返现成功结果消息，后续如需其他场景，扩展消息体即可
     * @param refundResultMsg 消息体
     */
    public void sendRefundResultMsg(RefundResultMsg refundResultMsg) {
        try {
            repayengineRabbitTemplate.sendMessage(MessageTopic.EXCHANGE_REFUND_RESULT, null, refundResultMsg);
        } catch (Exception e) {
            String errorMessage = String.format(ErrorCode.COMMON_MESSAGE_PRODUCER_ERROR.getMsg(), MessageTopic.EXCHANGE_REFUND_RESULT);
            RE_LOG.error(e, LogPayLoad.of(errorMessage, refundResultMsg));
            throw REExceptionUtils.newServerException(ErrorCode.COMMON_MESSAGE_PRODUCER_ERROR, MessageTopic.EXCHANGE_REFUND_RESULT);
        }
    }

}
