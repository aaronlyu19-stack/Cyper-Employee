package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.ultra.impl.UltraOrderFixService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;

public class UltraOrderAppControllerTest extends BaseMockTest {

    @InjectMocks
    private UltraOrderAppController controller;
    @Mock
    private UltraOrderFixService ultraOrderFixService;

    @Test
    public void testUltraOrderResetStatus() {
        UltraOrderResetStatusReq request = UltraOrderResetStatusReq.builder()
                .bizSerial("bizSerial")
                .bank("bank")
                .stageOrderNo("orderNo")
                .newStageOrderNo("1111")
                .uid("uid")
                .build();

        UltraOrderResetStatusResp response = UltraOrderResetStatusResp.builder().build();
        when(ultraOrderFixService.resetStatus(request, null, null)).thenReturn(response);

        UltraOrderResetStatusResp statusResp = controller.ultraOrderResetStatus(request);
        Assert.assertEquals(response, statusResp);

        //todo
        try {
            response = controller.ultraOrderResetStatus(null);
        } catch (Exception e) {
        }
    }
}