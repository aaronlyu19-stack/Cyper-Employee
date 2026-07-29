package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.common.constants.InvoiceCheckResultEnum;
import cn.caijiajia.accountingoperation.common.constants.InvoiceInterceptCodeEnum;
import cn.caijiajia.accountingoperation.common.msg.InvoiceCheckNotifyMsg;
import cn.caijiajia.accountingoperation.common.msg.RefundResultMsg;
import cn.caijiajia.accountingoperation.common.resp.OrderCheckResult;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.InvoiceCheckRecord;
import cn.caijiajia.accountingoperation.mapper.InvoiceCheckRecordMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 开票校验退款回调处理 Service
 * <p>
 * 消费退款引擎的退款结果回调，完成以下处理：
 * 1. 根据 orderNo + refundBillNo 前缀匹配状态为 REFUNDING 的校验记录（invoice_check_record）
 * 2. 更新校验结果为 REFUND_SUCCESS 或 REFUND_FAILED
 * 3. 检查同批次（bizSerial）所有订单是否均已完成退款处理
 * 4. 全部完成时，发送开票校验完成通知消息（InvoiceCheckNotifyMsg）
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Service
@Slf4j
public class InvoiceRefundCallbackService {

    @Autowired
    private InvoiceCheckRecordMapper invoiceCheckRecordMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    /**
     * 处理退款结果回调
     * <p>
     * 根据 orderNo 查找状态为 REFUNDING 的校验记录，按 refundBillNo startsWith refundSerNo 前缀匹配，
     * 更新退款结果，并检查同批次是否全部处理完毕以触发通知。
     *
     * @param msg 退款结果消息，包含 orderNo、refundBillNo、refundStatus、refundAmount、desc 等
     */
    public void handleRefundResult(RefundResultMsg msg) {
        // 只处理开票查询场景的退款回调
        if (!Constants.INVOICE_QUERY_REFUND_SCENE.equals(msg.getRefundScene())) {
            log.info("handleRefundResult skip non-invoice-query scene refundScene={}", msg.getRefundScene());
            return;
        }

        String refundBillNo = msg.getRefundBillNo();
        String orderNo = msg.getOrderNo();

        // 分布式锁防止同订单并发回调导致重复通知
        String lockKey = "ACCOUNTINGOPERATION:INVOICE_REFUND_CALLBACK:" + orderNo;
        try {
            distributedLock.lock(lockKey);
            doHandleRefundResult(msg);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private void doHandleRefundResult(RefundResultMsg msg) {
        String refundBillNo = msg.getRefundBillNo();
        String orderNo = msg.getOrderNo();

        // 根据订单号 + REFUNDING状态查找对应校验记录，再按退款流水号前缀匹配
        Condition<InvoiceCheckRecord> condition = new Condition<>(InvoiceCheckRecord.class);
        condition.and()
                .andEqual(InvoiceCheckRecord::getOrderNo, orderNo)
                .andEqual(InvoiceCheckRecord::getCheckResult, InvoiceCheckResultEnum.REFUNDING.name());
        List<InvoiceCheckRecord> records = invoiceCheckRecordMapper.findAllByCondition(condition);

        if (CollectionUtils.isEmpty(records)) {
            log.warn("handleRefundResult no refunding record found orderNo={} refundBillNo={}", orderNo, refundBillNo);
            return;
        }

        // 按 refundBillNo startsWith record.refundSerNo 匹配
        Optional<InvoiceCheckRecord> matched = records.stream()
                .filter(r -> r.getRefundSerNo() != null && refundBillNo != null
                        && refundBillNo.startsWith(r.getRefundSerNo()))
                .findFirst();

        if (!matched.isPresent()) {
            log.warn("handleRefundResult no matched record by refundSerNo prefix orderNo={} refundBillNo={}", orderNo, refundBillNo);
            return;
        }

        InvoiceCheckRecord record = matched.get();

        // 根据退款结果更新校验状态
        boolean refundSuccess = "SUCCESS".equals(msg.getRefundStatus());
        if (refundSuccess) {
            record.setCheckResult(InvoiceCheckResultEnum.REFUND_SUCCESS.name());
            record.setInterceptCode(InvoiceInterceptCodeEnum.REFUND_CALLBACK_SUCCESS.getCode());
            record.setRemark("退款成功");
        } else {
            record.setCheckResult(InvoiceCheckResultEnum.REFUND_FAILED.name());
            record.setInterceptCode(InvoiceInterceptCodeEnum.REFUND_CALLBACK_FAILED.getCode());
            record.setRemark("退款失败: " + msg.getDesc());
        }
        record.setRefundAmount(msg.getRefundAmount());
        record.setRefundSerNo(refundBillNo);
        record.setUpdatedAt(new Date());

        invoiceCheckRecordMapper.updateByPrimaryKey(record);

        // 检查同批次所有订单是否处理完毕，完毕则发送通知
        checkBatchCompletion(record.getBizSerial(), record.getUid());
    }

    /**
     * 检查同批次所有订单退款是否全部处理完毕
     * <p>
     * 查询同 bizSerial 下所有校验记录，若无 REFUNDING 状态的记录，
     * 则构建 {@link InvoiceCheckNotifyMsg} 发送开票校验完成通知。
     *
     * @param bizSerial 业务流水号
     * @param uid       用户ID
     */
    public void checkBatchCompletion(String bizSerial, String uid) {
        Condition<InvoiceCheckRecord> batchCondition = new Condition<>(InvoiceCheckRecord.class);
        batchCondition.and().andEqual(InvoiceCheckRecord::getBizSerial, bizSerial);
        List<InvoiceCheckRecord> batchRecords = invoiceCheckRecordMapper.findAllByCondition(batchCondition);

        boolean allDone = batchRecords.stream()
                .noneMatch(r -> InvoiceCheckResultEnum.REFUNDING.name().equals(r.getCheckResult()));

        if (allDone) {
            log.info("invoiceCheck batch completed bizSerial={}", bizSerial);

            List<OrderCheckResult> checkResults = batchRecords.stream()
                    .map(r -> OrderCheckResult.builder()
                            .orderNo(r.getOrderNo())
                            .checkResult(r.getCheckResult())
                            .interceptCode(r.getInterceptCode())
                            .remark(r.getRemark())
                            .refundAmount(r.getRefundAmount())
                            .refundSerNo(r.getRefundSerNo())
                            .build())
                    .collect(Collectors.toList());

            InvoiceCheckNotifyMsg notifyMsg = InvoiceCheckNotifyMsg.builder()
                    .bizSerial(bizSerial)
                    .uid(uid)
                    .checkResults(checkResults)
                    .build();

            accountingOperationProducer.sendInvoiceCheckNotifyMsg(notifyMsg);
        }
    }
}
