package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.common.msg.RefundResultMsg;
import cn.caijiajia.accountingoperation.service.invoice.InvoiceRefundCallbackService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/*** 退款结果MQ消费者
 * <p>
 * 消费退款引擎的退款结果回调消息，更新开票校验记录（invoice_check_record）的退款状态。
 * 当同批次所有订单退款处理完毕后，发送开票校验完成通知消息。
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Component
@Slf4j
public class RefundResultConsumer {

    @Autowired
    private InvoiceRefundCallbackService invoiceRefundCallbackService;

    /**
     * 接收退款结果消息
     * <p>
     * 解析退款结果，委托 {@link InvoiceRefundCallbackService#handleRefundResult} 处理：
     * 1. 根据 refundSerNo 匹配退款中的校验记录
     * 2. 更新校验结果为 REFUND_SUCCESS 或 REFUND_FAILED
     * 3. 检查同批次是否全部完成，完成则发送通知
     *
     * @param message JSON格式的退款结果消息 {@link RefundResultMsg}
     */
    public void receiveRefundResult(@Payload String message) {
        log.info("receiveRefundResult message={}", message);
        try {
            RefundResultMsg msg = JSON.parseObject(message, RefundResultMsg.class);
            invoiceRefundCallbackService.handleRefundResult(msg);
        } catch (IllegalArgumentException e) {
            // 消息解析等业务异常，不重试
            log.error("receiveRefundResult parse error message={}", message, e);
        } catch (Exception e) {
            log.error("receiveRefundResult error message={}", message, e);
            throw e;
        }
    }
}
