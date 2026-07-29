package cn.caijiajia.customercenter.operation.service.closecheck;

import base.BaseMockTest;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.vipship.common.resp.VipCheckStatusInfoResp;
import cn.caijiajia.vipship.feignclient.VipAccountFeignClient;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

/**
 * 功能描述：会员服务校验
 *
 * @author 刘豪
 * @date 2024/5/29 15:58
 **/

public class VipCheckServiceTest extends BaseMockTest {

    @InjectMocks
    private VipCheckService vipCheckService;

    @Mock
    private VipAccountFeignClient vipAccountFeignClient;


    @Test
    public void testCheckClose_ClosableAndNeedConfirm() {
        String uid = "123456";
        VipCheckStatusInfoResp closableInfoResp = new VipCheckStatusInfoResp(true, true, "确认信息");
        when(vipAccountFeignClient.getCheckVipInfo(uid)).thenReturn(closableInfoResp);

        CustomerCloseAuditReport result = vipCheckService.checkClose(uid);

        assertEquals(CloseCheckTypeEnum.VIP.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.VIP.getDesc(), result.getStepName());
        assertEquals(uid, result.getCustomerUid());
        assertEquals(result.getAuditFlag(), false);
        assertEquals(result.getSkipAuditFlag(), true);
        assertEquals("需用户确认“是否注销会员”", result.getAuditReason());
    }

    /**
     * 请求VIP出错
     */
    @Test
    public void testCheckClose_throwError() {
        String uid = "123456";
        VipCheckStatusInfoResp closableInfoResp = new VipCheckStatusInfoResp(true, true, "确认信息");
        when(vipAccountFeignClient.getCheckVipInfo(uid)).thenThrow(new CjjServerException(500, "xx"));

        CustomerCloseAuditReport result = vipCheckService.checkClose(uid);

        assertEquals(CloseCheckTypeEnum.VIP.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.VIP.getDesc(), result.getStepName());
        assertEquals(uid, result.getCustomerUid());
        assertEquals(result.getAuditFlag(), false);
        assertEquals(result.getSkipAuditFlag(), true);
        assertEquals("会员系统查询查询注销是否需要确认 - 请求失败", result.getAuditReason());
    }

    /**
     * 请求CLOSE=true, confirm =false
     */
    @Test
    public void testCheckClose_colse_true_confirm_false() {
        String uid = "123456";
        VipCheckStatusInfoResp closableInfoResp = new VipCheckStatusInfoResp(true, false, "确认信息");
        when(vipAccountFeignClient.getCheckVipInfo(uid)).thenReturn(closableInfoResp);

        CustomerCloseAuditReport result = vipCheckService.checkClose(uid);

        assertEquals(CloseCheckTypeEnum.VIP.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.VIP.getDesc(), result.getStepName());
        assertEquals(uid, result.getCustomerUid());
        assertEquals(result.getAuditFlag(), true);
        assertNull(result.getSkipAuditFlag());
        assertEquals(VipCheckService.NO_NEED, result.getAuditReason());
    }

    /**
     * 请求CLOSE=false, confirm =false
     */
    @Test
    public void testCheckClose_colse_false_confirm_false() {
        String uid = "123456";
        VipCheckStatusInfoResp closableInfoResp = new VipCheckStatusInfoResp(false, false, "确认信息");
        when(vipAccountFeignClient.getCheckVipInfo(uid)).thenReturn(closableInfoResp);

        CustomerCloseAuditReport result = vipCheckService.checkClose(uid);

        assertEquals(CloseCheckTypeEnum.VIP.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.VIP.getDesc(), result.getStepName());
        assertEquals(uid, result.getCustomerUid());
        assertEquals(result.getAuditFlag(), false);
        assertEquals(result.getSkipAuditFlag(), true);
        assertEquals("确认信息", result.getAuditReason());
    }
}
