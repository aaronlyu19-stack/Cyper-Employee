package cn.sunline.cls.own.service.tnq.cancellation;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckReq;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.IProcessFilter.ExecuteStatus;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 *
 * desc:
 *
 * @author 1+7
 * @date 2025/9/11 3:22 PM
 */
@RunWith(PowerMockRunner.class)
public class UserCancellationCheckFilterTest {

    @InjectMocks
    private UserCancellationCheckFilter filter;

    @Mock
    private RPCHandler rpcHandler;

    @Mock
    private ClsTxnContext<UserCancellationCheckReq, UserCancellationCheckResp> context;

    @Mock
    private UserCancellationCheckReq req;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试用例 1：TNQBill 查询返回为 null
     */
    @Test
    public void testProcess_TnqBillReturnsNull() {
        // 模拟输入
        when(context.getReqInfo()).thenReturn(req);
        when(req.getUid()).thenReturn("12345");
        when(rpcHandler.handler(anyString(), anyString(), any(), any())).thenReturn(null);

        // 执行被测方法
        ExecuteStatus status = filter.process(context);

        // 验证调用
        verify(context).getReqInfo();
        verify(req).getUid();

        // 使用 ArgumentCaptor 捕获 setRespInfo 的参数
        ArgumentCaptor<UserCancellationCheckResp> respCaptor = ArgumentCaptor.forClass(UserCancellationCheckResp.class);
        verify(context).setRespInfo(respCaptor.capture());

        // 验证结果
        UserCancellationCheckResp capturedResp = respCaptor.getValue();
        assertTrue(capturedResp.isCancelable());
        assertEquals(ExecuteStatus.CONTINUE, status);
    }

    /**
     * 测试用例 2：TNQBill 查询返回正常数据
     */
    @Test
    public void testProcess_TnqBillReturnsValidData() {
        // 构造 mock 的 LoanInfoNewItem
        LoanInfoNewItem loan1 = mock(LoanInfoNewItem.class);
        when(loan1.getIsLending()).thenReturn("Y");
        when(loan1.getBillNo()).thenReturn("bill001");
        when(loan1.getAssetId()).thenReturn("asset001");
        when(loan1.getUnpaidAmt()).thenReturn(new BigDecimal("1000"));
        when(loan1.getRepayRefundableAmt()).thenReturn(new BigDecimal("0"));
        when(loan1.getRebateRefundableAmt()).thenReturn(new BigDecimal("0"));

        LoanInfoNewItem loan2 = mock(LoanInfoNewItem.class);
        when(loan2.getIsLending()).thenReturn("N");
        when(loan2.getRepayRefundableAmt()).thenReturn(new BigDecimal("200"));
        when(loan2.getRebateRefundableAmt()).thenReturn(new BigDecimal("100"));
        when(loan2.getBillNo()).thenReturn("bill002");

        // 构造 TNQBillResp
        TNQBillResp tnqBillResp = new TNQBillResp();
        tnqBillResp.setLoanList(Arrays.asList(loan1, loan2));

        // 模拟输入
        when(context.getReqInfo()).thenReturn(req);
        when(req.getUid()).thenReturn("12345");
        when(rpcHandler.handler(anyString(), anyString(), any(), any())).thenReturn(tnqBillResp);

        // 执行被测方法
        ExecuteStatus status = filter.process(context);

        // 验证调用
        verify(context).getReqInfo();
        verify(req).getUid();
//        verify(rpcHandler).handler("txnCommonHandler", "tnqBill", any(), any());

        // 使用 ArgumentCaptor 捕获 setRespInfo 的参数
        ArgumentCaptor<UserCancellationCheckResp> respCaptor = ArgumentCaptor.forClass(UserCancellationCheckResp.class);
        verify(context).setRespInfo(respCaptor.capture());

        // 验证结果
        UserCancellationCheckResp capturedResp = respCaptor.getValue();
        List<UserCancellationCheckResp.ActiveLoanDetail> activeLoans = capturedResp.getActiveLoanDetails();
        List<UserCancellationCheckResp.RebateLoan> rebateLoans = capturedResp.getRebateLoans();
        boolean cancelable = capturedResp.isCancelable();

        assertEquals(1, activeLoans.size());
        assertEquals("bill001", activeLoans.get(0).getBillNo());
        assertEquals("asset001", activeLoans.get(0).getAssetId());
        assertEquals(1000, activeLoans.get(0).getUnpaidAmount());

        assertEquals(1, rebateLoans.size());
        assertEquals("bill002", rebateLoans.get(0).getBillNo());
        assertEquals(300, rebateLoans.get(0).getLeftRebateAmt());

        assertFalse(cancelable);
        assertEquals(ExecuteStatus.CONTINUE, status);
    }
}
