package cn.caijiajia.channelcoreapi.service.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.settlecert.SettleCertQueryApiHandlerImpl;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertQueryBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * SettleCertQueryApiHandlerImpl 测试类
 *
 * @author liuchenglong
 * @date 2025-09-02 16:42
 */
@ExtendWith(MockitoExtension.class)
class SettleCertQueryApiHandlerImplTest {

    @InjectMocks
    private SettleCertQueryApiHandlerImpl handler;

    @Mock
    private SettleCertService settleCertService;

    /**
     * TC001: 正常流程测试
     */
    @Test
    void testHandle_NormalCase() {
        // 准备数据
        SettleCertQueryReq req = new SettleCertQueryReq();
        req.setChannel("channel1");
        req.setApplySerial("apply123")
                .setChannelLoanId("loan123");

        SettleCertResultBO resultBO = new SettleCertResultBO();
        resultBO.setCode(ResponseEnum.SUCCESS);
        resultBO.setMsg(ResponseEnum.SUCCESS.getMsg());
        resultBO.setSettleCertStatus(SettleCertStatusEnum.ISSUING);

        // Mock业务逻辑
        when(settleCertService.querySettleCert(any(SettleCertQueryBO.class))).thenReturn(resultBO);

        // 执行测试
        SettleCertQueryResp actualResp = handler.handle(req);

        // 验证
        verify(settleCertService, times(1)).querySettleCert(any(SettleCertQueryBO.class));
        assertEquals(ResponseEnum.SUCCESS.getCode(), actualResp.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), actualResp.getMsg());
        assertEquals(SettleCertStatusEnum.ISSUING, actualResp.getSettleCertStatus());
    }
}
