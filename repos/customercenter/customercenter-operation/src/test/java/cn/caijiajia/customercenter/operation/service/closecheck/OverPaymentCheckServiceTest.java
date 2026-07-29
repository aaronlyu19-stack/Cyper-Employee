package cn.caijiajia.customercenter.operation.service.closecheck;

import base.BaseMockTest;
import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 功能描述：注销服务溢缴款校验
 *
 * @author 刘豪
 * @date 2024/5/30 11:21
 */
public class OverPaymentCheckServiceTest extends BaseMockTest {
    @InjectMocks
    private OverPaymentCheckService overPaymentCheckService;

    @Mock
    private AccountBalanceFeignClient accountBalanceFeignClient;


    @Test
    public void testCheckCloseWithNoOverPayment() {
        // 模拟账户信息查询返回无溢缴款情况
        String uid = "123456";
        List<GetBalanceResp> balances = Collections.emptyList();

        when(accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, null)).thenReturn(balances);

        CustomerCloseAuditReport report = overPaymentCheckService.checkClose(uid);

        assertEquals(CloseCheckTypeEnum.OVER_PAYMENT.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.OVER_PAYMENT.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertTrue(report.getAuditFlag());
        assertEquals(OverPaymentCheckService.NO_OVER_PAYMENT_REASON, report.getAuditReason());
    }

    @Test
    public void testCheckCloseWithNullAccountInfo() {
        // 模拟账户信息查询返回为空情况
        String uid = "123456";

        when(accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, null)).thenReturn(null);

        CustomerCloseAuditReport report = overPaymentCheckService.checkClose(uid);

        assertTrue(report.getAuditFlag());
        assertEquals(OverPaymentCheckService.OVER_PAYMENT_IS_NULL_REASON, report.getAuditReason());
    }

    @Test
    public void testCheckCloseWithOverPayment() {
        // 模拟账户信息查询返回有溢缴款情况
        String uid = "123456";
        GetBalanceResp overPayment = new GetBalanceResp();
        overPayment.setAvailableBalance((int) 100); // 溢缴款余额
        overPayment.setBusinessType("ENJOY_PAY");
        overPayment.setAccountType(AccountTypeEnum.DEBIT);
        List<GetBalanceResp> balances = Arrays.asList(overPayment);

        when(accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, null)).thenReturn(balances);

        CustomerCloseAuditReport report = overPaymentCheckService.checkClose(uid);

        assertFalse(report.getAuditFlag());
        // 此处假设generateOverPaymentReport会设置正确的审核状态和原因
    }

    @Test
    public void testCheckCloseWithException() {
        // 模拟账户信息查询时抛出异常
        String uid = "123456";

        when(accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, null)).thenThrow(new RuntimeException("网络异常"));

        CustomerCloseAuditReport report = overPaymentCheckService.checkClose(uid);

        assertFalse(report.getAuditFlag());
        assertTrue(report.getSkipAuditFlag());
        // 验证异常信息被正确设置为审核原因
    }
}