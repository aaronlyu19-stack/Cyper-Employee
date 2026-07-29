package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.LightLoanCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.fundwall.common.resp.fundcore.CheckLightAssetUserCanDeregisterResp;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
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
 * 功能描述：轻资产注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class LightLoanCheckServiceTest {

    @InjectMocks
    private LightLoanCheckService lightLoanCheckService;

    @Mock
    private FundWallFeignClient fundWallFeignClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_Pass() {
        // Given
        String uid = "testUid";
        CheckLightAssetUserCanDeregisterResp resp = new CheckLightAssetUserCanDeregisterResp();
        resp.setCanDeregister(true);

        when(fundWallFeignClient.checkLightAssetUserCanDeregister(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = lightLoanCheckService.checkClose(uid);

        // Then
        assertTrue(result.isPassed());
        assertEquals(InternalCheckSystemEnum.LIGHT_LOAN, result.getSystemType());
        assertNull(result.getDetail());
        assertNull(result.getError());
        verify(fundWallFeignClient, times(1)).checkLightAssetUserCanDeregister(uid);
    }

    @Test
    void testCheckClose_NotPass() {
        // Given
        String uid = "testUid";
        CheckLightAssetUserCanDeregisterResp resp = new CheckLightAssetUserCanDeregisterResp();
        resp.setCanDeregister(false);

        CheckLightAssetUserCanDeregisterResp.BlockingStageOrder blockingOrder = new CheckLightAssetUserCanDeregisterResp.BlockingStageOrder();
        blockingOrder.setStageOrderNo("order123");
        blockingOrder.setAssetId("asset456");
        blockingOrder.setRemainAmount(1000);

        List<CheckLightAssetUserCanDeregisterResp.BlockingStageOrder> blockingStageOrders = Arrays.asList(blockingOrder);
        resp.setBlockingStageOrders(blockingStageOrders);
        
        // 异常资方列表
        List<String> exceptionFunds = Arrays.asList("fund1", "fund2");
        resp.setExceptionFunds(exceptionFunds);

        when(fundWallFeignClient.checkLightAssetUserCanDeregister(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = lightLoanCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNotNull(result.getDetail());
        assertNull(result.getError());
        assertEquals(InternalCheckSystemEnum.LIGHT_LOAN, result.getSystemType());
        
        // 验证详情内容
        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getLoanOrders());
        assertEquals(1, detail.getLoanOrders().size());
        assertEquals("order123", detail.getLoanOrders().get(0).getOrderNo());
        assertEquals("asset456", detail.getLoanOrders().get(0).getAssetId());
        assertEquals(Long.valueOf(1000), detail.getLoanOrders().get(0).getPendingAmount());
        
        verify(fundWallFeignClient, times(1)).checkLightAssetUserCanDeregister(uid);
    }

    @Test
    void testCheckClose_Exception() {
        // Given
        String uid = "testUid";
        when(fundWallFeignClient.checkLightAssetUserCanDeregister(uid)).thenThrow(new RuntimeException("Feign Exception"));

        // When
        SystemCheckResult result = lightLoanCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNull(result.getDetail());
        assertNotNull(result.getError());
        assertEquals(InternalCheckSystemEnum.LIGHT_LOAN, result.getSystemType());
        verify(fundWallFeignClient, times(1)).checkLightAssetUserCanDeregister(uid);
    }

    @Test
    void testGetSystemType() {
        // When
        InternalCheckSystemEnum systemType = lightLoanCheckService.getSystemType();

        // Then
        assertEquals(InternalCheckSystemEnum.LIGHT_LOAN, systemType);
    }
    
    @Test
    void testCheckClose_NotPass_WithEmptyExceptionFunds() {
        // Given
        String uid = "testUid";
        CheckLightAssetUserCanDeregisterResp resp = new CheckLightAssetUserCanDeregisterResp();
        resp.setCanDeregister(false);
        resp.setBlockingStageOrders(Arrays.asList());
        resp.setExceptionFunds(Arrays.asList()); // 空的异常资方列表

        when(fundWallFeignClient.checkLightAssetUserCanDeregister(uid)).thenReturn(resp);

        // When
        SystemCheckResult result = lightLoanCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertEquals(InternalCheckSystemEnum.LIGHT_LOAN, result.getSystemType());
        verify(fundWallFeignClient, times(1)).checkLightAssetUserCanDeregister(uid);
    }
}
