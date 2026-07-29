package cn.caijiajia.channelcore.components.servcice.lend;

import cn.caijiajia.channelcore.components.config.Configs;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.UserLendInfoBO;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendCheckService;
import cn.caijiajia.channelcore.components.service.lend.LendParamEnhanceService;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyRepo;
import cn.caijiajia.channelcore.components.common.LogMonitorService;
import cn.caijiajia.channelcore.components.constants.LogMonitorKey;
import cn.caijiajia.framework.exceptions.CjjException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LendCheckServiceTest  {
    @InjectMocks
    private LendCheckService lendCheckService;
    @InjectMocks
    private LendParamEnhanceService lendParamEnhanceService;
    @Mock
    private LendOrderRepo lendOrderRepo;
    @Mock
    private UserApplyRepo userApplyRepo;
    @Mock
    private ConfigIntegrationService configIntegrationService;
    @Mock
    private Configs configs;
    @Mock
    private LogMonitorService logMonitorService;
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        lendCheckService.setLendParamEnhanceService(lendParamEnhanceService);
    }

    @Test
    public void testRepeatSubmit_throwsException() {
        LendApplyInfoBo applyInfo = new LendApplyInfoBo();
        applyInfo.setLendSerial("serial123");
        //重复的记录
        when(lendOrderRepo.findProcessingOrderListBySerial("serial123", LendSubmitStatusEnum.getHandlingStatus()))
                .thenReturn(new LendOrder());
        CjjException exception = assertThrows(CjjException.class, () -> {
            lendCheckService.checkApply(applyInfo);
        });

        assertTrue(exception.getCode() == ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getInnerCode());
    }

    @Test
    public void testNoCreditRecord_throwsException() {
        LendApplyInfoBo applyInfo = new LendApplyInfoBo();
        applyInfo.setLendSerial("serial123");
        applyInfo.setChannel("channelA");
        applyInfo.setUid("uid123");

        when(lendOrderRepo.findProcessingOrderListBySerial(anyString(), anyList())).thenReturn(null);
        //用户信息不存在
        when(userApplyRepo.findByUidAndChannel("channelA", "uid123")).thenReturn(null);

        CjjException exception = assertThrows(CjjException.class, () -> {
            lendCheckService.checkApply(applyInfo);
        });
        assertTrue(exception.getCode() == ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getInnerCode());
    }

    @Test
    public void testBothBankAndAssetIdEmpty_useConfigValue() {
        // Mock config data
        ChannelConfigBo mockConfig = new ChannelConfigBo();
        mockConfig.setBank("defaultBank");
        mockConfig.setAssetId("defaultAsset");
        when(configIntegrationService.getChannelConfigBo("channelA")).thenReturn(mockConfig);

        LendApplyInfoBo applyInfo = new LendApplyInfoBo();
        applyInfo.setLendSerial("serial123");
        applyInfo.setChannel("channelA");
        applyInfo.setUid("uid123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        applyInfo.setUserLendInfo(userLendInfo);

        //前面的争
        when(lendOrderRepo.findProcessingOrderListBySerial(anyString(), anyList())).thenReturn(null);
        when(userApplyRepo.findByUidAndChannel("channelA", "uid123")).thenReturn(new UserApply());

        lendCheckService.checkApply(applyInfo);

        assertEquals("defaultBank", userLendInfo.getAssetBank());
        assertEquals("defaultAsset", userLendInfo.getAssetId());
    }

    @Test
    public void testOneOfBankOrAssetIdEmpty_throwsException() {
        LendApplyInfoBo applyInfo = new LendApplyInfoBo();
        applyInfo.setLendSerial("serial123");
        applyInfo.setChannel("channelA");
        applyInfo.setUid("uid123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetBank("bank123");
        userLendInfo.setAssetId(null); // assetId 为空
        applyInfo.setUserLendInfo(userLendInfo);

        when(lendOrderRepo.findProcessingOrderListBySerial(anyString(), anyList())).thenReturn(null);
        when(userApplyRepo.findByUidAndChannel("channelA", "uid123")).thenReturn(new UserApply());

        CjjException exception = assertThrows(CjjException.class, () -> {
            lendCheckService.checkApply(applyInfo);
        });

        assertTrue(exception.getMessage().contains("bank和assetId部分为空"));
    }

    @Test
    public void testExternalSpecified_bankAndAssetIdProvided_notUseConfig() {
        LendApplyInfoBo applyInfo = new LendApplyInfoBo();
        applyInfo.setLendSerial("serial123");
        applyInfo.setChannel("channelA");
        applyInfo.setUid("uid123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetBank("externalBank");
        userLendInfo.setAssetId("externalAsset");
        applyInfo.setUserLendInfo(userLendInfo);

        when(lendOrderRepo.findProcessingOrderListBySerial(anyString(), anyList())).thenReturn(null);
        when(userApplyRepo.findByUidAndChannel("channelA", "uid123")).thenReturn(new UserApply());

        lendCheckService.checkApply(applyInfo);

        assertEquals("externalBank", userLendInfo.getAssetBank());
        assertEquals("externalAsset", userLendInfo.getAssetId());
    }

    // --- 外部综合费率校验测试 ---

    private LendApplyInfoBo buildApplyInfoWithRate(BigDecimal rate) {
        LendApplyInfoBo applyInfo = new LendApplyInfoBo();
        applyInfo.setLendSerial("serial123");
        applyInfo.setChannel("channelA");
        applyInfo.setUid("uid123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetBank("bank");
        userLendInfo.setAssetId("asset");
        userLendInfo.setExternalComprehensiveRate(rate);
        applyInfo.setUserLendInfo(userLendInfo);

        when(lendOrderRepo.findProcessingOrderListBySerial(anyString(), anyList())).thenReturn(null);
        when(userApplyRepo.findByUidAndChannel("channelA", "uid123")).thenReturn(new UserApply());
        when(configs.getExternalComprehensiveRateLimit()).thenReturn(new BigDecimal("23.99"));

        return applyInfo;
    }

    @Test
    public void testCheckExternalComprehensiveRate_Null_ShouldPass() {
        LendApplyInfoBo applyInfo = buildApplyInfoWithRate(null);

        assertDoesNotThrow(() -> lendCheckService.checkApply(applyInfo));
        verify(logMonitorService, never()).logMonitor(any(LogMonitorKey.class), anyString());
    }

    @Test
    public void testCheckExternalComprehensiveRate_BelowLimit_ShouldPass() {
        LendApplyInfoBo applyInfo = buildApplyInfoWithRate(new BigDecimal("20.00"));

        assertDoesNotThrow(() -> lendCheckService.checkApply(applyInfo));
        verify(logMonitorService, never()).logMonitor(any(LogMonitorKey.class), anyString());
    }

    @Test
    public void testCheckExternalComprehensiveRate_EqualLimit_ShouldPass() {
        LendApplyInfoBo applyInfo = buildApplyInfoWithRate(new BigDecimal("23.99"));

        assertDoesNotThrow(() -> lendCheckService.checkApply(applyInfo));
        verify(logMonitorService, never()).logMonitor(any(LogMonitorKey.class), anyString());
    }

    @Test
    public void testCheckExternalComprehensiveRate_ExceedLimit_ShouldThrow() {
        LendApplyInfoBo applyInfo = buildApplyInfoWithRate(new BigDecimal("24.00"));

        CjjException exception = assertThrows(CjjException.class, () -> {
            lendCheckService.checkApply(applyInfo);
        });
        assertTrue(exception.getCode() == ChannelBusinessErrorEnum.EXTERNAL_COMPREHENSIVE_RATE_EXCEED.getInnerCode());
    }

    @Test
    public void testCheckExternalComprehensiveRate_ExceedLimit_ShouldLogMonitor() {
        LendApplyInfoBo applyInfo = buildApplyInfoWithRate(new BigDecimal("25.50"));

        assertThrows(CjjException.class, () -> {
            lendCheckService.checkApply(applyInfo);
        });
        verify(logMonitorService).logMonitor(
                eq(LogMonitorKey.EXTERNAL_COMPREHENSIVE_RATE_EXCEED),
                contains("外部综合费率超限"));
    }
}
