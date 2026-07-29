package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.common.constants.InvoiceCheckResultEnum;
import cn.caijiajia.accountingoperation.common.msg.RefundResultMsg;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.InvoiceCheckRecord;
import cn.caijiajia.accountingoperation.mapper.InvoiceCheckRecordMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InvoiceRefundCallbackService 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class InvoiceRefundCallbackServiceTest {

    @Mock
    private InvoiceCheckRecordMapper invoiceCheckRecordMapper;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private AccountingOperationProducer accountingOperationProducer;

    @InjectMocks
    private InvoiceRefundCallbackService invoiceRefundCallbackService;

    @Before
    public void setUp() {
    }

    private RefundResultMsg buildMsg(String orderNo, String refundBillNo, String refundStatus, String refundScene) {
        return RefundResultMsg.builder()
                .orderNo(orderNo)
                .refundBillNo(refundBillNo)
                .refundStatus(refundStatus)
                .refundScene(refundScene)
                .refundAmount(1000)
                .uid("UID001")
                .desc("test desc")
                .build();
    }

    // =================== handleRefundResult() ===================

    @Test
    public void handleRefundResult_nonInvoiceScene_skips() {
        RefundResultMsg msg = buildMsg("ORDER001", "BILL001", "SUCCESS", "OTHER_SCENE");
        invoiceRefundCallbackService.handleRefundResult(msg);

        // 不应查询数据库
        verify(invoiceCheckRecordMapper, never()).findAllByCondition(any());
    }

    @Test
    public void handleRefundResult_noRefundingRecord_warns() {
        RefundResultMsg msg = buildMsg("ORDER001", "BILL001", "SUCCESS", Constants.INVOICE_QUERY_REFUND_SCENE);
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        invoiceRefundCallbackService.handleRefundResult(msg);

        verify(invoiceCheckRecordMapper, never()).updateByPrimaryKey(any());
    }

    @Test
    public void handleRefundResult_noMatchedPrefix_warns() {
        InvoiceCheckRecord record = InvoiceCheckRecord.builder()
                .id(1L)
                .bizSerial("BIZ001")
                .orderNo("ORDER001")
                .checkResult(InvoiceCheckResultEnum.REFUNDING.name())
                .refundSerNo("DIFFERENT_PREFIX")
                .uid("UID001")
                .build();

        RefundResultMsg msg = buildMsg("ORDER001", "BILL001", "SUCCESS", Constants.INVOICE_QUERY_REFUND_SCENE);
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(record));

        invoiceRefundCallbackService.handleRefundResult(msg);

        verify(invoiceCheckRecordMapper, never()).updateByPrimaryKey(any());
    }

    @Test
    public void handleRefundResult_refundSuccess_updatesRecord() {
        InvoiceCheckRecord record = InvoiceCheckRecord.builder()
                .id(1L)
                .bizSerial("BIZ001")
                .orderNo("ORDER001")
                .checkResult(InvoiceCheckResultEnum.REFUNDING.name())
                .refundSerNo("BIZ001")
                .uid("UID001")
                .build();

        RefundResultMsg msg = buildMsg("ORDER001", "BIZ001_SUFFIX", "SUCCESS", Constants.INVOICE_QUERY_REFUND_SCENE);

        // 第一次调用: handleRefundResult 中查找 REFUNDING 记录
        // 第二次调用: checkBatchCompletion 中查找所有批次记录
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(record))
                .thenReturn(Lists.newArrayList(record)); // 已被更新为非REFUNDING

        invoiceRefundCallbackService.handleRefundResult(msg);

        verify(invoiceCheckRecordMapper).updateByPrimaryKey(argThat(r -> {
            InvoiceCheckRecord updated = (InvoiceCheckRecord) r;
            return InvoiceCheckResultEnum.REFUND_SUCCESS.name().equals(updated.getCheckResult());
        }));
    }

    @Test
    public void handleRefundResult_refundFailed_updatesRecord() {
        InvoiceCheckRecord record = InvoiceCheckRecord.builder()
                .id(1L)
                .bizSerial("BIZ001")
                .orderNo("ORDER001")
                .checkResult(InvoiceCheckResultEnum.REFUNDING.name())
                .refundSerNo("BIZ001")
                .uid("UID001")
                .build();

        RefundResultMsg msg = buildMsg("ORDER001", "BIZ001_SUFFIX", "FAILURE", Constants.INVOICE_QUERY_REFUND_SCENE);

        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(record))
                .thenReturn(Lists.newArrayList(record));

        invoiceRefundCallbackService.handleRefundResult(msg);

        verify(invoiceCheckRecordMapper).updateByPrimaryKey(argThat(r -> {
            InvoiceCheckRecord updated = (InvoiceCheckRecord) r;
            return InvoiceCheckResultEnum.REFUND_FAILED.name().equals(updated.getCheckResult());
        }));
    }

    // =================== checkBatchCompletion() ===================

    @Test
    public void checkBatchCompletion_allDone_sendsNotify() {
        InvoiceCheckRecord record = InvoiceCheckRecord.builder()
                .bizSerial("BIZ001")
                .orderNo("ORDER001")
                .checkResult(InvoiceCheckResultEnum.REFUND_SUCCESS.name())
                .uid("UID001")
                .build();
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(record));

        invoiceRefundCallbackService.checkBatchCompletion("BIZ001", "UID001");

        verify(accountingOperationProducer).sendInvoiceCheckNotifyMsg(any());
    }

    @Test
    public void checkBatchCompletion_stillRefunding_noNotify() {
        InvoiceCheckRecord record1 = InvoiceCheckRecord.builder()
                .bizSerial("BIZ001")
                .orderNo("ORDER001")
                .checkResult(InvoiceCheckResultEnum.REFUND_SUCCESS.name())
                .build();
        InvoiceCheckRecord record2 = InvoiceCheckRecord.builder()
                .bizSerial("BIZ001")
                .orderNo("ORDER002")
                .checkResult(InvoiceCheckResultEnum.REFUNDING.name())
                .build();
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(record1, record2));

        invoiceRefundCallbackService.checkBatchCompletion("BIZ001", "UID001");

        verify(accountingOperationProducer, never()).sendInvoiceCheckNotifyMsg(any());
    }
}
