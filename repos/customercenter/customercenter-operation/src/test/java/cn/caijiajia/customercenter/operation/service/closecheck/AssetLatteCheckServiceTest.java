package cn.caijiajia.customercenter.operation.service.closecheck;

import base.BaseMockTest;
import cn.caijiajia.account.common.resp.assets.AssetsPositionResp;
import cn.caijiajia.account.feignclient.AccountFeignClient;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 功能描述：拿铁资产注销关闭单测
 *
 * @author 刘豪
 * @date 2024/5/28 10:30
 */
public class AssetLatteCheckServiceTest extends BaseMockTest {

    @InjectMocks
    private AssetLatteCheckService assetLatteCheckService;

    @Mock
    private AccountFeignClient accountFeignClient;

    @Mock
    private CustomerCenterOperationConfigs configs;

    /**
     * 无需校验，直接返回
     */
    @Test
    public void testCheckClose_NoCheckRequired() {
        // Arrange
        String uid = "testUid";
        Map<String, Integer> toggleMaps = new HashMap<>();
        toggleMaps.put("user:close:latte:asset:check", 1);
        //when(configs.getToggleMapping()).thenReturn(toggleMaps);
        // Act
        CustomerCloseAuditReport report = assetLatteCheckService.checkClose(uid);
        // Assert
        assertNotNull(report);
        assertEquals(CloseCheckTypeEnum.LATTE.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.LATTE.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertTrue(report.getAuditFlag());
        assertEquals("无须检查", report.getAuditReason());
    }

    /**
     * 请求accountFeignClient失败
     */
    @Test
    public void testCheckClose_accountFeignClient_failed() {
        // Arrange
        String uid = "testUid";
        Map<String, Integer> toggleMaps = new HashMap<>();
        toggleMaps.put("user:close:latte:asset:check", 1);
        when(configs.getToggleMapping()).thenReturn(toggleMaps);
        when(accountFeignClient.assetsPosition(uid)).thenThrow(RuntimeException.class);
        // Act
        CustomerCloseAuditReport report = assetLatteCheckService.checkClose(uid);
        // Assert
        assertNotNull(report);
        assertEquals(CloseCheckTypeEnum.LATTE.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.LATTE.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertFalse(report.getAuditFlag());
        assertEquals("拿铁是否有资产 - 请求失败", report.getAuditReason());
    }


    /**
     * 请求accountFeignClient成功position返回0
     */
    @Test
    public void testCheckClose_accountFeignClient_success_position_0() {
        // Arrange
        String uid = "testUid";
        Map<String, Integer> toggleMaps = new HashMap<>();
        toggleMaps.put("user:close:latte:asset:check", 1);
        when(configs.getToggleMapping()).thenReturn(toggleMaps);


        AssetsPositionResp assetsPositionResp = AssetsPositionResp.builder().position("0").build();
        when(accountFeignClient.assetsPosition(uid)).thenReturn(assetsPositionResp);
        // Act
        CustomerCloseAuditReport report = assetLatteCheckService.checkClose(uid);
        // Assert
        assertNotNull(report);
        assertEquals(CloseCheckTypeEnum.LATTE.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.LATTE.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertEquals(report.getAuditFlag(), true);
        assertEquals("无持仓(0): 无资产&无用户设备信息", report.getAuditReason());
    }

    /**
     * 请求accountFeignClient成功position返回1
     */
    @Test
    public void testCheckClose_accountFeignClient_success_position_1() {
        // Arrange
        String uid = "testUid";
        Map<String, Integer> toggleMaps = new HashMap<>();
        toggleMaps.put("user:close:latte:asset:check", 1);
        when(configs.getToggleMapping()).thenReturn(toggleMaps);


        AssetsPositionResp assetsPositionResp = AssetsPositionResp.builder().position("1").build();
        when(accountFeignClient.assetsPosition(uid)).thenReturn(assetsPositionResp);
        // Act
        CustomerCloseAuditReport report = assetLatteCheckService.checkClose(uid);
        // Assert
        assertNotNull(report);
        assertEquals(CloseCheckTypeEnum.LATTE.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.LATTE.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertEquals(report.getAuditFlag(), false);
        assertEquals("持仓(1): 有资产", report.getAuditReason());
    }

    /**
     * 请求accountFeignClient成功position返回2
     */
    @Test
    public void testCheckClose_accountFeignClient_success_position_2() {
        // Arrange
        String uid = "testUid";
        Map<String, Integer> toggleMaps = new HashMap<>();
        toggleMaps.put("user:close:latte:asset:check", 1);
        when(configs.getToggleMapping()).thenReturn(toggleMaps);


        AssetsPositionResp assetsPositionResp = AssetsPositionResp.builder().position("2").build();
        when(accountFeignClient.assetsPosition(uid)).thenReturn(assetsPositionResp);
        // Act
        CustomerCloseAuditReport report = assetLatteCheckService.checkClose(uid);
        // Assert
        assertNotNull(report);
        assertEquals(CloseCheckTypeEnum.LATTE.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.LATTE.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertEquals(report.getAuditFlag(), true);
        assertEquals("不明确(2): 无资产&查到用户设备信息", report.getAuditReason());
    }

    /**
     * 请求accountFeignClient成功position返回1
     */
    @Test
    public void testCheckClose_accountFeignClient_success_position_other() {
        // Arrange
        String uid = "testUid";
        Map<String, Integer> toggleMaps = new HashMap<>();
        toggleMaps.put("user:close:latte:asset:check", 1);
        when(configs.getToggleMapping()).thenReturn(toggleMaps);
        String position = "111";


        AssetsPositionResp assetsPositionResp = AssetsPositionResp.builder().position(position).build();
        when(accountFeignClient.assetsPosition(uid)).thenReturn(assetsPositionResp);
        // Act
        CustomerCloseAuditReport report = assetLatteCheckService.checkClose(uid);
        // Assert
        assertNotNull(report);
        assertEquals(CloseCheckTypeEnum.LATTE.name(), report.getStepType());
        assertEquals(CloseCheckTypeEnum.LATTE.getDesc(), report.getStepName());
        assertEquals(uid, report.getCustomerUid());
        assertEquals(report.getAuditFlag(), false);
        assertEquals(String.format("未知的持仓(position) - %s", position), report.getAuditReason());
    }


}