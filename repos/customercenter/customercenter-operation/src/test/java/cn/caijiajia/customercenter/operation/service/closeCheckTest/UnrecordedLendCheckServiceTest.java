package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.UnrecordedLendCheckService;
import cn.caijiajia.lendengine.common.resp.OrderStatusCheckResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：未入账订单注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class UnrecordedLendCheckServiceTest {

    @InjectMocks
    private UnrecordedLendCheckService unrecordedLendCheckService;

    @Mock
    private LendViewFeignClient lendViewFeignClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_Pass() {
        // Given
        String uid = "testUid";
        OrderStatusCheckResp resp = OrderStatusCheckResp.builder()
                .canClose(true)
                .build();

        when(lendViewFeignClient.closeOrderStatusCheck(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = unrecordedLendCheckService.checkClose(uid);

        // Then
        assertTrue(result.isPassed());
        assertEquals(InternalCheckSystemEnum.UNRECORDED_LEND, result.getSystemType());
        assertNull(result.getDetail());
        assertNull(result.getError());
        verify(lendViewFeignClient, times(1)).closeOrderStatusCheck(uid);
    }

    @Test
    void testCheckClose_NotPass() {
        // Given
        String uid = "testUid";
        OrderStatusCheckResp.OrderInfo orderInfo = new OrderStatusCheckResp.OrderInfo();
        orderInfo.setOrderNo("order123");
        orderInfo.setAssetId("asset456");
        orderInfo.setLendAmount(1000L);
        orderInfo.setRefuseReason("未终态");

        List<OrderStatusCheckResp.OrderInfo> unfinishedOrders = Arrays.asList(orderInfo);
        
        OrderStatusCheckResp resp = OrderStatusCheckResp.builder()
                .canClose(false)
                .unfinishedOrders(unfinishedOrders)
                .build();

        when(lendViewFeignClient.closeOrderStatusCheck(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = unrecordedLendCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNotNull(result.getDetail());
        assertNull(result.getError());
        assertEquals(InternalCheckSystemEnum.UNRECORDED_LEND, result.getSystemType());
        verify(lendViewFeignClient, times(1)).closeOrderStatusCheck(uid);
    }

    @Test
    void testCheckClose_Exception() {
        // Given
        String uid = "testUid";
        when(lendViewFeignClient.closeOrderStatusCheck(uid)).thenThrow(new RuntimeException("Feign Exception"));

        // When
        SystemCheckResult result = unrecordedLendCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNull(result.getDetail());
        assertNotNull(result.getError());
        assertEquals(InternalCheckSystemEnum.UNRECORDED_LEND, result.getSystemType());
        verify(lendViewFeignClient, times(1)).closeOrderStatusCheck(uid);
    }

    @Test
    void testGetSystemType() {
        // When
        InternalCheckSystemEnum systemType = unrecordedLendCheckService.getSystemType();

        // Then
        assertEquals(InternalCheckSystemEnum.UNRECORDED_LEND, systemType);
    }
}
