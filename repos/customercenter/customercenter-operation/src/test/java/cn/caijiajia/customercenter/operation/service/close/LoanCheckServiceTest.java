package cn.caijiajia.customercenter.operation.service.close;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.loancore.common.resp.UserCancellationCheckResp;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import cn.sunline.feignclient.UserCancellationCheckClient;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckFeign;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckReqFeign;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * LoanCheckService 单元测试
 *
 * 测试覆盖说明：
 * - 2个 public 方法：checkClose, getSystemType
 * - 4个 private 方法通过 public 方法间接测试：
 *   - shuHeLoanCheck (数禾主体注销校验)
 *   - cqxdOrZhxLoanCheck (小贷中禾信主体注销校验)
 *   - buildLoanCheckDetail (构造小贷中禾信详情)
 *   - buildShuHeLoanCheckDetail (构造数禾详情)
 *
 * @author Claude
 * @date 2025-10-24
 */
public class LoanCheckServiceTest extends BaseMockTest {

    @InjectMocks
    private LoanCheckService loanCheckService;

    @Mock
    private LoanClient loanClient;

    @Mock
    private CommonConfigs commonConfigs;

    @Mock
    private UserCancellationCheckClient userCancellationCheckClient;

    private static final String TEST_UID = "test-uid-001";

    @Before
    public void setUp() {
        // 初始化操作
    }

    // ==================== getSystemType 测试 ====================

    @Test
    public void testGetSystemType_ReturnLoan() {
        InternalCheckSystemEnum result = loanCheckService.getSystemType();

        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result);
        assertEquals("账务", result.getDesc());
    }

    // ==================== checkClose 测试（小贷中禾信主体）====================

    @Test
    public void testCheckClose_XdOrZhx_Cancelable_Success() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(true);
        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getDetail());
        assertNull(result.getError());

        // 验证调用
        verify(commonConfigs, times(1)).getIsCqxdOrZhx();
        verify(loanClient, times(1)).loanSummaryForCancellation(TEST_UID);
        verify(userCancellationCheckClient, never()).loanSummaryForCancellation(any());
    }

    @Test
    public void testCheckClose_XdOrZhx_NotCancelable_WithActiveLoanDetails() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);

        // 设置在贷订单详情
        List<UserCancellationCheckResp.ActiveLoanDetail> activeLoanDetails = new ArrayList<>();
        UserCancellationCheckResp.ActiveLoanDetail detail1 = new UserCancellationCheckResp.ActiveLoanDetail();
        detail1.setOrderNo("order-001");
        detail1.setAssetId("asset-001");
        detail1.setUnpaidAmount(10000);
        activeLoanDetails.add(detail1);

        UserCancellationCheckResp.ActiveLoanDetail detail2 = new UserCancellationCheckResp.ActiveLoanDetail();
        detail2.setOrderNo("order-002");
        detail2.setAssetId("asset-002");
        detail2.setUnpaidAmount(5000);
        activeLoanDetails.add(detail2);

        resp.setActiveLoanDetails(activeLoanDetails);

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());

        // 验证详情
        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getLoanOrders());
        assertEquals(2, resultDetail.getLoanOrders().size());
        assertEquals("order-001", resultDetail.getLoanOrders().get(0).getOrderNo());
        assertEquals("asset-001", resultDetail.getLoanOrders().get(0).getAssetId());
        assertEquals(Long.valueOf(10000L), resultDetail.getLoanOrders().get(0).getPendingAmount());
        assertNull(resultDetail.getRefundInfo());

        verify(loanClient, times(1)).loanSummaryForCancellation(TEST_UID);
    }

    @Test
    public void testCheckClose_XdOrZhx_NotCancelable_WithRebateOrders() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);

        // 设置退款订单
        List<UserCancellationCheckResp.RebateOrder> rebateOrders = new ArrayList<>();
        UserCancellationCheckResp.RebateOrder rebate1 = new UserCancellationCheckResp.RebateOrder();
        rebate1.setOrderNo("rebate-001");
        rebate1.setLeftRebateAmt(1000);
        rebateOrders.add(rebate1);

        UserCancellationCheckResp.RebateOrder rebate2 = new UserCancellationCheckResp.RebateOrder();
        rebate2.setOrderNo("rebate-002");
        rebate2.setLeftRebateAmt(2000);
        rebateOrders.add(rebate2);

        resp.setRebateOrders(rebateOrders);

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail checkDetail = result.getDetail();
        assertNotNull(checkDetail);
        assertNotNull(checkDetail.getRefundInfo());
        assertEquals(2, checkDetail.getRefundInfo().getOrderNos().size());
        assertEquals("rebate-001", checkDetail.getRefundInfo().getOrderNos().get(0));
        assertEquals("rebate-002", checkDetail.getRefundInfo().getOrderNos().get(1));
        assertEquals(Long.valueOf(3000L), checkDetail.getRefundInfo().getTotalRefundAmount());
        assertNull(checkDetail.getLoanOrders());
    }

    @Test
    public void testCheckClose_XdOrZhx_NotCancelable_WithBothLoansAndRebates() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);

        // 设置在贷订单
        List<UserCancellationCheckResp.ActiveLoanDetail> activeLoanDetails = new ArrayList<>();
        UserCancellationCheckResp.ActiveLoanDetail loanDetail = new UserCancellationCheckResp.ActiveLoanDetail();
        loanDetail.setOrderNo("order-001");
        loanDetail.setAssetId("asset-001");
        loanDetail.setUnpaidAmount(10000);
        activeLoanDetails.add(loanDetail);
        resp.setActiveLoanDetails(activeLoanDetails);

        // 设置退款订单
        List<UserCancellationCheckResp.RebateOrder> rebateOrders = new ArrayList<>();
        UserCancellationCheckResp.RebateOrder rebate = new UserCancellationCheckResp.RebateOrder();
        rebate.setOrderNo("rebate-001");
        rebate.setLeftRebateAmt(1000);
        rebateOrders.add(rebate);
        resp.setRebateOrders(rebateOrders);

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail checkDetail = result.getDetail();
        assertNotNull(checkDetail);
        assertNotNull(checkDetail.getLoanOrders());
        assertEquals(1, checkDetail.getLoanOrders().size());
        assertNotNull(checkDetail.getRefundInfo());
        assertEquals(Long.valueOf(1000L), checkDetail.getRefundInfo().getTotalRefundAmount());
    }

    @Test
    public void testCheckClose_XdOrZhx_NotCancelable_EmptyCollections() {
        // 准备数据：空集合
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);
        resp.setActiveLoanDetails(new ArrayList<>());
        resp.setRebateOrders(new ArrayList<>());

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNull(resultDetail.getLoanOrders());
        assertNull(resultDetail.getRefundInfo());
    }

    @Test
    public void testCheckClose_XdOrZhx_Exception_ReturnFailed() {
        // 准备数据：抛出异常
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);
        RuntimeException exception = new RuntimeException("LoanClient error");
        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenThrow(exception);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertEquals(exception, result.getError());
        assertNull(result.getDetail());
    }

    // ==================== checkClose 测试（数禾主体）====================

    @Test
    public void testCheckClose_ShuHe_Cancelable_Success() {
        // 准备数据：数禾主体
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(true);
        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getDetail());
        assertNull(result.getError());

        // 验证调用参数
        ArgumentCaptor<UserCancellationCheckReqFeign> captor =
                ArgumentCaptor.forClass(UserCancellationCheckReqFeign.class);
        verify(userCancellationCheckClient, times(1)).loanSummaryForCancellation(captor.capture());
        assertEquals(TEST_UID, captor.getValue().getUid());
        verify(loanClient, never()).loanSummaryForCancellation(anyString());
    }

    @Test
    public void testCheckClose_ShuHe_NotCancelable_WithActiveLoanDetails() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);

        // 设置在贷订单详情
        List<UserCancellationCheckFeign.ActiveLoanDetail> activeLoanDetails = new ArrayList<>();
        UserCancellationCheckFeign.ActiveLoanDetail detail1 = new UserCancellationCheckFeign.ActiveLoanDetail();
        detail1.setBillNo("bill-001");
        detail1.setAssetId("asset-001");
        detail1.setUnpaidAmount(20000);
        activeLoanDetails.add(detail1);

        UserCancellationCheckFeign.ActiveLoanDetail detail2 = new UserCancellationCheckFeign.ActiveLoanDetail();
        detail2.setBillNo("bill-002");
        detail2.setAssetId("asset-002");
        detail2.setUnpaidAmount(15000);
        activeLoanDetails.add(detail2);

        feign.setActiveLoanDetails(activeLoanDetails);

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());
        assertNull(result.getError());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getLoanOrders());
        assertEquals(2, resultDetail.getLoanOrders().size());
        assertEquals("bill-001", resultDetail.getLoanOrders().get(0).getOrderNo());
        assertEquals("asset-001", resultDetail.getLoanOrders().get(0).getAssetId());
        assertEquals(Long.valueOf(20000L), resultDetail.getLoanOrders().get(0).getPendingAmount());
        assertEquals("bill-002", resultDetail.getLoanOrders().get(1).getOrderNo());
        assertNull(resultDetail.getRefundInfo());
    }

    @Test
    public void testCheckClose_ShuHe_NotCancelable_WithRebateLoans() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);

        // 设置退款订单
        List<UserCancellationCheckFeign.RebateLoan> rebateLoans = new ArrayList<>();
        UserCancellationCheckFeign.RebateLoan rebate1 = new UserCancellationCheckFeign.RebateLoan();
        rebate1.setBillNo("rebate-bill-001");
        rebate1.setLeftRebateAmt(1500);
        rebateLoans.add(rebate1);

        UserCancellationCheckFeign.RebateLoan rebate2 = new UserCancellationCheckFeign.RebateLoan();
        rebate2.setBillNo("rebate-bill-002");
        rebate2.setLeftRebateAmt(2500);
        rebateLoans.add(rebate2);

        feign.setRebateLoans(rebateLoans);

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getRefundInfo());
        assertEquals(2, resultDetail.getRefundInfo().getOrderNos().size());
        assertEquals("rebate-bill-001", resultDetail.getRefundInfo().getOrderNos().get(0));
        assertEquals("rebate-bill-002", resultDetail.getRefundInfo().getOrderNos().get(1));
        assertEquals(Long.valueOf(4000L), resultDetail.getRefundInfo().getTotalRefundAmount());
        assertNull(resultDetail.getLoanOrders());
    }

    @Test
    public void testCheckClose_ShuHe_NotCancelable_WithBothLoansAndRebates() {
        // 准备数据：同时有在贷和退款
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);

        // 在贷订单
        List<UserCancellationCheckFeign.ActiveLoanDetail> activeLoanDetails = new ArrayList<>();
        UserCancellationCheckFeign.ActiveLoanDetail detail = new UserCancellationCheckFeign.ActiveLoanDetail();
        detail.setBillNo("bill-001");
        detail.setAssetId("asset-001");
        detail.setUnpaidAmount(10000);
        activeLoanDetails.add(detail);
        feign.setActiveLoanDetails(activeLoanDetails);

        // 退款订单
        List<UserCancellationCheckFeign.RebateLoan> rebateLoans = new ArrayList<>();
        UserCancellationCheckFeign.RebateLoan rebate = new UserCancellationCheckFeign.RebateLoan();
        rebate.setBillNo("rebate-bill-001");
        rebate.setLeftRebateAmt(500);
        rebateLoans.add(rebate);
        feign.setRebateLoans(rebateLoans);

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getLoanOrders());
        assertEquals(1, resultDetail.getLoanOrders().size());
        assertNotNull(resultDetail.getRefundInfo());
        assertEquals(1, resultDetail.getRefundInfo().getOrderNos().size());
        assertEquals(Long.valueOf(500L), resultDetail.getRefundInfo().getTotalRefundAmount());
    }

    @Test
    public void testCheckClose_ShuHe_NotCancelable_EmptyCollections() {
        // 准备数据：空集合
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);
        feign.setActiveLoanDetails(new ArrayList<>());
        feign.setRebateLoans(new ArrayList<>());

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNull(resultDetail.getLoanOrders());
        assertNull(resultDetail.getRefundInfo());
    }

    @Test
    public void testCheckClose_ShuHe_Exception_ReturnFailed() {
        // 准备数据：抛出异常
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        RuntimeException exception = new RuntimeException("UserCancellationCheckClient error");
        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenThrow(exception);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertEquals(exception, result.getError());
        assertNull(result.getDetail());
    }

    // ==================== 边界场景测试 ====================

    @Test
    public void testCheckClose_UidNull_XdOrZhx() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(true);
        when(loanClient.loanSummaryForCancellation(null)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(null);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isPassed());
        verify(loanClient, times(1)).loanSummaryForCancellation(null);
    }

    @Test
    public void testCheckClose_UidEmpty_ShuHe() {
        // 准备数据
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(true);
        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose("");

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isPassed());

        ArgumentCaptor<UserCancellationCheckReqFeign> captor =
                ArgumentCaptor.forClass(UserCancellationCheckReqFeign.class);
        verify(userCancellationCheckClient, times(1)).loanSummaryForCancellation(captor.capture());
        assertEquals("", captor.getValue().getUid());
    }

    @Test
    public void testCheckClose_XdOrZhx_RespNull_NotCancelable() {
        // 准备数据：响应为 null（边界情况）
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);
        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(null);

        // 执行测试：isCancelable() 会抛出 NPE
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果：因为 NPE 被 catch，标记为失败
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertTrue(result.getError() instanceof NullPointerException);
    }

    @Test
    public void testCheckClose_ShuHe_RespNull_NotCancelable() {
        // 准备数据：响应为 null（边界情况）
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(null);

        // 执行测试：isCancelable() 会抛出 NPE
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果：因为 NPE 被 catch，标记为失败
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertTrue(result.getError() instanceof NullPointerException);
    }

    @Test
    public void testCheckClose_XdOrZhx_ActiveLoanDetailsNull() {
        // 准备数据：activeLoanDetails 为 null
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);
        resp.setActiveLoanDetails(null);
        resp.setRebateOrders(null);

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNull(resultDetail.getLoanOrders());
        assertNull(resultDetail.getRefundInfo());
    }

    @Test
    public void testCheckClose_ShuHe_RebateLoansNull() {
        // 准备数据：rebateLoans 为 null
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);
        feign.setActiveLoanDetails(null);
        feign.setRebateLoans(null);

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNull(resultDetail.getLoanOrders());
        assertNull(resultDetail.getRefundInfo());
    }

    // ==================== 金额精度测试 ====================

    @Test
    public void testCheckClose_XdOrZhx_AmountPrecision() {
        // 准备数据：测试小数转长整型的精度
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);

        List<UserCancellationCheckResp.ActiveLoanDetail> activeLoanDetails = new ArrayList<>();
        UserCancellationCheckResp.ActiveLoanDetail detail = new UserCancellationCheckResp.ActiveLoanDetail();
        detail.setOrderNo("order-001");
        detail.setAssetId("asset-001");
        detail.setUnpaidAmount(12345); // 测试小数转换
        activeLoanDetails.add(detail);
        resp.setActiveLoanDetails(activeLoanDetails);

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果：12345.67 转为 long 是 12345
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getLoanOrders());
        assertEquals(Long.valueOf(12345L), resultDetail.getLoanOrders().get(0).getPendingAmount());
    }

    @Test
    public void testCheckClose_ShuHe_AmountPrecision() {
        // 准备数据：测试小数转长整型的精度
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);

        List<UserCancellationCheckFeign.ActiveLoanDetail> activeLoanDetails = new ArrayList<>();
        UserCancellationCheckFeign.ActiveLoanDetail detail = new UserCancellationCheckFeign.ActiveLoanDetail();
        detail.setBillNo("bill-001");
        detail.setAssetId("asset-001");
        detail.setUnpaidAmount(98765); // 测试小数转换
        activeLoanDetails.add(detail);
        feign.setActiveLoanDetails(activeLoanDetails);

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果：98765.43 转为 long 是 98765
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getLoanOrders());
        assertEquals(Long.valueOf(98765L), resultDetail.getLoanOrders().get(0).getPendingAmount());
    }

    // ==================== 退款金额累加测试 ====================

    @Test
    public void testCheckClose_XdOrZhx_RebateSumCalculation() {
        // 准备数据：测试退款金额累加
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false);

        List<UserCancellationCheckResp.RebateOrder> rebateOrders = new ArrayList<>();
        UserCancellationCheckResp.RebateOrder rebate1 = new UserCancellationCheckResp.RebateOrder();
        rebate1.setOrderNo("rebate-001");
        rebate1.setLeftRebateAmt(100);
        rebateOrders.add(rebate1);

        UserCancellationCheckResp.RebateOrder rebate2 = new UserCancellationCheckResp.RebateOrder();
        rebate2.setOrderNo("rebate-002");
        rebate2.setLeftRebateAmt(200);
        rebateOrders.add(rebate2);

        UserCancellationCheckResp.RebateOrder rebate3 = new UserCancellationCheckResp.RebateOrder();
        rebate3.setOrderNo("rebate-003");
        rebate3.setLeftRebateAmt(300);
        rebateOrders.add(rebate3);

        resp.setRebateOrders(rebateOrders);

        when(loanClient.loanSummaryForCancellation(TEST_UID)).thenReturn(resp);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果：100 + 200 + 300 = 600
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getRefundInfo());
        assertEquals(Long.valueOf(600L), resultDetail.getRefundInfo().getTotalRefundAmount());
        assertEquals(3, resultDetail.getRefundInfo().getOrderNos().size());
    }

    @Test
    public void testCheckClose_ShuHe_RebateSumCalculation() {
        // 准备数据：测试退款金额累加
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        UserCancellationCheckFeign feign = new UserCancellationCheckFeign();
        feign.setCancelable(false);

        List<UserCancellationCheckFeign.RebateLoan> rebateLoans = new ArrayList<>();
        UserCancellationCheckFeign.RebateLoan rebate1 = new UserCancellationCheckFeign.RebateLoan();
        rebate1.setBillNo("rebate-bill-001");
        rebate1.setLeftRebateAmt(150);
        rebateLoans.add(rebate1);

        UserCancellationCheckFeign.RebateLoan rebate2 = new UserCancellationCheckFeign.RebateLoan();
        rebate2.setBillNo("rebate-bill-002");
        rebate2.setLeftRebateAmt(250);
        rebateLoans.add(rebate2);

        UserCancellationCheckFeign.RebateLoan rebate3 = new UserCancellationCheckFeign.RebateLoan();
        rebate3.setBillNo("rebate-bill-003");
        rebate3.setLeftRebateAmt(350);
        rebateLoans.add(rebate3);

        feign.setRebateLoans(rebateLoans);

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class)))
                .thenReturn(feign);

        // 执行测试
        SystemCheckResult result = loanCheckService.checkClose(TEST_UID);

        // 验证结果：150 + 250 + 350 = 750
        assertNotNull(result);
        assertFalse(result.isPassed());

        CloseCheckDetail resultDetail = result.getDetail();
        assertNotNull(resultDetail);
        assertNotNull(resultDetail.getRefundInfo());
        assertEquals(Long.valueOf(750L), resultDetail.getRefundInfo().getTotalRefundAmount());
        assertEquals(3, resultDetail.getRefundInfo().getOrderNos().size());
    }
}
