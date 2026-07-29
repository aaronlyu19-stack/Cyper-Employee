package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustNotifyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustNotifyResp;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Supplier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LimitAdjustNotifyApiHandlerImplTest {

    @Mock
    private LockService lockService;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;


    @InjectMocks
    private GuaranteeAccountAdjustNotifyApiHandlerImpl limitAdjustNotifyApiHandler;

    @Test
    void testHandle_NormalCase_ReturnsSuccessResponse() {
        // 准备测试数据
        AccountAdjustNotifyReq request = new AccountAdjustNotifyReq();
        request.setChannel("testChannel");
        request.setBizSerial("testBizSerial");

        RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO mockBO = new RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO();
        mockBO.setBizSerial("testBizSerial");

        AccountAdjustNotifyResp expectedResp = new AccountAdjustNotifyResp();
        expectedResp.setCode(200);
        expectedResp.setMsg("success");

        // Mock依赖方法行为
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // 执行被测方法
        AccountAdjustNotifyResp response = limitAdjustNotifyApiHandler.handle(request);

        // 验证结果和调用
        Assertions.assertNotNull(response);
        Assertions.assertEquals("成功", response.getMsg());

        verify(lockService).lock(anyString(), any());
    }
}
