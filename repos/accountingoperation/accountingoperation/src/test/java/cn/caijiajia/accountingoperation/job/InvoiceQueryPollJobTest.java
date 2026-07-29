package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.bo.RefundCompensationBo;
import cn.caijiajia.accountingoperation.bo.RefundLoanRepaidBo;
import cn.caijiajia.accountingoperation.common.constants.InvoiceQueryStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.RepayInvoiceDetailDTO;
import cn.caijiajia.accountingoperation.domain.InvoiceQueryRecord;
import cn.caijiajia.accountingoperation.mapper.InvoiceQueryRecordMapper;
import cn.caijiajia.accountingoperation.proxy.OneServiceProxy;
import cn.caijiajia.accountingoperation.proxy.dto.OneServiceAsyncResult;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InvoiceQueryPollJob 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class InvoiceQueryPollJobTest {

    @Mock
    private InvoiceQueryRecordMapper invoiceQueryRecordMapper;

    @Mock
    private OneServiceProxy oneServiceProxy;

    @Mock
    private RefundService refundService;

    @InjectMocks
    private InvoiceQueryPollJob invoiceQueryPollJob;

    private static final String ORDER_NO = "ORDER001";
    private static final String QUERY_ID = "QID001";

    @Before
    public void setUp() {
    }

    // =================== execute ===================

    @Test
    public void execute_noProcessingRecords_returnsSuccess() {
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());
        verify(oneServiceProxy, never()).fetchData(anyString());
    }

    @Test
    public void execute_oneSuccessRecord_filtersByOrderNoAndUpdatesRefund() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));

        List<Map<String, Object>> jsonData = buildJsonData(
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(1).build(),
                RepayInvoiceDetailDTO.builder().orderNo("OTHER_ORDER").termNo(1).build()
        );
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.SUCCESS).jsonData(jsonData).build()
        );

        RefundCompensationBo compensationBo = buildCompensationBo(ORDER_NO, 100, 200, 50);
        when(refundService.getRefundCompensationWithoutUser(anyList())).thenReturn(Lists.newArrayList(compensationBo));

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());

        // 验证update传入的record状态为SUCCESS
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper, atLeastOnce()).update(captor.capture(), any(Condition.class));
        InvoiceQueryRecord updated = captor.getAllValues().stream()
                .filter(r -> InvoiceQueryStatusEnum.SUCCESS.name().equals(r.getStatus()))
                .findFirst().orElse(null);
        assertNotNull(updated);
        assertEquals(ORDER_NO, updated.getOrderNo());

        // 验证result只包含当前订单的数据，且退款金额已更新
        List<RepayInvoiceDetailDTO> resultDetails = JSON.parseObject(updated.getResult(),
                new TypeReference<List<RepayInvoiceDetailDTO>>() {});
        assertEquals(1, resultDetails.size());
        assertEquals(ORDER_NO, resultDetails.get(0).getOrderNo());
        assertEquals(0, new BigDecimal(350).compareTo(resultDetails.get(0).getRefundAmt()));
    }

    @Test
    public void execute_oneFailedRecord_marksAsFailed() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.FAIL).build()
        );

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper).update(captor.capture(), any(Condition.class));
        assertEquals(InvoiceQueryStatusEnum.FAILED.name(), captor.getValue().getStatus());
        assertTrue(captor.getValue().getFailReason().contains("FAIL"));
    }

    @Test
    public void execute_oneCancelRecord_marksAsFailed() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.CANCEL).build()
        );

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper).update(captor.capture(), any(Condition.class));
        assertEquals(InvoiceQueryStatusEnum.FAILED.name(), captor.getValue().getStatus());
    }

    @Test
    public void execute_oneWaitRecord_incrementsRetryCount() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.WAIT).build()
        );

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper).update(captor.capture(), any(Condition.class));
        assertEquals(Integer.valueOf(1), captor.getValue().getRetryCount());
    }

    @Test
    public void execute_maxRetryReached_marksAsFailed() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 500);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper).update(captor.capture(), any(Condition.class));
        assertEquals(InvoiceQueryStatusEnum.FAILED.name(), captor.getValue().getStatus());
        assertEquals("查询超时，已达最大重试次数", captor.getValue().getFailReason());
        // 不应调用OneService
        verify(oneServiceProxy, never()).fetchData(anyString());
    }

    @Test
    public void execute_retryCountNull_defaultsToZero() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, null);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.WAIT).build()
        );

        invoiceQueryPollJob.execute(null);

        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper).update(captor.capture(), any(Condition.class));
        // retryCount从null默认为0，递增后为1
        assertEquals(Integer.valueOf(1), captor.getValue().getRetryCount());
    }

    // =================== refundAmt计算 ===================

    @Test
    public void execute_success_refundAmtCalculation() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));

        List<Map<String, Object>> jsonData = buildJsonData(
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(1).build()
        );
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.SUCCESS).jsonData(jsonData).build()
        );

        // rebateRefunded=100, repayRefunded=200, couponRefunded=50 => refundAmt=350
        RefundCompensationBo compensationBo = buildCompensationBo(ORDER_NO, 100, 200, 50);
        when(refundService.getRefundCompensationWithoutUser(anyList())).thenReturn(Lists.newArrayList(compensationBo));

        invoiceQueryPollJob.execute(null);

        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper, atLeastOnce()).update(captor.capture(), any(Condition.class));
        InvoiceQueryRecord updated = captor.getAllValues().stream()
                .filter(r -> InvoiceQueryStatusEnum.SUCCESS.name().equals(r.getStatus()))
                .findFirst().orElse(null);
        assertNotNull(updated);

        List<RepayInvoiceDetailDTO> resultDetails = JSON.parseObject(updated.getResult(),
                new TypeReference<List<RepayInvoiceDetailDTO>>() {});
        assertEquals(0, new BigDecimal(350).compareTo(resultDetails.get(0).getRefundAmt()));
    }

    @Test
    public void execute_success_refundAmtOnlyUpdatesMinTermNo() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));

        // 3条分期：termNo=1,2,3
        List<Map<String, Object>> jsonData = buildJsonData(
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(3).build(),
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(1).build(),
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(2).build()
        );
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.SUCCESS).jsonData(jsonData).build()
        );

        RefundCompensationBo compensationBo = buildCompensationBo(ORDER_NO, 100, 200, 50);
        when(refundService.getRefundCompensationWithoutUser(anyList())).thenReturn(Lists.newArrayList(compensationBo));

        invoiceQueryPollJob.execute(null);

        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper, atLeastOnce()).update(captor.capture(), any(Condition.class));
        InvoiceQueryRecord updated = captor.getAllValues().stream()
                .filter(r -> InvoiceQueryStatusEnum.SUCCESS.name().equals(r.getStatus()))
                .findFirst().orElse(null);
        assertNotNull(updated);

        List<RepayInvoiceDetailDTO> resultDetails = JSON.parseObject(updated.getResult(),
                new TypeReference<List<RepayInvoiceDetailDTO>>() {});
        // 3条分期都保留
        assertEquals(3, resultDetails.size());

        // 只有termNo=1的记录退款金额被更新
        RepayInvoiceDetailDTO term1 = resultDetails.stream().filter(d -> d.getTermNo() == 1).findFirst().orElse(null);
        RepayInvoiceDetailDTO term2 = resultDetails.stream().filter(d -> d.getTermNo() == 2).findFirst().orElse(null);
        RepayInvoiceDetailDTO term3 = resultDetails.stream().filter(d -> d.getTermNo() == 3).findFirst().orElse(null);

        assertNotNull(term1);
        assertEquals(0, new BigDecimal(350).compareTo(term1.getRefundAmt()));
        assertNull(term2.getRefundAmt());
        assertNull(term3.getRefundAmt());
    }

    // =================== refund查询异常 ===================

    @Test
    public void execute_refundServiceThrows_skipRefundUpdate() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));

        List<Map<String, Object>> jsonData = buildJsonData(
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(1).build()
        );
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.SUCCESS).jsonData(jsonData).build()
        );
        when(refundService.getRefundCompensationWithoutUser(anyList())).thenThrow(new RuntimeException("loancore down"));

        JobResult result = invoiceQueryPollJob.execute(null);

        // 异常被catch，retryCount递增
        assertEquals("0", result.getCode());
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper, atLeastOnce()).update(captor.capture(), any(Condition.class));
        // CjjServerException被pollSingleRecord catch，进入updateRetryCount
        assertTrue(captor.getAllValues().stream().anyMatch(r -> Integer.valueOf(1).equals(r.getRetryCount())));
    }

    @Test
    public void execute_compensationBoNull_throwsAndIncrementsRetry() {
        InvoiceQueryRecord record = buildProcessingRecord(1L, ORDER_NO, QUERY_ID, 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record));

        List<Map<String, Object>> jsonData = buildJsonData(
                RepayInvoiceDetailDTO.builder().orderNo(ORDER_NO).termNo(1).build()
        );
        when(oneServiceProxy.fetchData(QUERY_ID)).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.SUCCESS).jsonData(jsonData).build()
        );
        // 返回空列表，compensationBo为null
        when(refundService.getRefundCompensationWithoutUser(anyList())).thenReturn(Collections.emptyList());

        invoiceQueryPollJob.execute(null);

        // CjjServerException被pollSingleRecord catch，进入updateRetryCount
        ArgumentCaptor<InvoiceQueryRecord> captor = ArgumentCaptor.forClass(InvoiceQueryRecord.class);
        verify(invoiceQueryRecordMapper, atLeastOnce()).update(captor.capture(), any(Condition.class));
        assertTrue(captor.getAllValues().stream().anyMatch(r -> Integer.valueOf(1).equals(r.getRetryCount())));
    }

    // =================== 多条记录 ===================

    @Test
    public void execute_multipleRecords_processesEachIndependently() {
        InvoiceQueryRecord record1 = buildProcessingRecord(1L, "ORDER001", "QID001", 0);
        InvoiceQueryRecord record2 = buildProcessingRecord(2L, "ORDER002", "QID002", 0);
        when(invoiceQueryRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Lists.newArrayList(record1, record2));

        when(oneServiceProxy.fetchData("QID001")).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.FAIL).build()
        );
        List<Map<String, Object>> jsonData = buildJsonData(
                RepayInvoiceDetailDTO.builder().orderNo("ORDER002").termNo(1).build()
        );
        when(oneServiceProxy.fetchData("QID002")).thenReturn(
                OneServiceAsyncResult.builder().queryStatus(QueryStatusEnum.SUCCESS).jsonData(jsonData).build()
        );

        RefundCompensationBo compensationBo = buildCompensationBo("ORDER002", 50, 30, 20);
        when(refundService.getRefundCompensationWithoutUser(anyList())).thenReturn(Lists.newArrayList(compensationBo));

        JobResult result = invoiceQueryPollJob.execute(null);

        assertEquals("0", result.getCode());
        verify(oneServiceProxy).fetchData("QID001");
        verify(oneServiceProxy).fetchData("QID002");
        verify(invoiceQueryRecordMapper, atLeast(2)).update(any(InvoiceQueryRecord.class), any(Condition.class));
    }

    // =================== 辅助方法 ===================

    private InvoiceQueryRecord buildProcessingRecord(Long id, String orderNo, String queryId, Integer retryCount) {
        return InvoiceQueryRecord.builder()
                .id(id)
                .orderNo(orderNo)
                .queryId(queryId)
                .status(InvoiceQueryStatusEnum.PROCESSING.name())
                .retryCount(retryCount)
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();
    }

    private RefundCompensationBo buildCompensationBo(String orderNo, int rebateRefunded, int repayRefunded, int couponRefunded) {
        RefundLoanRepaidBo loanRepaidBo = new RefundLoanRepaidBo();
        loanRepaidBo.setOrderNo(orderNo);

        RefundCompensationBo bo = new RefundCompensationBo();
        bo.setLoanRepaidBo(loanRepaidBo);
        bo.setRebateRefundedAmount(rebateRefunded);
        bo.setRepayRefundedAmount(repayRefunded);
        bo.setCouponRefundedAmount(couponRefunded);
        return bo;
    }

    private List<Map<String, Object>> buildJsonData(RepayInvoiceDetailDTO... details) {
        String json = JSON.toJSONString(Lists.newArrayList(details));
        return JSON.parseObject(json, new TypeReference<List<Map<String, Object>>>() {});
    }
}
