package cn.caijiajia.channelcoreapi.service.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyResp;
import cn.caijiajia.channelcoreapi.api.handler.settlecert.SettleCertApplyApiHandlerImpl;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SettleCertApplyApiHandlerImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-09-02 16:30
 */
@ExtendWith(MockitoExtension.class)
class SettleCertApplyApiHandlerImplTest {

    @InjectMocks
    private SettleCertApplyApiHandlerImpl handler;

    @Mock
    private LockService lockService;

    @Mock
    private SettleCertService settleCertService;

    /**
     * TC001: 正常流程测试
     */
    @Test
    void testHandle_NormalCase() {
        // 准备数据
        SettleCertApplyReq req = new SettleCertApplyReq();
        req.setChannel("channel1");
        req.setApplySerial("apply123")
                .setChannelLoanId("loan123");

        SettleCertResultBO resultBO = new SettleCertResultBO();
        resultBO.setCode(ResponseEnum.SUCCESS);
        resultBO.setMsg(ResponseEnum.SUCCESS.getMsg());
        resultBO.setSettleCertStatus(SettleCertStatusEnum.ISSUING);

        // Mock业务逻辑
        when(settleCertService.settleCertApply(any(SettleCertApplyBO.class))).thenReturn(resultBO);

        // Mock锁服务
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // 执行测试
        SettleCertApplyResp actualResp = handler.handle(req);

        // 验证
        String expectedLockKey = String.format(LockKey.SETTLE_CERT_APPLY_LOCK_KEY, "channel1", "loan123");
        verify(lockService).lock(eq(expectedLockKey), any());
        verify(settleCertService, times(1)).settleCertApply(any(SettleCertApplyBO.class));
        assertEquals(ResponseEnum.SUCCESS.getCode(), actualResp.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), actualResp.getMsg());
        assertEquals(SettleCertStatusEnum.ISSUING, actualResp.getSettleCertStatus());
    }

}
