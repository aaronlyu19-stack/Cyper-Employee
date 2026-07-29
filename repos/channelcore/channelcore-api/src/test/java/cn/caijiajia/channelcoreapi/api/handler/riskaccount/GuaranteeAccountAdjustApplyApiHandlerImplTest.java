package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustApplyResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustType;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * GuaranteeAccountAdjustApplyApiHandlerImpl 的单元测试类 (不使用 PowerMock)
 */
@ExtendWith(MockitoExtension.class)
public class GuaranteeAccountAdjustApplyApiHandlerImplTest {

    @InjectMocks
    private GuaranteeAccountAdjustApplyApiHandlerImpl handler;

    @Mock
    private LockService lockService;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;


    // 如果采用依赖注入方式，需要添加这些 mock 对象
    // @Mock
    // private RiskAccountMapping riskAccountMapping;
    //
    // @Mock
    // private RespUtil respUtil;

    @BeforeEach
    public void setUp() {
        // 初始化 MockitoAnnotations（如果需要）
    }

    /**
     * 测试正常流程
     */
    @Test
    public void testHandle_NormalFlow() {
        // 准备测试数据
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setCreditLimit(1000);
        req.setBeforeCreditLimit(500);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setCode(ResponseEnum.SUCCESS);
        accountAdjustBO.setMsg("成功");
        accountAdjustBO.setAdjustStatus(AccountAdjustStatus.SUCCESS);

        AccountAdjustApplyResp resp = new AccountAdjustApplyResp();
        resp.setAdjustStatus(AccountAdjustStatus.SUCCESS);

        // Mock lockService
        when(lockService.lock(anyString(), any(Supplier.class))).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // Mock 业务服务
        doAnswer(invocation -> {
            AccountAdjustBO bo = invocation.getArgument(0);
            bo.setAdjustStatus(AccountAdjustStatus.SUCCESS);
            return null;
        }).when(riskAccountOperationService).riskAccountAdjustApply(any(AccountAdjustBO.class));

        // 执行测试
        AccountAdjustApplyResp result = handler.handle(req);

        // 验证结果
        assertNotNull(result);
        assertEquals(AccountAdjustStatus.SUCCESS, result.getAdjustStatus());

        // 验证调用
        verify(riskAccountOperationService).riskAccountAdjustApply(any(AccountAdjustBO.class));
    }

    /**
     * 测试额度变更时 creditLimit 为 null
     */
    @Test
    public void testHandle_CreditLimitIsNull() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setBeforeCreditLimit(500);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试额度变更时 creditLimit 小于等于 0
     */
    @Test
    public void testHandle_CreditLimitIsZero() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setCreditLimit(0);
        req.setBeforeCreditLimit(500);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试额度变更时 beforeCreditLimit 为 null
     */
    @Test
    public void testHandle_BeforeCreditLimitIsNull() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setCreditLimit(1000);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试额度变更时 beforeCreditLimit 小于等于 0
     */
    @Test
    public void testHandle_BeforeCreditLimitIsZero() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setCreditLimit(1000);
        req.setBeforeCreditLimit(0);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试费率变更时 annualFeeRate 为 null
     */
    @Test
    public void testHandle_AnnualFeeRateIsNull() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.PRICING_CHANGE);
        req.setBeforeAnnualFeeRate(new BigDecimal("0.1"));
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试费率变更时 annualFeeRate 小于等于 0
     */
    @Test
    public void testHandle_AnnualFeeRateIsZero() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.PRICING_CHANGE);
        req.setAnnualFeeRate(BigDecimal.ZERO);
        req.setBeforeAnnualFeeRate(new BigDecimal("0.1"));
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试费率变更时 beforeAnnualFeeRate 为 null
     */
    @Test
    public void testHandle_BeforeAnnualFeeRateIsNull() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.PRICING_CHANGE);
        req.setAnnualFeeRate(new BigDecimal("0.1"));
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试费率变更时 beforeAnnualFeeRate 小于等于 0
     */
    @Test
    public void testHandle_BeforeAnnualFeeRateIsZero() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.PRICING_CHANGE);
        req.setAnnualFeeRate(new BigDecimal("0.1"));
        req.setBeforeAnnualFeeRate(BigDecimal.ZERO);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        assertThrows(ApiBizException.class, () -> handler.handle(req));
    }

    /**
     * 测试加锁失败
     */
    @Test
    public void testHandle_LockFailure() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setCreditLimit(1000);
        req.setBeforeCreditLimit(500);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        when(lockService.lock(anyString(), any(Supplier.class))).thenThrow(new RuntimeException("Lock failed"));

        assertThrows(RuntimeException.class, () -> handler.handle(req));
    }

    /**
     * 测试业务处理失败
     */
    @Test
    public void testHandle_BusinessFailure() {
        AccountAdjustApplyReq req = new AccountAdjustApplyReq();
        req.setAdjustType(AccountAdjustType.CREDIT_LIMIT_CHANGE);
        req.setCreditLimit(1000);
        req.setBeforeCreditLimit(500);
        req.setChannel("testChannel");
        req.setAdjustSerial("testSerial");

        doThrow(new RuntimeException("Business failed")).when(riskAccountOperationService).riskAccountAdjustApply(any(AccountAdjustBO.class));

        when(lockService.lock(anyString(), any(Supplier.class))).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        assertThrows(RuntimeException.class, () -> handler.handle(req));
    }
}
