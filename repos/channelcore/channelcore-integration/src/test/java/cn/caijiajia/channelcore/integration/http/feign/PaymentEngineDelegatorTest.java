package cn.caijiajia.channelcore.integration.http.feign;

import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.paymentengine.PaymentEngineDelegator;
import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.SignContractFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentEngineDelegatorTest {

    @Mock
    private SignContractFeignClient signContractFeignClient;
    @Mock
    private BindCardFeignClient bindCardFeignClient;
    @InjectMocks
    private PaymentEngineDelegator delegator;

    private TrySignContractReq trySignReq;
    private ComfirmSignContractReq confirmSignReq;
    private RefreshSignCardReq refreshCardReq;
    private NoCodeBindCardReq noCodeBindReq;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        trySignReq = new TrySignContractReq();
        confirmSignReq = new ComfirmSignContractReq();
        refreshCardReq = new RefreshSignCardReq();
        noCodeBindReq = new NoCodeBindCardReq();
    }

    // ============================== trySignContract 测试 ==============================
    @Test
    public void testTrySignContract_Success() {
        // 模拟正常返回
        TrySignContractResp mockResp = new TrySignContractResp();
        when(signContractFeignClient.trySignContract(trySignReq)).thenReturn(mockResp);

        // 执行测试
        TrySignContractResp response = delegator.trySignContract(trySignReq);

        // 验证结果
        assertSame(mockResp, response);
        verify(signContractFeignClient, times(1)).trySignContract(trySignReq);
    }

    @Test(expected = ServiceException.class)
    public void testTrySignContract_Failure() {
        // 模拟异常
        when(signContractFeignClient.trySignContract(trySignReq)).thenThrow(new RuntimeException("Test exception"));

        // 执行测试
        delegator.trySignContract(trySignReq);
    }

    // ============================== confirmSignContract 测试 ==============================
    @Test
    public void testConfirmSignContract_Success() {
        ComfirmSignContractResp mockResp = new ComfirmSignContractResp();
        when(signContractFeignClient.comfirmSignContract(confirmSignReq)).thenReturn(mockResp);

        ComfirmSignContractResp response = delegator.confirmSignContract(confirmSignReq);

        assertSame(mockResp, response);
        verify(signContractFeignClient, times(1)).comfirmSignContract(confirmSignReq);
    }

    @Test(expected = ServiceException.class)
    public void testConfirmSignContract_Failure() {
        when(signContractFeignClient.comfirmSignContract(confirmSignReq)).thenThrow(new RuntimeException("Test exception"));
        delegator.confirmSignContract(confirmSignReq);
    }

    // ============================== refreshSignCard 测试 ==============================
    @Test
    public void testRefreshSignCard_Success() {
        RefreshSignCardResp mockResp = new RefreshSignCardResp();
        when(signContractFeignClient.refreshSignCard(refreshCardReq)).thenReturn(mockResp);

        RefreshSignCardResp response = delegator.refreshSignCard(refreshCardReq);

        assertSame(mockResp, response);
        verify(signContractFeignClient, times(1)).refreshSignCard(refreshCardReq);
    }

    @Test(expected = ServiceException.class)
    public void testRefreshSignCard_Failure() {
        when(signContractFeignClient.refreshSignCard(refreshCardReq)).thenThrow(new RuntimeException("Test exception"));
        delegator.refreshSignCard(refreshCardReq);
    }

    // ============================== noCodeBindCard 测试 ==============================
    @Test
    public void testNoCodeBindCard_Success() {
        ConfirmNoCodeBindCardResp mockResp = new ConfirmNoCodeBindCardResp();
        when(bindCardFeignClient.noCodeBindCard(noCodeBindReq)).thenReturn(mockResp);

        ConfirmNoCodeBindCardResp response = delegator.noCodeBindCard(noCodeBindReq);

        assertSame(mockResp, response);
        verify(bindCardFeignClient, times(1)).noCodeBindCard(noCodeBindReq);
    }

    @Test(expected = ServiceException.class)
    public void testNoCodeBindCard_Failure() {
        when(bindCardFeignClient.noCodeBindCard(noCodeBindReq)).thenThrow(new RuntimeException("Test exception"));
        delegator.noCodeBindCard(noCodeBindReq);
    }


}