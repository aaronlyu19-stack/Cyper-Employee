package cn.caijiajia.accountingoperation.producer;

import cn.caijiajia.accountingoperation.common.msg.*;
import cn.caijiajia.accountingoperation.constant.AccountingOperationExchange;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.List;

import static cn.caijiajia.accountingoperation.constant.AccountingOperationExchange.*;

@Component
@Slf4j
public class AccountingOperationProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    public void sendAdjustMsg(AccountingAdjustMsg<?> msg) {
        rabbitTemplate.convertAndSend(EXCHANGE_ACCOUNTING_ADJUST, null, msg);
    }

    /**
     * 人工扣款最终状态触达消息
     *
     * @param msg
     */
    public void sendManualDeductionResultMsg(ManualDeductionResultMsg msg) {

        rabbitTemplate.convertAndSend(EXCHANGE_REPAY_INFO, null, msg);
    }

    /**
     * 人工扣款最终状态触达消息-new
     *
     * @param manualDeductionResultMsg
     */
    public void sendManualDeductionResultMsgNew( ManualDeductResultNewMsg manualDeductionResultMsg) {

        rabbitTemplate.convertAndSend(SMS_REPAY_EXCHANGE, null, manualDeductionResultMsg);
    }


    /**
     * 线下还款每日发送邮件给指定人
     *
     * @param msg
     */
    public void sendRepayEmail(SendRepayEmailMsg msg) {
        rabbitTemplate.convertAndSend(AccountingOperationExchange.EMAIL_EXCHANGE, null, msg);
    }


    /**
     * 线下还款发送短信
     * @param offlineRepayReserveSmsMsg
     */
    public void sendOfflineRepayReserveSmsMsg(OfflineRepayReserveSmsMsg offlineRepayReserveSmsMsg){
        rabbitTemplate.convertAndSend(SMS_REPAY_EXCHANGE, null, offlineRepayReserveSmsMsg);
    }

    /**
     * 退汇成功后通知
     * @param remittanceBackMsg         退汇通知消息体
     */
    public void sendRemittanceMsg(RemittanceBackMsg remittanceBackMsg) {
        log.info("【退汇成功后通知】发送消息，消息：{}", remittanceBackMsg);
        rabbitTemplate.convertAndSend(AccountingOperationExchange.REMITTANCE_BACK_EXCHANGE, null, remittanceBackMsg);
    }

    /**
     * 发送账务调整bpm审批消息
     * @param accountAdjustSmsMsg
     */
    public void sendAccountAdjustSms2RDMsg(AccountAdjustSmsMsg accountAdjustSmsMsg){
        rabbitTemplate.convertAndSend(ADJUST_BPM_RESULT_EXCHANGE, null, accountAdjustSmsMsg);
    }

    /**
     * 发送调账完成消息
     * @param accountAdjustSmsMsg
     */
    public void sendWorkAdjustResultSms2RDMsg(AccountAdjustSmsMsg accountAdjustSmsMsg){
        rabbitTemplate.convertAndSend(WORK_ADJUST_DONE_EXCHANGE, null, accountAdjustSmsMsg);
    }

    /**
     * 批量打标完成消息
     * @param tagQueryResultMsg
     */
    public void sendTagResultDeliverMsg(TagQueryResultMsg tagQueryResultMsg){
        rabbitTemplate.convertAndSend(BATCH_TAG_DONE_EXCHANGE, null, tagQueryResultMsg);
    }


    /**
     * 订单解除归档消息
     * @param orderUnarchiveMsg 订单解除归档消息体
     */
    public void sendOrderUnarchiveMessage(OrderUnarchiveMsg orderUnarchiveMsg){
        rabbitTemplate.convertAndSend(ORDER_UNARCHIVE_EXCHANGE, null, orderUnarchiveMsg);
    }

    /**
     * pilot 批量挂账消息
     * @param batchChargeUpMsg  批量挂账消息体
     */
    public void sendChargeUpMsg(List<BatchChargeUpMsg> batchChargeUpMsg) {
        rabbitTemplate.convertAndSend(BATCH_CHARGE_UP_EXCHANGE, null, batchChargeUpMsg);
    }

    /**
     * 开票校验结果通知客服系统
     * @param msg 校验结果通知消息体
     */
    public void sendInvoiceCheckNotifyMsg(InvoiceCheckNotifyMsg msg) {
        log.info("sendInvoiceCheckNotifyMsg bizSerial={}", msg.getBizSerial());
        rabbitTemplate.convertAndSend(INVOICE_CHECK_NOTIFY_EXCHANGE, null, msg);
    }


//    /**
//     * 线下还款成功-发送短信
//     *
//     * @param msg
//     */
//    public void sendRepaySuccessSms(SendRepaySmsMsg msg) {
//        rabbitTemplate.convertAndSend(AccountingOperationExchange.SMS_REPAY_SUCCESS_EXCHANGE, null, msg);
//    }
//
//    /**
//     * 线下还款失败-发送短信
//     *
//     * @param msg
//     */
//    public void sendRepayFailSms(SendRepaySmsMsg msg) {
//        rabbitTemplate.convertAndSend(AccountingOperationExchange.SMS_REPAY_FAIL_EXCHANGE, null, msg);
//    }


//    /**
//     * 线下还款失败-发送短信
//     *
//     * @param msg
//     */
//    public void sendRepayFailSms(SendRepaySmsMsg msg) {
//        SendRepaySmsMsg msg2 = new SendRepaySmsMsg();
//        msg2.setTrigger("sms_repay_trigger_fail");
//        msg2.setMoney(4561);
//        // 对于不存在uid，需要发短信的场景，可以使用 00000000-0000-0000-0000-000000000000 作为uid，使用recMobile参数
//        msg2.setUid("00000000-0000-0000-0000-000000000000");
//        msg2.setRecMobile("15170059765");
//        msg2.setFailReason("测试12111");
//        msg2.setUrl("https://c.lattebank.com/apphq/hb/x1/tab/O");
//        rabbitTemplate.convertAndSend(AccountingOperationExchange.SMS_REPAY_FAIL_EXCHANGE, null, msg);
//    }

//    /**
//     * 线下还款每日发送邮件给指定人
//     *
//     * @param msg
//     */
//    public void sendRepayEmail(SendRepayEmailMsg msg) {
////        SendRepayEmailMsg msg2 = new SendRepayEmailMsg();
////        msg2.setTrigger("email_trigger");
////        msg2.setUid("0000-0000-0000-0000");
////        msg2.setEmail("xiajiyun@lattebank.com,xiajiyun123@163.com");
////        msg2.setData("20210703");
////        msg2.setNoMatchNum(12);
////        msg2.setNoAmountNum(3444);
//        rabbitTemplate.convertAndSend(AccountingOperationExchange.EMAIL_EXCHANGE, null, msg);
//    }
}
