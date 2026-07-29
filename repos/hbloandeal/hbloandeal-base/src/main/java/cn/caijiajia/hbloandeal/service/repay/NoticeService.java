package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.DeductChannelEnum;
import cn.caijiajia.hbloandeal.common.enums.RepayChannel;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.service.RepayLogService;
import cn.caijiajia.loan.common.req.repay.RepaymentMsgReq;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.loanutil.enums.NotificationEventEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/7/27
 */
@Slf4j
@Service
public class NoticeService {

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private RepayLogService repayLogService;

    /**
     * 借还详情还款交易发送消息
     */
    @BizAopSlice(scenario = BizScenario.DETAIL_REPAY_RESULT)
    public void sendRepaymentResultNotice(RepayLog repayLog, TransStatusEnum transStatus, String lockSerial) {
        log.info("发送还款短信：repayLog===" + JSON.toJSONString(repayLog));
        RepaymentMsgReq repaymentMsgReq = new RepaymentMsgReq();
        if (repayLog == null) {
            return;
        }
        if (StringUtils.isNotEmpty(repayLog.getRepayCardId())) {
            CardBo cardBo = cardDelegator.getCardsByCardId(repayLog.getRepayCardId());
            repaymentMsgReq.setCardBo(cardBo);
        }
        repaymentMsgReq.setChannel(repayLog.getRepayChannel());
        if (TransStatusEnum.PAY_SUCCESS.equals(transStatus)) {
            repaymentMsgReq.setNotificationEventEnum(NotificationEventEnum.MANUAL_REPAY_SUCCESS);
        }
        if (TransStatusEnum.PAY_PART_SUCCESS.equals(transStatus)) {
            repaymentMsgReq.setNotificationEventEnum(NotificationEventEnum.REPAY_PARTIAL_SUCCESS);
            repaymentMsgReq.setMessage(repayLog.getFailCause());
        }
        if (TransStatusEnum.PAY_FAILED.equals(transStatus)) {
            repaymentMsgReq.setNotificationEventEnum(NotificationEventEnum.REPAY_FAIL);
            repaymentMsgReq.setMessage(repayLog.getFailCause());
        }
        repaymentMsgReq.setDeductType(DeductTypeEnum.MANUAL_REPAY.name());
        repaymentMsgReq.setRepayAmount(repayLog.getRepayAmount());
        repaymentMsgReq.setSuccessMoney(repayLog.getSuccessAmount());
        repaymentMsgReq.setTransLogId(lockSerial);
        repaymentMsgReq.setUid(repayLog.getUid());
        repaymentMsgReq.setChannel(repayLog.getRepayChannel());
        if (TransStatusEnum.PAY_PART_SUCCESS.equals(transStatus) || TransStatusEnum.PAY_SUCCESS.equals(transStatus)) {
            int deductAmount = repayLogService.getDeductAmount(repayLog);
            if (deductAmount > 0) {
                repaymentMsgReq.setEarlySettleReduceAmount(deductAmount);
            }
        }
        if (RepayChannel.WECHAT.name().equals(repayLog.getRepayChannel())) {
            repaymentMsgReq.setChannel(DeductChannelEnum.WECHATPAY.name());
        }
        if (TransStatusEnum.PAY_FAILED.equals(transStatus) || TransStatusEnum.PAY_SUCCESS.equals(transStatus)) {
            loanDelegator.sendRepaymentResultNotice(repaymentMsgReq);
        }
        if (TransStatusEnum.PAY_PART_SUCCESS.equals(transStatus)) {
            loanDelegator.sendSplitRepaymentResultNotice(repaymentMsgReq);
        }
    }

    /**
     * 微信还款发送短信
     */
    public void sendWeChatResultNotice(RepayLog repayLog, String lockSerial) {
        RepaymentMsgReq repaymentMsgReq = RepaymentMsgReq.builder()
                .deductType(DeductTypeEnum.MANUAL_REPAY.name())
                .repayAmount(repayLog.getRepayAmount())
                .notificationEventEnum(NotificationEventEnum.MANUAL_REPAY_SUCCESS)
                .transLogId(lockSerial)
                .uid(repayLog.getUid())
                .channel(cn.caijiajia.loanproduct.common.constant.DeductChannelEnum.WECHATPAY.toString())
                .build();

        if (TransStatusEnum.PAY_FAILED.name().equals(repayLog.getStatus())) {
            repaymentMsgReq.setNotificationEventEnum(NotificationEventEnum.REPAY_FAIL);
            repaymentMsgReq.setMessage(repayLog.getFailCause());
        } else {
            int deductAmount = repayLogService.getDeductAmount(repayLog);
            if (deductAmount > 0) {
                repaymentMsgReq.setEarlySettleReduceAmount(deductAmount);
            }
        }

        loanDelegator.sendRepaymentResultNotice(repaymentMsgReq);
    }

}
