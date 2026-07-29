package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.common.constants.InvoiceCheckResultEnum;
import cn.caijiajia.accountingoperation.common.req.InvoiceCheckReq;
import cn.caijiajia.accountingoperation.common.resp.InvoiceCheckResp;
import cn.caijiajia.accountingoperation.common.resp.OrderCheckResult;
import cn.caijiajia.accountingoperation.domain.InvoiceCheckRecord;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.InvoiceCheckRecordMapper;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.service.RefundOrderTrialV2Service;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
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
 * InvoiceCheckService 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class InvoiceCheckServiceTest {

    @Mock
    private InvoiceCheckRecordMapper invoiceCheckRecordMapper;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private LoanRpcService loanRpcService;
    @Mock
    private SpecialRuleIdentifier specialRuleIdentifier;
    @Mock
    private RepayFeignClientProxy repayFeignClientProxy;
    @Mock
    private AccountBillWorkShopService accountBillWorkShopService;
    @Mock
    private RefundOrderTrialV2Service refundOrderTrialV2Service;

    @InjectMocks
    private InvoiceCheckService invoiceCheckService;

    private InvoiceCheckReq buildReq(String bizSerial, String uid, List<String> orderNos) {
        return InvoiceCheckReq.builder()
                .bizSerial(bizSerial)
                .uid(uid)
                .orderNoList(orderNos)
                .build();
    }

    private LoanInfoNewItemFeignV2 buildLoanInfo(Integer paidAmt, Integer schRefundAmt,
                                                  Integer repayRefundableAmt, Integer totalRefundableAmt) {
        LoanInfoNewItemFeignV2 info = new LoanInfoNewItemFeignV2();
        info.setPaidAmt(paidAmt);
        info.setSchRefundAmt(schRefundAmt);
        info.setRepayRefundableAmt(repayRefundableAmt);
        info.setTotalRefundableAmt(totalRefundableAmt);
        return info;
    }

    @Before
    public void setUp() {
        // distributedLock 默认 doNothing
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
    }

    // =================== check() ===================

    @Test
    public void check_idempotent_returnsCachedResult() {
        InvoiceCheckRecord existingRecord = InvoiceCheckRecord.builder()
                .bizSerial("BIZ001")
                .orderNo("ORDER001")
                .checkResult(InvoiceCheckResultEnum.NORMAL.name())
                .build();

        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(existingRecord)) // 幂等查询
                .thenReturn(Collections.emptyList()); // 不再调用

        InvoiceCheckReq req = buildReq("BIZ001", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("BIZ001", resp.getBizSerial());
        assertEquals(1, resp.getCheckResults().size());
        assertEquals("NORMAL", resp.getCheckResults().get(0).getCheckResult());
        // 不应调用 loanRpcService
        verify(loanRpcService, never()).getLoanInfoMapV2(anyList(), anyString());
    }

    @Test(expected = Exception.class)
    public void check_refundingOrderExists_throwsException() {
        // 幂等检查返回空
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList()) // 幂等查询
                .thenReturn(Lists.newArrayList(InvoiceCheckRecord.builder()
                        .orderNo("ORDER001")
                        .checkResult(InvoiceCheckResultEnum.REFUNDING.name())
                        .build())); // 退款中查询

        InvoiceCheckReq req = buildReq("BIZ002", "UID001", Lists.newArrayList("ORDER001"));
        invoiceCheckService.check(req);
    }

    @Test
    public void check_orderNotFound_checkNotPass() {
        mockNoExistingRecords();

        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        // ORDER001 不在 map 中 → 订单不存在
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);

        InvoiceCheckReq req = buildReq("BIZ003", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals(1, resp.getCheckResults().size());
        assertEquals("CHECK_NOT_PASS", resp.getCheckResults().get(0).getCheckResult());
    }

    @Test
    public void check_repayAmtZero_checkNotPass() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(0, null, null, null);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);

        InvoiceCheckReq req = buildReq("BIZ004", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("CHECK_NOT_PASS", resp.getCheckResults().get(0).getCheckResult());
    }

    @Test
    public void check_normalOrder_noSpecialRule() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(10000, null, 0, null);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn(null);

        InvoiceCheckReq req = buildReq("BIZ005", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("NORMAL", resp.getCheckResults().get(0).getCheckResult());
    }

    @Test
    public void check_pendingRefundAmt_autoRefundSuccess() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(10000, null, 500, null);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn(null);

        // 自动退款调用成功
        BatchRefundApplyResp.BatchRefundItemResp itemResp = new BatchRefundApplyResp.BatchRefundItemResp();
        itemResp.setOrderNo("ORDER001");
        itemResp.setRefundResult(RefundResultStatus.SUCCESS);
        BatchRefundApplyResp batchResp = new BatchRefundApplyResp();
        batchResp.setResults(Lists.newArrayList(itemResp));
        when(repayFeignClientProxy.batchRefundApply(any())).thenReturn(batchResp);

        InvoiceCheckReq req = buildReq("BIZ006", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("REFUNDING", resp.getCheckResults().get(0).getCheckResult());
        assertEquals(Integer.valueOf(500), resp.getCheckResults().get(0).getRefundAmount());
    }

    @Test
    public void check_pendingRefundAmt_autoRefundFailed() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(10000, null, 500, null);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn(null);

        // 自动退款调用失败
        BatchRefundApplyResp.BatchRefundItemResp itemResp = new BatchRefundApplyResp.BatchRefundItemResp();
        itemResp.setOrderNo("ORDER001");
        itemResp.setRefundResult(RefundResultStatus.FAILURE);
        BatchRefundApplyResp batchResp = new BatchRefundApplyResp();
        batchResp.setResults(Lists.newArrayList(itemResp));
        when(repayFeignClientProxy.batchRefundApply(any())).thenReturn(batchResp);

        InvoiceCheckReq req = buildReq("BIZ006_FAIL", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("REFUND_FAILED", resp.getCheckResults().get(0).getCheckResult());
    }

    @Test
    public void check_specialRuleNeedTrial_belowThreshold_normal() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(10000, 0, 0, 5000);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn("RULE_001");

        // 试算金额低于阈值
        RefundTrialBo trialBo = RefundTrialBo.builder().orderNo("ORDER001").shouldRefundAmount("50").build();
        when(refundOrderTrialV2Service.refundTrial(anyList(), anyMap())).thenReturn(Lists.newArrayList(trialBo));
        when(accountBillWorkShopService.getMinRefundLimit()).thenReturn(100);

        InvoiceCheckReq req = buildReq("BIZ007", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("NORMAL", resp.getCheckResults().get(0).getCheckResult());
        // 不应调用退款接口
        verify(repayFeignClientProxy, never()).batchRefundApply(any());
    }

    @Test
    public void check_specialRuleNeedTrial_refundSuccess() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(10000, 0, 0, 5000);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn("RULE_001");

        RefundTrialBo trialBo = RefundTrialBo.builder().orderNo("ORDER001").shouldRefundAmount("500").build();
        when(refundOrderTrialV2Service.refundTrial(anyList(), anyMap())).thenReturn(Lists.newArrayList(trialBo));
        when(accountBillWorkShopService.getMinRefundLimit()).thenReturn(100);

        // 退款调用成功
        BatchRefundApplyResp.BatchRefundItemResp itemResp = new BatchRefundApplyResp.BatchRefundItemResp();
        itemResp.setOrderNo("ORDER001");
        itemResp.setRefundResult(RefundResultStatus.SUCCESS);
        BatchRefundApplyResp batchResp = new BatchRefundApplyResp();
        batchResp.setResults(Lists.newArrayList(itemResp));
        when(repayFeignClientProxy.batchRefundApply(any())).thenReturn(batchResp);

        InvoiceCheckReq req = buildReq("BIZ008", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("REFUNDING", resp.getCheckResults().get(0).getCheckResult());
    }

    @Test
    public void check_specialRuleNeedTrial_refundFailed() {
        mockNoExistingRecords();

        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo(10000, 0, 0, 5000);
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = new HashMap<>();
        loanInfoMap.put("ORDER001", loanInfo);
        when(loanRpcService.getLoanInfoMapV2(anyList(), anyString())).thenReturn(loanInfoMap);
        when(specialRuleIdentifier.identify(any())).thenReturn("RULE_001");

        RefundTrialBo trialBo = RefundTrialBo.builder().orderNo("ORDER001").shouldRefundAmount("500").build();
        when(refundOrderTrialV2Service.refundTrial(anyList(), anyMap())).thenReturn(Lists.newArrayList(trialBo));
        when(accountBillWorkShopService.getMinRefundLimit()).thenReturn(100);

        // 退款调用失败
        BatchRefundApplyResp.BatchRefundItemResp itemResp = new BatchRefundApplyResp.BatchRefundItemResp();
        itemResp.setOrderNo("ORDER001");
        itemResp.setRefundResult(RefundResultStatus.FAILURE);
        BatchRefundApplyResp batchResp = new BatchRefundApplyResp();
        batchResp.setResults(Lists.newArrayList(itemResp));
        when(repayFeignClientProxy.batchRefundApply(any())).thenReturn(batchResp);

        InvoiceCheckReq req = buildReq("BIZ009", "UID001", Lists.newArrayList("ORDER001"));
        InvoiceCheckResp resp = invoiceCheckService.check(req);

        assertEquals("REFUND_FAILED", resp.getCheckResults().get(0).getCheckResult());
    }

    // =================== queryCheckResult() ===================

    @Test
    public void queryCheckResult_noRecords_returnsEmpty() {
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class))).thenReturn(Collections.emptyList());

        InvoiceCheckResp resp = invoiceCheckService.queryCheckResult("BIZ_NOT_EXIST");

        assertEquals("BIZ_NOT_EXIST", resp.getBizSerial());
        assertNull(resp.getCheckResults());
    }

    @Test
    public void queryCheckResult_withRecords_returnsMapped() {
        InvoiceCheckRecord record = InvoiceCheckRecord.builder()
                .bizSerial("BIZ010")
                .orderNo("ORDER001")
                .checkResult("NORMAL")
                .interceptCode(null)
                .remark(null)
                .refundAmount(null)
                .refundSerNo(null)
                .build();
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Lists.newArrayList(record));

        InvoiceCheckResp resp = invoiceCheckService.queryCheckResult("BIZ010");

        assertEquals("BIZ010", resp.getBizSerial());
        assertEquals(1, resp.getCheckResults().size());
        OrderCheckResult result = resp.getCheckResults().get(0);
        assertEquals("ORDER001", result.getOrderNo());
        assertEquals("NORMAL", result.getCheckResult());
    }

    /**
     * 模拟无已有记录（幂等查询返回空 + 退款中查询返回空）
     */
    private void mockNoExistingRecords() {
        when(invoiceCheckRecordMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());
    }
}
