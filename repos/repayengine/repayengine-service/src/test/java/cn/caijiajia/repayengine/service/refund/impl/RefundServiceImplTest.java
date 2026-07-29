package cn.caijiajia.repayengine.service.refund.impl;

import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.feignclient.CardDataFeignClient;
import cn.caijiajia.repayengine.client.feign.*;
import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.req.RefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.api.resp.RefundApplyResp;
import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import cn.caijiajia.repayengine.common.enums.RefundScene;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RefundServiceImpl 单元测试
 * 覆盖 feature/REQ-34086 新增的退款申请核心逻辑
 */
@RunWith(MockitoJUnitRunner.class)
public class RefundServiceImplTest {

    @InjectMocks
    private RefundServiceImpl refundService;

    @Mock
    private DebitAccountFeignClient debitAccountFeignClient;
    @Mock
    private PaymentCoreClient paymentCoreClient;
    @Mock
    private PaymentClient paymentClient;
    @Mock
    private AccountClient accountClient;
    @Mock
    private PersonasClient personasClient;
    @Mock
    private CardClient cardClient;
    @Mock
    private ConfigFunctions configFunctions;
    @Mock
    private FeecalculatorClient feecalculatorClient;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private IRefundBillService refundBillService;
    @Mock
    private LoanCoreQueryServiceImpl loanCoreQueryService;
    @Mock
    private LoanClient loanClient;
    @Mock
    private CardDataFeignClient cardDataFeignClient;
    @Mock
    private LoanCoreClient loanCoreClient;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_ORDER_NO = "ORDER_001";
    private static final String TEST_REFUND_SER_NO = "REFUND_SER_001";

    // ==================== toResultStatus 测试 ====================

    @Test
    public void testToResultStatus_success() {
        RefundResultStatus result = ReflectionTestUtils.invokeMethod(refundService, "toResultStatus", RefundStatus.REFUND_SUCCESS);
        assertEquals(RefundResultStatus.SUCCESS, result);
    }

    @Test
    public void testToResultStatus_failed() {
        RefundResultStatus result = ReflectionTestUtils.invokeMethod(refundService, "toResultStatus", RefundStatus.REFUND_FAILED);
        assertEquals(RefundResultStatus.FAILURE, result);
    }

    @Test
    public void testToResultStatus_aborted() {
        RefundResultStatus result = ReflectionTestUtils.invokeMethod(refundService, "toResultStatus", RefundStatus.ABORTED);
        assertEquals(RefundResultStatus.FAILURE, result);
    }

    @Test
    public void testToResultStatus_init() {
        RefundResultStatus result = ReflectionTestUtils.invokeMethod(refundService, "toResultStatus", RefundStatus.INIT);
        assertEquals(RefundResultStatus.PROCESSING, result);
    }

    @Test
    public void testToResultStatus_preRefund() {
        RefundResultStatus result = ReflectionTestUtils.invokeMethod(refundService, "toResultStatus", RefundStatus.PRE_REFUND);
        assertEquals(RefundResultStatus.PROCESSING, result);
    }

    // ==================== refundApply 测试 ====================

    @Test
    public void testRefundApply_idempotent() {
        RefundBill existBill = RefundBill.builder()
                .refundBillNo(TEST_REFUND_SER_NO)
                .stageOrderNo(TEST_ORDER_NO)
                .refundStatus(RefundStatus.REFUND_SUCCESS)
                .build();
        when(refundBillService.getByRefundBillNo(TEST_REFUND_SER_NO)).thenReturn(Lists.newArrayList(existBill));

        RefundApplyReq req = RefundApplyReq.builder()
                .uid(TEST_UID)
                .orderNo(TEST_ORDER_NO)
                .refundSerNo(TEST_REFUND_SER_NO)
                .refundScene(RefundScene.INVOICE_QUERY)
                .build();

        RefundApplyResp resp = refundService.refundApply(req);

        assertEquals(TEST_ORDER_NO, resp.getOrderNo());
        assertEquals(RefundResultStatus.SUCCESS, resp.getRefundResult());
        assertEquals(TEST_REFUND_SER_NO, resp.getRefundSerNo());
        // 幂等命中不应调用后续逻辑
        verify(loanCoreQueryService, never()).listStagePlanInfoV2(anyString(), anyList());
    }

    // ==================== batchRefundApply 测试 ====================

    @Test
    public void testBatchRefundApply_idempotent() {
        RefundBill existBill1 = RefundBill.builder()
                .refundBillNo(TEST_REFUND_SER_NO)
                .stageOrderNo("ORDER_001")
                .refundStatus(RefundStatus.REFUND_SUCCESS)
                .build();
        RefundBill existBill2 = RefundBill.builder()
                .refundBillNo(TEST_REFUND_SER_NO + "_1")
                .stageOrderNo("ORDER_002")
                .refundStatus(RefundStatus.INIT)
                .build();
        when(refundBillService.getByRefundBillNo(TEST_REFUND_SER_NO)).thenReturn(Lists.newArrayList(existBill1, existBill2));

        BatchRefundApplyReq req = buildBatchReq("ORDER_001", "ORDER_002");

        BatchRefundApplyResp resp = refundService.batchRefundApply(req);

        assertEquals(TEST_REFUND_SER_NO, resp.getRefundSerNo());
        assertEquals(2, resp.getResults().size());
        assertEquals(RefundResultStatus.SUCCESS, resp.getResults().get(0).getRefundResult());
        assertEquals(RefundResultStatus.PROCESSING, resp.getResults().get(1).getRefundResult());
        verify(loanCoreQueryService, never()).listStagePlanInfoV2(anyString(), anyList());
    }

    @Test(expected = CjjClientException.class)
    public void testBatchRefundApply_orderNotFound() {
        when(refundBillService.getByRefundBillNo(TEST_REFUND_SER_NO)).thenReturn(new ArrayList<>());
        when(loanCoreQueryService.listStagePlanInfoV2(eq(TEST_UID), anyList())).thenReturn(null);

        BatchRefundApplyReq req = buildBatchReq(TEST_ORDER_NO);
        refundService.batchRefundApply(req);
    }

    // ==================== executeLoanCoreRefund 测试 ====================

    @Test
    public void testExecuteLoanCoreRefund_success() {
        RefundBill refundBill = buildTestRefundBill();
        refundService.executeLoanCoreRefund(refundBill);

        ArgumentCaptor<RefundIncomeReq> captor = ArgumentCaptor.forClass(RefundIncomeReq.class);
        verify(loanClient).orderRefundIncome(captor.capture());
        RefundIncomeReq capturedReq = captor.getValue();
        assertEquals(TEST_ORDER_NO, capturedReq.getOrderNo());
        assertEquals(Integer.valueOf(1000), capturedReq.getRefundAmount());
        assertEquals(RefundIncomeReq.RequestEnum.APPLY, capturedReq.getRequestType());
    }

    @Test
    public void testExecuteLoanCoreRefund_exception() {
        RefundBill refundBill = buildTestRefundBill();
        doThrow(new RuntimeException("loancore error")).when(loanClient).orderRefundIncome(any());

        refundService.executeLoanCoreRefund(refundBill);

        assertEquals(RefundStatus.REFUND_FAILED, refundBill.getRefundStatus());
        verify(refundBillService).failRefundBillAndEvent(eq(TEST_REFUND_SER_NO), contains("loancore应退记账异常"), anyString());
    }

    // ==================== fetchRefundAmount 测试 ====================

    @Test
    public void testFetchRefundAmount_useTrialAmount() {
        RefundApplyReq req = RefundApplyReq.builder().refundAmount(null).build();
        RefundTrialOrderResp trialResp = buildTrialResp(1000, true, 0);
        StageOrderWrapper wrapper = buildStageOrderWrapper(5000, 2000, 1000);

        Integer result = ReflectionTestUtils.invokeMethod(refundService, "fetchRefundAmount", req, trialResp, wrapper);
        assertEquals(Integer.valueOf(1000), result);
    }

    @Test(expected = CjjClientException.class)
    public void testFetchRefundAmount_amountMismatch() {
        RefundApplyReq req = RefundApplyReq.builder().refundAmount(500).build();
        RefundTrialOrderResp trialResp = buildTrialResp(1000, true, 0);
        StageOrderWrapper wrapper = buildStageOrderWrapper(5000, 2000, 1000);

        ReflectionTestUtils.invokeMethod(refundService, "fetchRefundAmount", req, trialResp, wrapper);
    }

    @Test(expected = CjjClientException.class)
    public void testFetchRefundAmount_refundFlagClosed() {
        RefundApplyReq req = RefundApplyReq.builder().refundAmount(null).build();
        RefundTrialOrderResp trialResp = buildTrialResp(1000, false, 0);
        StageOrderWrapper wrapper = buildStageOrderWrapper(5000, 2000, 1000);

        ReflectionTestUtils.invokeMethod(refundService, "fetchRefundAmount", req, trialResp, wrapper);
    }

    @Test(expected = CjjClientException.class)
    public void testFetchRefundAmount_exceedsRefundable() {
        // totalRefundableAmt=5000, repayRefundableAmt=2000, rebateRefundableAmt=1000
        // 剩余可退 = 5000 - 2000 - 1000 = 2000, 退款金额 3000 > 2000
        RefundApplyReq req = RefundApplyReq.builder().refundAmount(3000).build();
        RefundTrialOrderResp trialResp = buildTrialResp(3000, true, 0);
        StageOrderWrapper wrapper = buildStageOrderWrapper(5000, 2000, 1000);

        ReflectionTestUtils.invokeMethod(refundService, "fetchRefundAmount", req, trialResp, wrapper);
    }

    @Test(expected = CjjClientException.class)
    public void testFetchRefundAmount_belowMinLimit() {
        RefundApplyReq req = RefundApplyReq.builder().refundAmount(50).build();
        RefundTrialOrderResp trialResp = buildTrialResp(50, true, 100);
        StageOrderWrapper wrapper = buildStageOrderWrapper(5000, 0, 0);

        ReflectionTestUtils.invokeMethod(refundService, "fetchRefundAmount", req, trialResp, wrapper);
    }

    // ==================== initRefundBill 测试 ====================

    @Test
    public void testInitRefundBill_withScene() {
        RefundApplyReq req = RefundApplyReq.builder()
                .uid(TEST_UID)
                .orderNo(TEST_ORDER_NO)
                .refundSerNo(TEST_REFUND_SER_NO)
                .requestSource("API")
                .refundScene(RefundScene.INVOICE_QUERY)
                .build();
        StageOrderWrapper wrapper = buildFullStageOrderWrapper();
        RefundTrialOrderResp trialResp = buildTrialResp(1000, true, 0);
        trialResp.setThroughInterestRefundAmount(600);
        trialResp.setNotThroughInterestRefundAmount(400);

        // mock 获取默认卡（非API_ASSET走cardEngine路径）
        when(cardDataFeignClient.getDefaultDebitCardList(any())).thenReturn(null);
        CardVo cardVo = new CardVo();
        cardVo.setCardNo("6222000000001234");
        when(cardClient.getCardListByUid(eq(TEST_UID), anyString())).thenReturn(Lists.newArrayList(cardVo));

        RefundBill bill = refundService.initRefundBill(req, 1000, wrapper, trialResp);

        assertEquals(TEST_REFUND_SER_NO, bill.getRefundBillNo());
        assertEquals(TEST_UID, bill.getUid());
        assertEquals(TEST_ORDER_NO, bill.getStageOrderNo());
        assertEquals(Integer.valueOf(1000), bill.getRefundAmount());
        assertEquals(RefundStatus.INIT, bill.getRefundStatus());
        assertEquals(Integer.valueOf(600), bill.getRefundXamount());
        assertEquals(Integer.valueOf(400), bill.getRefundYamount());
        assertTrue(bill.getExtInfo().contains("INVOICE_QUERY"));
        assertTrue(bill.getExtInfo().contains("API"));
    }

    @Test
    public void testInitRefundBill_basic() {
        RefundApplyReq req = RefundApplyReq.builder()
                .uid(TEST_UID)
                .orderNo(TEST_ORDER_NO)
                .refundSerNo(TEST_REFUND_SER_NO)
                .refundScene(RefundScene.INVOICE_QUERY)
                .build();
        StageOrderWrapper wrapper = buildFullStageOrderWrapper();
        RefundTrialOrderResp trialResp = buildTrialResp(500, true, 0);

        when(cardDataFeignClient.getDefaultDebitCardList(any())).thenReturn(null);
        CardVo cardVo = new CardVo();
        cardVo.setCardNo("6222000000005678");
        when(cardClient.getCardListByUid(eq(TEST_UID), anyString())).thenReturn(Lists.newArrayList(cardVo));

        RefundBill bill = refundService.initRefundBill(req, 500, wrapper, trialResp);

        assertEquals(TEST_UID, bill.getUid());
        assertEquals(RefundStatus.INIT, bill.getRefundStatus());
        assertEquals("6222000000005678", bill.getCardNo());
        assertNotNull(bill.getExtInfo());
    }

    // ==================== 辅助方法 ====================

    private BatchRefundApplyReq buildBatchReq(String... orderNos) {
        List<BatchRefundApplyReq.BatchRefundItem> items = new ArrayList<>();
        for (String orderNo : orderNos) {
            items.add(BatchRefundApplyReq.BatchRefundItem.builder()
                    .orderNo(orderNo)
                    .build());
        }
        return BatchRefundApplyReq.builder()
                .uid(TEST_UID)
                .refundSerNo(TEST_REFUND_SER_NO)
                .refundScene(RefundScene.INVOICE_QUERY)
                .refundItems(items)
                .build();
    }

    private RefundBill buildTestRefundBill() {
        return RefundBill.builder()
                .refundBillNo(TEST_REFUND_SER_NO)
                .stageOrderNo(TEST_ORDER_NO)
                .uid(TEST_UID)
                .refundAmount(1000)
                .refundStatus(RefundStatus.INIT)
                .build();
    }

    private RefundTrialOrderResp buildTrialResp(Integer refundAmount, Boolean refundFlag, Integer minRefundLimit) {
        RefundTrialOrderResp resp = new RefundTrialOrderResp();
        resp.setRefundAmount(refundAmount);
        resp.setRefundFlag(refundFlag);
        resp.setMinRefundLimit(minRefundLimit);
        resp.setThroughInterestRefundAmount(0);
        resp.setNotThroughInterestRefundAmount(0);
        return resp;
    }

    private StageOrderWrapper buildStageOrderWrapper(Integer totalRefundable, Integer repayRefundable, Integer rebateRefundable) {
        return StageOrderWrapper.builder()
                .totalRefundableAmt(totalRefundable)
                .repayRefundableAmt(repayRefundable)
                .rebateRefundableAmt(rebateRefundable)
                .build();
    }

    private StageOrderWrapper buildFullStageOrderWrapper() {
        return StageOrderWrapper.builder()
                .stageOrderNo(TEST_ORDER_NO)
                .uid(TEST_UID)
                .bank(BankEnum.AIBANK)
                .businessType(BusinessTypeEnum.BALANCE_TRANSFER)
                .assetId("ASSET_001")
                .totalRefundableAmt(10000)
                .repayRefundableAmt(0)
                .rebateRefundableAmt(0)
                .build();
    }
}
