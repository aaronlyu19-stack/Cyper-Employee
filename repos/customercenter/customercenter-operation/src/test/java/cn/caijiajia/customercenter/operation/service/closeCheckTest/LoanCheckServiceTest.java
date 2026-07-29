package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.LoanCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.loancore.common.resp.UserCancellationCheckResp;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import cn.sunline.feignclient.UserCancellationCheckClient;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckFeign;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckReqFeign;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：账务注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class LoanCheckServiceTest {

    @InjectMocks
    private LoanCheckService loanCheckService;

    @Mock
    private LoanClient loanClient;

    @Mock
    private CommonConfigs commonConfigs;

    @Mock
    private UserCancellationCheckClient userCancellationCheckClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_ShuHe_Pass() {
        // Given
        String uid = "testUid";
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0); // 数禾主体

        UserCancellationCheckReqFeign reqFeign = new UserCancellationCheckReqFeign();
        reqFeign.setUid(uid);

        UserCancellationCheckFeign resp = new UserCancellationCheckFeign();
        resp.setCancelable(true); // 校验通过

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class))).thenReturn(resp);

        // When
        SystemCheckResult result = loanCheckService.checkClose(uid);

        // Then
        assertTrue(result.isPassed());
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertNull(result.getDetail());
        assertNull(result.getError());
        verify(commonConfigs, times(1)).getIsCqxdOrZhx();
        verify(userCancellationCheckClient, times(1)).loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class));
    }

    @Test
    void testCheckClose_ShuHe_NotPass() {
        // Given
        String uid = "testUid";
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0); // 数禾主体

        UserCancellationCheckReqFeign reqFeign = new UserCancellationCheckReqFeign();
        reqFeign.setUid(uid);

        UserCancellationCheckFeign resp = new UserCancellationCheckFeign();
        resp.setCancelable(false); // 校验不通过

        // 在贷订单详情
        UserCancellationCheckFeign.ActiveLoanDetail activeLoanDetail = new UserCancellationCheckFeign.ActiveLoanDetail();
        activeLoanDetail.setBillNo("order123");
        activeLoanDetail.setAssetId("asset456");
        activeLoanDetail.setUnpaidAmount(1000);
        resp.setActiveLoanDetails(Arrays.asList(activeLoanDetail));

        // 退款订单详情
        UserCancellationCheckFeign.RebateLoan rebateLoan = new UserCancellationCheckFeign.RebateLoan();
        rebateLoan.setBillNo("rebate123");
        rebateLoan.setLeftRebateAmt(500);
        resp.setRebateLoans(Arrays.asList(rebateLoan));

        when(userCancellationCheckClient.loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class))).thenReturn(resp);

        // When
        SystemCheckResult result = loanCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNotNull(result.getDetail());
        assertNull(result.getError());
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());

        // 验证详情内容
        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getLoanOrders());
        assertEquals(1, detail.getLoanOrders().size());
        assertEquals("order123", detail.getLoanOrders().get(0).getOrderNo());
        assertEquals("asset456", detail.getLoanOrders().get(0).getAssetId());
        assertEquals(Long.valueOf(1000), detail.getLoanOrders().get(0).getPendingAmount());

        assertNotNull(detail.getRefundInfo());
        assertEquals(1, detail.getRefundInfo().getOrderNos().size());
        assertTrue(detail.getRefundInfo().getOrderNos().contains("rebate123"));
        assertEquals(Long.valueOf(500), detail.getRefundInfo().getTotalRefundAmount());

        verify(commonConfigs, times(1)).getIsCqxdOrZhx();
        verify(userCancellationCheckClient, times(1)).loanSummaryForCancellation(any(UserCancellationCheckReqFeign.class));
    }

    @Test
    void testCheckClose_CqxdOrZhx_Pass() {
        // Given
        String uid = "testUid";
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(LoanCheckService.XD_OR_ZHX); // 小贷中禾信主体

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(true); // 校验通过

        when(loanClient.loanSummaryForCancellation(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = loanCheckService.checkClose(uid);

        // Then
        assertTrue(result.isPassed());
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        assertNull(result.getDetail());
        assertNull(result.getError());
        verify(commonConfigs, times(1)).getIsCqxdOrZhx();
        verify(loanClient, times(1)).loanSummaryForCancellation(uid);
    }

    @Test
    void testCheckClose_CqxdOrZhx_NotPass() {
        // Given
        String uid = "testUid";
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(LoanCheckService.XD_OR_ZHX); // 小贷中禾信主体

        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        resp.setCancelable(false); // 校验不通过

        // 在贷订单详情
        UserCancellationCheckResp.ActiveLoanDetail activeLoanDetail = new UserCancellationCheckResp.ActiveLoanDetail();
        activeLoanDetail.setOrderNo("order123");
        activeLoanDetail.setAssetId("asset456");
        activeLoanDetail.setUnpaidAmount(1000);
        resp.setActiveLoanDetails(Arrays.asList(activeLoanDetail));

        // 退款订单详情
        UserCancellationCheckResp.RebateOrder rebateOrder = new UserCancellationCheckResp.RebateOrder();
        rebateOrder.setOrderNo("rebate123");
        rebateOrder.setLeftRebateAmt(500);
        resp.setRebateOrders(Arrays.asList(rebateOrder));

        when(loanClient.loanSummaryForCancellation(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = loanCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNotNull(result.getDetail());
        assertNull(result.getError());
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());

        // 验证详情内容
        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getLoanOrders());
        assertEquals(1, detail.getLoanOrders().size());
        assertEquals("order123", detail.getLoanOrders().get(0).getOrderNo());
        assertEquals("asset456", detail.getLoanOrders().get(0).getAssetId());
        assertEquals(Long.valueOf(1000), detail.getLoanOrders().get(0).getPendingAmount());

        assertNotNull(detail.getRefundInfo());
        assertEquals(1, detail.getRefundInfo().getOrderNos().size());
        assertTrue(detail.getRefundInfo().getOrderNos().contains("rebate123"));
        assertEquals(Long.valueOf(500), detail.getRefundInfo().getTotalRefundAmount());

        verify(commonConfigs, times(1)).getIsCqxdOrZhx();
        verify(loanClient, times(1)).loanSummaryForCancellation(uid);
    }

    @Test
    void testCheckClose_Exception() {
        // Given
        String uid = "testUid";
        when(commonConfigs.getIsCqxdOrZhx()).thenThrow(new RuntimeException("Config Exception"));

        // When
        SystemCheckResult result = loanCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNull(result.getDetail());
        assertNotNull(result.getError());
        assertEquals(InternalCheckSystemEnum.LOAN, result.getSystemType());
        verify(commonConfigs, times(1)).getIsCqxdOrZhx();
    }

    @Test
    void testGetSystemType() {
        // When
        InternalCheckSystemEnum systemType = loanCheckService.getSystemType();

        // Then
        assertEquals(InternalCheckSystemEnum.LOAN, systemType);
    }

}
