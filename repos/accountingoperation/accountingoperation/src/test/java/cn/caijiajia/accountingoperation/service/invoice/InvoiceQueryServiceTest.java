package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.common.constants.InvoiceQueryStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.RepayInvoiceDetailDTO;
import cn.caijiajia.accountingoperation.common.req.InvoiceQueryReq;
import cn.caijiajia.accountingoperation.common.resp.InvoiceQueryResp;
import cn.caijiajia.accountingoperation.common.resp.InvoiceResultResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.InvoiceQueryRecord;
import cn.caijiajia.accountingoperation.mapper.InvoiceQueryRecordMapper;
import cn.caijiajia.accountingoperation.proxy.OneServiceProxy;
import cn.caijiajia.accountingoperation.proxy.dto.InvoiceAsyncQueryResult;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InvoiceQueryService 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class InvoiceQueryServiceTest {

    @Mock
    private InvoiceQueryRecordMapper invoiceQueryRecordMapper;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private LoanRpcService loanRpcService;
    @Mock
    private SpecialRuleIdentifier specialRuleIdentifier;
    @Mock
    private OneServiceProxy oneServiceProxy;

    @InjectMocks
    private InvoiceQueryService invoiceQueryService;

    @Before
    public void setUp() {
    }

    private InvoiceQueryReq buildReq(String bizSerial, String uid, List<String> orderNos) {
        return InvoiceQueryReq.builder()
                .bizSerial(bizSerial)
                .uid(uid)
                .orderNos(orderNos)
                .build();
    }

    private LoanInfoNewItemFeignV2 buildLoanInfo(Integer paidAmt, String isJointLoan) {
        LoanInfoNewItemFeignV2 info = new LoanInfoNewItemFeignV2();
        info.setPaidAmt(paidAmt);
        info.setIsJointLoan(isJointLoan);
        info.setSchRefundAmt(100); // 默认已处理
        info.setRepayRefundableAmt(0);
        return info;
    }

    // =================== query() ===================

    @Test
    public void query_idempotent_returnsCachedStatus() {
        InvoiceQueryRecord existingRecord = InvoiceQueryRecord.builder()
                .bizSerial("BIZ001")
                .status(InvoiceQueryStatusEnum.PROCESSING.name())
                .build();
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(existingRecord));

        InvoiceQueryReq req = buildReq("BIZ001", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceQueryResp resp = invoiceQueryService.submit(req);

        assertEquals("BIZ001", resp.getBizSerial());
        assertEquals("PROCESSING", resp.getStatus());
        verify(loanRpcService, never()).getLoanInfoMapV2(anyList(), anyString());
    }

    @Test(expected = Exception.class)
    public void query_orderNotFound_throwsException() {
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        // ORDER001 不在 map → 校验失败
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);

        InvoiceQueryReq req = buildReq("BIZ002", "UID001", Lists.newArrayList("ORDER001"));
        invoiceQueryService.submit(req);
    }

    @Test
    public void query_normalAndJointOrders_submitsBoth() {
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER_JOINT", buildLoanInfo(10000, Constants.Y));
        loanInfoMap.put("ORDER_NON_JOINT", buildLoanInfo(10000, "N"));
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn(null);

        InvoiceAsyncQueryResult asyncResult = InvoiceAsyncQueryResult.builder()
                .jointQueryId("QID_JOINT")
                .jointQueryStatus(QueryStatusEnum.RUN)
                .nonJointQueryId("QID_NON_JOINT")
                .nonJointQueryStatus(QueryStatusEnum.RUN)
                .build();
        when(oneServiceProxy.asyncQueryInvoice(anyList(), anyList())).thenReturn(asyncResult);

        InvoiceQueryReq req = buildReq("BIZ003", "UID001", Lists.newArrayList("ORDER_JOINT", "ORDER_NON_JOINT"));
        InvoiceQueryResp resp = invoiceQueryService.submit(req);

        assertEquals("PROCESSING", resp.getStatus());
        verify(invoiceQueryRecordMapper).saveAll(anyList());
    }

    @Test
    public void query_allFailed_returnsFailed() {
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", buildLoanInfo(10000, "N"));
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn(null);

        InvoiceAsyncQueryResult asyncResult = InvoiceAsyncQueryResult.builder()
                .nonJointQueryId(null)
                .nonJointQueryStatus(QueryStatusEnum.FAIL)
                .build();
        when(oneServiceProxy.asyncQueryInvoice(anyList(), anyList())).thenReturn(asyncResult);

        InvoiceQueryReq req = buildReq("BIZ004", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceQueryResp resp = invoiceQueryService.submit(req);

        assertEquals("FAILED", resp.getStatus());
    }

    // =================== queryResult() ===================

    @Test(expected = Exception.class)
    public void queryResult_noRecords_throwsException() {
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        invoiceQueryService.queryResult("BIZ_NOT_EXIST");
    }

    @Test
    public void queryResult_hasProcessing_returnsProcessing() {
        List<InvoiceQueryRecord> records = Lists.newArrayList(
                InvoiceQueryRecord.builder().status("PROCESSING").build(),
                InvoiceQueryRecord.builder().status("SUCCESS").result("[]").build()
        );
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class))).thenReturn(records);

        InvoiceResultResp resp = invoiceQueryService.queryResult("BIZ005");

        assertEquals("PROCESSING", resp.getStatus());
        assertNull(resp.getInvoiceDetails());
    }

    @Test
    public void queryResult_hasFailed_returnsFailed() {
        List<InvoiceQueryRecord> records = Lists.newArrayList(
                InvoiceQueryRecord.builder().status("FAILED").failReason("OneService查询失败").build(),
                InvoiceQueryRecord.builder().status("SUCCESS").result("[]").build()
        );
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class))).thenReturn(records);

        InvoiceResultResp resp = invoiceQueryService.queryResult("BIZ006");

        assertEquals("FAILED", resp.getStatus());
        assertEquals("OneService查询失败", resp.getFailReason());
    }

    @Test
    public void queryResult_allSuccess_mergesDetails() {
        RepayInvoiceDetailDTO detail1 = RepayInvoiceDetailDTO.builder().orderNo("ORDER001").termNo(1).build();
        RepayInvoiceDetailDTO detail2 = RepayInvoiceDetailDTO.builder().orderNo("ORDER002").termNo(1).build();

        List<InvoiceQueryRecord> records = Lists.newArrayList(
                InvoiceQueryRecord.builder().status("SUCCESS").result(JSON.toJSONString(Lists.newArrayList(detail1))).build(),
                InvoiceQueryRecord.builder().status("SUCCESS").result(JSON.toJSONString(Lists.newArrayList(detail2))).build()
        );
        when(invoiceQueryRecordMapper.findAllByCondition(any(Condition.class))).thenReturn(records);

        InvoiceResultResp resp = invoiceQueryService.queryResult("BIZ007");

        assertEquals("SUCCESS", resp.getStatus());
        assertNotNull(resp.getInvoiceDetails());
        assertEquals(2, resp.getInvoiceDetails().size());
        assertEquals("ORDER001", resp.getInvoiceDetails().get(0).getOrderNo());
        assertEquals("ORDER002", resp.getInvoiceDetails().get(1).getOrderNo());
    }
}
