package cn.caijiajia.lendengine.controller;

import cn.caijiajia.auditcore.common.req.AuditReq;
import cn.caijiajia.auditcore.common.resp.AuditResp;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.client.delegator.AntiFraudFeignClientDelegator;
import cn.caijiajia.lendengine.common.req.LendStrategyReq;
import cn.caijiajia.lendengine.common.resp.LendStrategyResp;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * FunctionController.getLendTradeStrategy() 单元测试
 * 验证 assetType 字段注入逻辑（REQ-34642 需求1）
 * bnk_nam 字段为空时默认重资产（HEAVY）
 *
 * @author fuxiaofei
 * @Date 2026/04/24
 */
public class FunctionControllerGetLendTradeStrategyTest extends BaseMockTest {

    @InjectMocks
    private FunctionController functionController;

    @Mock
    private AntiFraudFeignClientDelegator antiFraudFeignClientDelegator;

    @Mock
    private FundConfigUtilService fundConfigUtilService;

    /**
     * 场景：extMap 包含 bnk_nam 且为轻资产 → assetType 应注入 "LIGHT"
     */
    @Test
    public void testGetLendTradeStrategy_BnkNamPresent_LightAsset_InjectsLIGHT() {
        // Arrange
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("bnk_nam", "TCQZC");

        LendStrategyReq req = new LendStrategyReq();
        req.setUid("test-uid");
        req.setBizSerial("test-serial");
        req.setScene("TRADE");
        req.setExtMap(extMap);

        when(fundConfigUtilService.isLightAssetBank("TCQZC")).thenReturn(true);
        when(antiFraudFeignClientDelegator.antiFraudTrade(any(AuditReq.class))).thenReturn(null);

        // Act
        functionController.getLendTradeStrategy(req);

        // Assert
        ArgumentCaptor<AuditReq> captor = ArgumentCaptor.forClass(AuditReq.class);
        verify(antiFraudFeignClientDelegator).antiFraudTrade(captor.capture());

        Map<String, Object> facts = captor.getValue().getFacts();
        assertNotNull(facts);
        assertEquals("LIGHT", facts.get("assetType"));
    }

    /**
     * 场景：extMap 包含 bnk_nam 且为重资产 → assetType 应注入 "HEAVY"
     */
    @Test
    public void testGetLendTradeStrategy_BnkNamPresent_HeavyAsset_InjectsHEAVY() {
        // Arrange
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("bnk_nam", "ABCBANK");

        LendStrategyReq req = new LendStrategyReq();
        req.setUid("test-uid");
        req.setBizSerial("test-serial");
        req.setScene("TRADE");
        req.setExtMap(extMap);

        when(fundConfigUtilService.isLightAssetBank("ABCBANK")).thenReturn(false);
        when(antiFraudFeignClientDelegator.antiFraudTrade(any(AuditReq.class))).thenReturn(null);

        // Act
        functionController.getLendTradeStrategy(req);

        // Assert
        ArgumentCaptor<AuditReq> captor = ArgumentCaptor.forClass(AuditReq.class);
        verify(antiFraudFeignClientDelegator).antiFraudTrade(captor.capture());

        Map<String, Object> facts = captor.getValue().getFacts();
        assertNotNull(facts);
        assertEquals("HEAVY", facts.get("assetType"));
    }

    /**
     * 场景：extMap 中没有 bnk_nam 字段 → bnk_nam 为空，默认注入 "HEAVY"
     */
    @Test
    public void testGetLendTradeStrategy_NoBnkNamInExtMap_InjectsHEAVY() {
        // Arrange
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("otherKey", "someValue");

        LendStrategyReq req = new LendStrategyReq();
        req.setUid("test-uid");
        req.setBizSerial("test-serial");
        req.setScene("TRADE");
        req.setExtMap(extMap);

        when(antiFraudFeignClientDelegator.antiFraudTrade(any(AuditReq.class))).thenReturn(null);

        // Act
        functionController.getLendTradeStrategy(req);

        // Assert
        ArgumentCaptor<AuditReq> captor = ArgumentCaptor.forClass(AuditReq.class);
        verify(antiFraudFeignClientDelegator).antiFraudTrade(captor.capture());

        Map<String, Object> facts = captor.getValue().getFacts();
        assertEquals("HEAVY", facts.get("assetType"));
        verify(fundConfigUtilService, never()).isLightAssetBank(any());
    }

    /**
     * 场景：extMap 中 bnk_nam 为空字符串 → 默认注入 "HEAVY"
     */
    @Test
    public void testGetLendTradeStrategy_BnkNamBlank_InjectsHEAVY() {
        // Arrange
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("bnk_nam", "  ");

        LendStrategyReq req = new LendStrategyReq();
        req.setUid("test-uid");
        req.setBizSerial("test-serial");
        req.setScene("TRADE");
        req.setExtMap(extMap);

        when(antiFraudFeignClientDelegator.antiFraudTrade(any(AuditReq.class))).thenReturn(null);

        // Act
        functionController.getLendTradeStrategy(req);

        // Assert
        ArgumentCaptor<AuditReq> captor = ArgumentCaptor.forClass(AuditReq.class);
        verify(antiFraudFeignClientDelegator).antiFraudTrade(captor.capture());

        Map<String, Object> facts = captor.getValue().getFacts();
        assertEquals("HEAVY", facts.get("assetType"));
        verify(fundConfigUtilService, never()).isLightAssetBank(any());
    }

    /**
     * 场景：调用方已设置 assetType → 保留原值，不覆盖
     */
    @Test
    public void testGetLendTradeStrategy_AssetTypeAlreadySet_Preserved() {
        // Arrange
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("bnk_nam", "TCQZC");
        extMap.put("assetType", "CUSTOM");

        LendStrategyReq req = new LendStrategyReq();
        req.setUid("test-uid");
        req.setBizSerial("test-serial");
        req.setScene("TRADE");
        req.setExtMap(extMap);

        when(antiFraudFeignClientDelegator.antiFraudTrade(any(AuditReq.class))).thenReturn(null);

        // Act
        functionController.getLendTradeStrategy(req);

        // Assert
        ArgumentCaptor<AuditReq> captor = ArgumentCaptor.forClass(AuditReq.class);
        verify(antiFraudFeignClientDelegator).antiFraudTrade(captor.capture());

        Map<String, Object> facts = captor.getValue().getFacts();
        assertEquals("CUSTOM", facts.get("assetType"));
        verify(fundConfigUtilService, never()).isLightAssetBank(any());
    }

    /**
     * 场景：extMap 为 null → 创建新 Map，bnk_nam 为空，默认注入 "HEAVY"，不抛异常
     */
    @Test
    public void testGetLendTradeStrategy_ExtMapNull_InjectsHEAVY() {
        // Arrange
        LendStrategyReq req = new LendStrategyReq();
        req.setUid("test-uid");
        req.setBizSerial("test-serial");
        req.setScene("TRADE");
        req.setExtMap(null);

        when(antiFraudFeignClientDelegator.antiFraudTrade(any(AuditReq.class))).thenReturn(null);

        // Act
        functionController.getLendTradeStrategy(req);

        // Assert
        ArgumentCaptor<AuditReq> captor = ArgumentCaptor.forClass(AuditReq.class);
        verify(antiFraudFeignClientDelegator).antiFraudTrade(captor.capture());

        Map<String, Object> facts = captor.getValue().getFacts();
        assertNotNull("facts should not be null even when extMap is null", facts);
        assertEquals("HEAVY", facts.get("assetType"));
        verify(fundConfigUtilService, never()).isLightAssetBank(any());
    }
}
