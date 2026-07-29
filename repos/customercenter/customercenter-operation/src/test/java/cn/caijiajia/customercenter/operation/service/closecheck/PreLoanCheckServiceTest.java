package cn.caijiajia.customercenter.operation.service.closecheck;


import base.BaseMockTest;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.hbloandeal.common.resp.PreLoanInfoResp;
import cn.caijiajia.hbloandeal.feignclient.LoanDealFeignClient;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 功能描述：预借款
 *
 * @author 刘豪
 * @date 2024/5/29 16:52
 */
public class PreLoanCheckServiceTest extends BaseMockTest {

    @Mock
    private LoanDealFeignClient loanDealFeignClient;

    @InjectMocks
    private PreLoanCheckService preLoanCheckService;

    @Test
    public void testCheckCloseWithPreLoanOrder() {
        String uid = "testUid";
        PreLoanInfoResp preLoanInfoResp = new PreLoanInfoResp();
        PreLoanInfoResp.PreLoanInfo preLoanInfo = new PreLoanInfoResp.PreLoanInfo();
        preLoanInfo.setStatus("INIT");
        preLoanInfoResp.setPreLoanInfoList(Collections.singletonList(preLoanInfo));

        when(loanDealFeignClient.queryPreLoanInfo(uid)).thenReturn(preLoanInfoResp);

        CustomerCloseAuditReport result = preLoanCheckService.checkClose(uid);

        verify(loanDealFeignClient).queryPreLoanInfo(uid);
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.PRE_LOAN.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.PRE_LOAN.getDesc(), result.getStepName());
        assertEquals(uid, result.getCustomerUid());
        assertFalse(result.getAuditFlag());
        assertEquals("存在预借款订单", result.getAuditReason());
    }

    @Test
    public void testCheckCloseWithoutPreLoanOrder() {
        String uid = "testUid";
        PreLoanInfoResp preLoanInfoResp = new PreLoanInfoResp();
        preLoanInfoResp.setPreLoanInfoList(Collections.emptyList());

        when(loanDealFeignClient.queryPreLoanInfo(uid)).thenReturn(preLoanInfoResp);

        CustomerCloseAuditReport result = preLoanCheckService.checkClose(uid);

        verify(loanDealFeignClient).queryPreLoanInfo(uid);
        assertNotNull(result);
        assertTrue(result.getAuditFlag());
        assertEquals("无预借款订单", result.getAuditReason());
    }

    @Test
    public void testCheckCloseWithException() {
        String uid = "testUid";
        when(loanDealFeignClient.queryPreLoanInfo(uid)).thenThrow(new RuntimeException("服务调用失败"));

        CustomerCloseAuditReport result = preLoanCheckService.checkClose(uid);

        verify(loanDealFeignClient).queryPreLoanInfo(uid);
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertEquals("预借款订单检查失败", result.getAuditReason());
    }

}