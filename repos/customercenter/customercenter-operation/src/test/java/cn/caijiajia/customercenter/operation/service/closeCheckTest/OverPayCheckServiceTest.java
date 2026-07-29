package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.OverPayCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：溢缴款注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class OverPayCheckServiceTest {

    @Mock
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @InjectMocks
    private OverPayCheckService overPayCheckService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_NoBalances() {
        // 准备测试数据
        String uid = "testUid";

        // 模拟Feign客户端行为
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenReturn(null);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testCheckClose_OneBalance_WithNoOverpay() {
        // 准备测试数据
        String uid = "testUid";
        
        GetBalanceResp balanceResp = new GetBalanceResp();
        balanceResp.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
        balanceResp.setAccountType(AccountTypeEnum.DEBIT);
        balanceResp.setAvailableBalance(0); // 无溢缴款

        List<GetBalanceResp> balances = Arrays.asList(balanceResp);

        // 模拟Feign客户端行为
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenReturn(balances);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testCheckClose_OneBalance_WithOverpay() {
        // 准备测试数据
        String uid = "testUid";
        
        GetBalanceResp balanceResp = new GetBalanceResp();
        balanceResp.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
        balanceResp.setAccountType(AccountTypeEnum.DEBIT);
        balanceResp.setAvailableBalance(1000); // 有溢缴款

        List<GetBalanceResp> balances = Arrays.asList(balanceResp);

        // 模拟Feign客户端行为
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenReturn(balances);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertNotNull(result.getDetail());

        CloseCheckDetail detail = result.getDetail();
        assertEquals(Long.valueOf(1000L), detail.getOverpayAmount());

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testCheckClose_MultipleBalances() {
        // 准备测试数据
        String uid = "testUid";
        
        GetBalanceResp balanceResp1 = new GetBalanceResp();
        balanceResp1.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
        balanceResp1.setAccountType(AccountTypeEnum.DEBIT);
        balanceResp1.setAvailableBalance(1000);
        
        GetBalanceResp balanceResp2 = new GetBalanceResp();
        balanceResp2.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
        balanceResp2.setAccountType(AccountTypeEnum.DEBIT);
        balanceResp2.setAvailableBalance(2000);

        List<GetBalanceResp> balances = Arrays.asList(balanceResp1, balanceResp2);

        // 模拟Feign客户端行为
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenReturn(balances);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertNull(result.getDetail()); // 多条结果时不构建详情

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testCheckClose_WrongBusinessType() {
        // 准备测试数据
        String uid = "testUid";
        
        GetBalanceResp balanceResp = new GetBalanceResp();
        balanceResp.setBusinessType(BusinessTypeEnum.API_ASSET.name()); // 错误的业务类型
        balanceResp.setAccountType(AccountTypeEnum.DEBIT);
        balanceResp.setAvailableBalance(1000);

        List<GetBalanceResp> balances = Arrays.asList(balanceResp);

        // 模拟Feign客户端行为
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenReturn(balances);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testCheckClose_WrongAccountType() {
        // 准备测试数据
        String uid = "testUid";
        
        GetBalanceResp balanceResp = new GetBalanceResp();
        balanceResp.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
        balanceResp.setAccountType(AccountTypeEnum.CREDIT); // 错误的账户类型
        balanceResp.setAvailableBalance(1000);

        List<GetBalanceResp> balances = Arrays.asList(balanceResp);

        // 模拟Feign客户端行为
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenReturn(balances);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testCheckClose_FeignClientException() {
        // 准备测试数据
        String uid = "testUid";
        RuntimeException exception = new RuntimeException("Feign client error");

        // 模拟Feign客户端抛出异常
        when(accountBalanceFeignClient.listBalances(anyString(), eq(AccountTypeEnum.DEBIT), isNull()))
                .thenThrow(exception);

        // 执行测试
        SystemCheckResult result = overPayCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.OVERPAY, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertEquals(exception, result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(accountBalanceFeignClient, times(1))
                .listBalances(uid, AccountTypeEnum.DEBIT, null);
    }

    @Test
    void testGetSystemType() {
        // 执行测试
        InternalCheckSystemEnum systemType = overPayCheckService.getSystemType();

        // 验证结果
        assertEquals(InternalCheckSystemEnum.OVERPAY, systemType);
    }
}
