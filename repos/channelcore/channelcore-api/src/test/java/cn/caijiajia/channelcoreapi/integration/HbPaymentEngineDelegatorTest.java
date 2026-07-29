package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.integration.paymentengine.impl.HbPaymentEngineDelegator;
import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import cn.caijiajia.paymentengine.feignclient.SignContractFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * paymentEngine 测试
 *
 * @author liuchenglong
 * @date 2025-07-01 15:04
 */
@ExtendWith(MockitoExtension.class)
class HbPaymentEngineDelegatorTest {
    @InjectMocks
    private HbPaymentEngineDelegator hbPaymentEngineDelegator;

    @Mock
    private SignContractFeignClient signContractFeignClient;


    private BindCardBO bindCardBO;
    private BindCardConfirmBO bindCardConfirmBO;
    private RefreshSignCardBO refreshSignCardBO;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        bindCardBO = new BindCardBO()
                .setChannelBindCardSerial("bind123")
                .setBankCardNo("123456789")
                .setIdentificationNo("ID123")
                .setMobile("13800000000")
                .setChannel("channel1")
                .setBusinessType(ApiBusinessTypeEnum.API_ASSET);

        bindCardConfirmBO = new BindCardConfirmBO()
                .setChannelBindCardSerial("confirm123")
                .setVerifyCode("123456");

        refreshSignCardBO = new RefreshSignCardBO()
                .setBizSerialList(Arrays.asList("refresh1", "refresh2"))
                .setUid("user123");
    }

    @Test
    void trySignContract_Success() {
        // 准备mock数据
        TrySignContractResp mockResp = new TrySignContractResp();
        mockResp.setTransSerial("trans123");
        mockResp.setTransStatus("SUCCESS");

        when(signContractFeignClient.trySignContract(any(TrySignContractReq.class))).thenReturn(mockResp);

        // 执行测试
        BindCardSubmitBO result = hbPaymentEngineDelegator.trySignContract(bindCardBO);

        // 验证结果
        assertNotNull(result);
        assertEquals("trans123", result.getTransSerial());
        assertEquals("SUCCESS", result.getTransStatus());

        // 验证交互
        verify(signContractFeignClient).trySignContract(any(TrySignContractReq.class));

    }

    @Test
    void confirmSignContract_Success() {
        // 准备mock数据
        ComfirmSignContractResp mockResp = new ComfirmSignContractResp();
        mockResp.setHbCode(108000000);

        when(signContractFeignClient.comfirmSignContract(any(ComfirmSignContractReq.class))).thenReturn(mockResp);

        // 执行测试
        BindCardConfirmSubmitBO result = hbPaymentEngineDelegator.confirmSignContract(bindCardConfirmBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(108000000, result.getHbCode());

        // 验证交互
        verify(signContractFeignClient).comfirmSignContract(argThat(req ->
                req.getBizSerial().equals("confirm123") &&
                        req.getVerifyValue().equals("123456")
        ));
    }

    @Test
    void refreshSignCard_Success() {
        // 准备mock数据
        RefreshSignCardResp mockResp = new RefreshSignCardResp();
        mockResp.setSignCardVoList(Collections.singletonList(new SignCardVo()));

        when(signContractFeignClient.refreshSignCard(any(RefreshSignCardReq.class))).thenReturn(mockResp);

        // 执行测试
        RefreshSignCardResultBO result = hbPaymentEngineDelegator.refreshSignCard(refreshSignCardBO);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getSignCardBOList());
        assertEquals(1, result.getSignCardBOList().size());

        // 验证交互
        verify(signContractFeignClient).refreshSignCard(argThat(req ->
                req.getBizSerialList().equals(Arrays.asList("refresh1", "refresh2")) &&
                        req.getUid().equals("user123")
        ));
    }

    @Test
    void trySignContract_Exception() {
        // 模拟feign调用抛出异常
        when(signContractFeignClient.trySignContract(any(TrySignContractReq.class)))
                .thenThrow(new RuntimeException("Feign error"));

        // 执行测试并验证异常
        assertThrows(RuntimeException.class, () -> {
            hbPaymentEngineDelegator.trySignContract(bindCardBO);
        });

        // 验证交互
        verify(signContractFeignClient).trySignContract(any(TrySignContractReq.class));
    }
}
