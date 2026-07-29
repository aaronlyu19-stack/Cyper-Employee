package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.VipBenefitCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.vipship.common.resp.CanCancelAccountVipInfoResp;
import cn.caijiajia.vipship.feignclient.VipAccountFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：会员注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class VipBenefitCheckServiceTest {

    @Mock
    private VipAccountFeignClient vipAccountFeignClient;

    @InjectMocks
    private VipBenefitCheckService vipBenefitCheckService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_VipCancelPassed() {
        // 准备测试数据
        String uid = "testUid";
        CanCancelAccountVipInfoResp vipCancelResp = new CanCancelAccountVipInfoResp();
        vipCancelResp.setCanCancelAccount(Boolean.TRUE);

        // 模拟Feign客户端行为
        when(vipAccountFeignClient.canCancelAccountVipInfo(uid)).thenReturn(vipCancelResp);

        // 执行测试
        SystemCheckResult result = vipBenefitCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.VIP_BENEFIT, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(vipAccountFeignClient, times(1)).canCancelAccountVipInfo(uid);
    }

    @Test
    void testCheckClose_VipCancelNotPassed_WithOrders() {
        // 准备测试数据
        String uid = "testUid";
        
        // 创建订单数据
        CanCancelAccountVipInfoResp.Order vipOrder = new CanCancelAccountVipInfoResp.Order();
        vipOrder.setOrderNo("VIP001");
        vipOrder.setStatus("会员");
        vipOrder.setProductClass("会员");
        
        CanCancelAccountVipInfoResp.Order benefitOrder = new CanCancelAccountVipInfoResp.Order();
        benefitOrder.setOrderNo("BEN001");
        benefitOrder.setStatus("进行中");
        benefitOrder.setProductClass("权益卡");
        
        List<CanCancelAccountVipInfoResp.Order> orders = Arrays.asList(vipOrder, benefitOrder);
        
        CanCancelAccountVipInfoResp vipCancelResp = new CanCancelAccountVipInfoResp();
        vipCancelResp.setCanCancelAccount(Boolean.FALSE);
        vipCancelResp.setOrders(orders);

        // 模拟Feign客户端行为
        when(vipAccountFeignClient.canCancelAccountVipInfo(uid)).thenReturn(vipCancelResp);

        // 执行测试
        SystemCheckResult result = vipBenefitCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.VIP_BENEFIT, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertNotNull(result.getDetail());

        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getVipOrders());
        assertEquals(2, detail.getVipOrders().size());

        // 验证会员订单
        CloseCheckDetail.VipOrder actualVipOrder = detail.getVipOrders().stream()
            .filter(order -> "VIP001".equals(order.getOrderNo()))
            .findFirst()
            .orElse(null);
        assertNotNull(actualVipOrder);
        assertEquals("会员", actualVipOrder.getProductClass());
        assertEquals("会员", actualVipOrder.getStatus());

        // 验证权益卡订单
        CloseCheckDetail.VipOrder actualBenefitOrder = detail.getVipOrders().stream()
            .filter(order -> "BEN001".equals(order.getOrderNo()))
            .findFirst()
            .orElse(null);
        assertNotNull(actualBenefitOrder);
        assertEquals("权益卡", actualBenefitOrder.getProductClass());
        assertEquals("进行中", actualBenefitOrder.getStatus());

        // 验证Feign客户端被调用
        verify(vipAccountFeignClient, times(1)).canCancelAccountVipInfo(uid);
    }

    @Test
    void testCheckClose_VipCancelNotPassed_NoOrders() {
        // 准备测试数据
        String uid = "testUid";
        
        CanCancelAccountVipInfoResp vipCancelResp = new CanCancelAccountVipInfoResp();
        vipCancelResp.setCanCancelAccount(Boolean.FALSE);
        vipCancelResp.setOrders(new ArrayList<>()); // 没有订单数据

        // 模拟Feign客户端行为
        when(vipAccountFeignClient.canCancelAccountVipInfo(uid)).thenReturn(vipCancelResp);

        // 执行测试
        SystemCheckResult result = vipBenefitCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.VIP_BENEFIT, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertNotNull(result.getDetail());

        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getVipOrders());
        assertTrue(detail.getVipOrders().isEmpty());

        // 验证Feign客户端被调用
        verify(vipAccountFeignClient, times(1)).canCancelAccountVipInfo(uid);
    }

    @Test
    void testCheckClose_NullResponseFromFeignClient() {
        // 准备测试数据
        String uid = "testUid";

        // 模拟Feign客户端返回null
        when(vipAccountFeignClient.canCancelAccountVipInfo(uid)).thenReturn(null);

        // 执行测试
        SystemCheckResult result = vipBenefitCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.VIP_BENEFIT, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(vipAccountFeignClient, times(1)).canCancelAccountVipInfo(uid);
    }

    @Test
    void testCheckClose_FeignClientException() {
        // 准备测试数据
        String uid = "testUid";
        RuntimeException exception = new RuntimeException("Feign client error");

        // 模拟Feign客户端抛出异常
        when(vipAccountFeignClient.canCancelAccountVipInfo(uid)).thenThrow(exception);

        // 执行测试
        SystemCheckResult result = vipBenefitCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.VIP_BENEFIT, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertEquals(exception, result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(vipAccountFeignClient, times(1)).canCancelAccountVipInfo(uid);
    }

    @Test
    void testGetSystemType() {
        // 执行测试
        InternalCheckSystemEnum systemType = vipBenefitCheckService.getSystemType();

        // 验证结果
        assertEquals(InternalCheckSystemEnum.VIP_BENEFIT, systemType);
    }
}
