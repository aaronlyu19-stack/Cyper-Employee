package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.*;

/**
 *
 * LendParamEnhanceService 单元测试
 *
 *
 * @author wangtaotao
 * @date 2025/12/29
 */
public class LendParamEnhanceServiceTest {

    @InjectMocks
    private LendParamEnhanceService lendParamEnhanceService;

    @Mock
    private ConfigIntegrationService configIntegrationService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TC01: 联合贷场景 - 使用外部提供的 bank 和 assetId
     */
    @Test
    public void testEnhanceBankAndAssetId_JointLoan_Success() {
        // 准备测试数据
        Indicator jointLoan = Indicator.Y;
        String channel = "YQG";
        String bank = "JOINT_BANK";
        String assetId = "JOINT_ASSET_001";

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 联合贷不应该修改参数，直接返回
        Assert.assertNull(capturedBank.get());
        Assert.assertNull(capturedAssetId.get());

        // 验证没有调用配置服务
        verify(configIntegrationService, never()).getChannelConfigBo(any());
    }

    /**
     * TC02: 联合贷场景 - bank 为空应抛出异常
     */
    @Test(expected = CjjServerException.class)
    public void testEnhanceBankAndAssetId_JointLoan_BankBlank() {
        // 准备测试数据 - bank 为空
        Indicator jointLoan = Indicator.Y;
        String channel = "YQG";
        String bank = "";
        String assetId = "JOINT_ASSET_001";

        // 执行测试 - 应抛出异常
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {});
    }

    /**
     * TC03: 联合贷场景 - assetId 为空应抛出异常
     */
    @Test(expected = CjjServerException.class)
    public void testEnhanceBankAndAssetId_JointLoan_AssetIdBlank() {
        // 准备测试数据 - assetId 为空
        Indicator jointLoan = Indicator.Y;
        String channel = "YQG";
        String bank = "JOINT_BANK";
        String assetId = "";

        // 执行测试 - 应抛出异常
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {});
    }

    /**
     * TC04: 联合贷场景 - bank 和 assetId 都为空应抛出异常
     */
    @Test(expected = CjjServerException.class)
    public void testEnhanceBankAndAssetId_JointLoan_BothBlank() {
        // 准备测试数据 - 都为空
        Indicator jointLoan = Indicator.Y;
        String channel = "YQG";
        String bank = "";
        String assetId = "";

        // 执行测试 - 应抛出异常
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {});
    }

    /**
     * TC05: 联合贷场景 - bank 为 null 应抛出异常
     */
    @Test(expected = CjjServerException.class)
    public void testEnhanceBankAndAssetId_JointLoan_BankNull() {
        // 准备测试数据 - bank 为 null
        Indicator jointLoan = Indicator.Y;
        String channel = "YQG";
        String bank = null;
        String assetId = "JOINT_ASSET_001";

        // 执行测试 - 应抛出异常
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {});
    }

    /**
     * TC06: 非联合贷场景 - 使用资方映射配置
     */
    @Test
    public void testEnhanceBankAndAssetId_NonJointLoan_UseAssetConfig() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String channel = "YQG";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_001";

        // 准备资方映射配置
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");

        Map<String, ChannelConfigBo.ChannelAssetConfig> assetConfigMap = new HashMap<>();
        ChannelConfigBo.ChannelAssetConfig assetConfig = new ChannelConfigBo.ChannelAssetConfig();
        assetConfig.setBank("MAPPED_BANK");
        assetConfig.setAssetId("MAPPED_ASSET_001");
        assetConfigMap.put(assetId, assetConfig);
        channelConfigBo.setChannelAssetConfigMap(assetConfigMap);

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 应使用映射后的配置
        Assert.assertEquals("MAPPED_BANK", capturedBank.get());
        Assert.assertEquals("MAPPED_ASSET_001", capturedAssetId.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo(channel);
    }

    /**
     * TC07: 非联合贷场景 - 使用兜底配置（assetConfigMap 为 null）
     */
    @Test
    public void testEnhanceBankAndAssetId_NonJointLoan_UseDefaultConfig_MapNull() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String channel = "YQG";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_001";

        // 准备兜底配置
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");
        channelConfigBo.setChannelAssetConfigMap(null);  // Map 为 null

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 应使用兜底配置
        Assert.assertEquals("DEFAULT_BANK", capturedBank.get());
        Assert.assertEquals("DEFAULT_ASSET", capturedAssetId.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo(channel);
    }

    /**
     * TC08: 非联合贷场景 - 使用兜底配置（assetId 不在 Map 中）
     */
    @Test
    public void testEnhanceBankAndAssetId_NonJointLoan_UseDefaultConfig_AssetNotInMap() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String channel = "YQG";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_NOT_EXIST";

        // 准备配置 - Map 中不包含此 assetId
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");

        Map<String, ChannelConfigBo.ChannelAssetConfig> assetConfigMap = new HashMap<>();
        ChannelConfigBo.ChannelAssetConfig assetConfig = new ChannelConfigBo.ChannelAssetConfig();
        assetConfig.setBank("MAPPED_BANK");
        assetConfig.setAssetId("MAPPED_ASSET_001");
        assetConfigMap.put("OTHER_ASSET", assetConfig);  // 不同的 assetId
        channelConfigBo.setChannelAssetConfigMap(assetConfigMap);

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 应使用兜底配置
        Assert.assertEquals("DEFAULT_BANK", capturedBank.get());
        Assert.assertEquals("DEFAULT_ASSET", capturedAssetId.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo(channel);
    }

    /**
     * TC09: 非联合贷场景 - 使用兜底配置（assetConfigMap 为空 Map）
     */
    @Test
    public void testEnhanceBankAndAssetId_NonJointLoan_UseDefaultConfig_EmptyMap() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String channel = "YQG";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_001";

        // 准备配置 - Map 为空
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");
        channelConfigBo.setChannelAssetConfigMap(new HashMap<>());  // 空 Map

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 应使用兜底配置
        Assert.assertEquals("DEFAULT_BANK", capturedBank.get());
        Assert.assertEquals("DEFAULT_ASSET", capturedAssetId.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo(channel);
    }

    /**
     * TC10: 非联合贷场景 - 多个资方映射配置
     */
    @Test
    public void testEnhanceBankAndAssetId_NonJointLoan_MultipleAssetConfigs() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String channel = "ZHX";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_002";

        // 准备多个资方映射配置
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");

        Map<String, ChannelConfigBo.ChannelAssetConfig> assetConfigMap = new HashMap<>();

        ChannelConfigBo.ChannelAssetConfig config1 = new ChannelConfigBo.ChannelAssetConfig();
        config1.setBank("BANK_001");
        config1.setAssetId("MAPPED_ASSET_001");
        assetConfigMap.put("ASSET_001", config1);

        ChannelConfigBo.ChannelAssetConfig config2 = new ChannelConfigBo.ChannelAssetConfig();
        config2.setBank("BANK_002");
        config2.setAssetId("MAPPED_ASSET_002");
        assetConfigMap.put("ASSET_002", config2);

        ChannelConfigBo.ChannelAssetConfig config3 = new ChannelConfigBo.ChannelAssetConfig();
        config3.setBank("BANK_003");
        config3.setAssetId("MAPPED_ASSET_003");
        assetConfigMap.put("ASSET_003", config3);

        channelConfigBo.setChannelAssetConfigMap(assetConfigMap);

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 应使用 ASSET_002 对应的配置
        Assert.assertEquals("BANK_002", capturedBank.get());
        Assert.assertEquals("MAPPED_ASSET_002", capturedAssetId.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo(channel);
    }

    /**
     * TC11: 非联合贷场景 - 验证回调函数被调用
     */
    @Test
    public void testEnhanceBankAndAssetId_NonJointLoan_ConsumerCalled() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String channel = "FQL";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_001";

        // 准备配置
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");
        channelConfigBo.setChannelAssetConfigMap(null);

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用计数器验证回调被调用
        final int[] callCount = {0};

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    callCount[0]++;
                    Assert.assertEquals("DEFAULT_BANK", b);
                    Assert.assertEquals("DEFAULT_ASSET", a);
                });

        // 验证回调被调用一次
        Assert.assertEquals(1, callCount[0]);
    }

    /**
     * TC12: jointLoan 为 null 的场景（视为非联合贷）
     */
    @Test
    public void testEnhanceBankAndAssetId_JointLoanNull() {
        // 准备测试数据 - jointLoan 为 null
        Indicator jointLoan = null;
        String channel = "YQG";
        String bank = "ORIGINAL_BANK";
        String assetId = "ASSET_001";

        // 准备配置
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setBank("DEFAULT_BANK");
        channelConfigBo.setAssetId("DEFAULT_ASSET");
        channelConfigBo.setChannelAssetConfigMap(null);

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo(channel)).thenReturn(channelConfigBo);

        // 使用 AtomicReference 捕获回调参数
        AtomicReference<String> capturedBank = new AtomicReference<>();
        AtomicReference<String> capturedAssetId = new AtomicReference<>();

        // 执行测试
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, channel, bank, assetId,
                (b, a) -> {
                    capturedBank.set(b);
                    capturedAssetId.set(a);
                });

        // 验证结果 - 应使用兜底配置
        Assert.assertEquals("DEFAULT_BANK", capturedBank.get());
        Assert.assertEquals("DEFAULT_ASSET", capturedAssetId.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo(channel);
    }

    /**
     * TC13: 不同渠道使用不同配置
     */
    @Test
    public void testEnhanceBankAndAssetId_DifferentChannels() {
        // 准备测试数据
        Indicator jointLoan = Indicator.N;
        String assetId = "ASSET_001";

        // 渠道1配置
        ChannelConfigBo config1 = new ChannelConfigBo();
        config1.setBank("BANK_YQG");
        config1.setAssetId("ASSET_YQG");

        // 渠道2配置
        ChannelConfigBo config2 = new ChannelConfigBo();
        config2.setBank("BANK_ZHX");
        config2.setAssetId("ASSET_ZHX");

        // Mock 配置服务
        when(configIntegrationService.getChannelConfigBo("YQG")).thenReturn(config1);
        when(configIntegrationService.getChannelConfigBo("ZHX")).thenReturn(config2);

        // 测试渠道1
        AtomicReference<String> bank1 = new AtomicReference<>();
        AtomicReference<String> asset1 = new AtomicReference<>();
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, "YQG", "", assetId,
                (b, a) -> {
                    bank1.set(b);
                    asset1.set(a);
                });
        Assert.assertEquals("BANK_YQG", bank1.get());
        Assert.assertEquals("ASSET_YQG", asset1.get());

        // 测试渠道2
        AtomicReference<String> bank2 = new AtomicReference<>();
        AtomicReference<String> asset2 = new AtomicReference<>();
        lendParamEnhanceService.enhanceBankAndAssetId(jointLoan, "ZHX", "", assetId,
                (b, a) -> {
                    bank2.set(b);
                    asset2.set(a);
                });
        Assert.assertEquals("BANK_ZHX", bank2.get());
        Assert.assertEquals("ASSET_ZHX", asset2.get());

        // 验证配置服务被调用
        verify(configIntegrationService, times(1)).getChannelConfigBo("YQG");
        verify(configIntegrationService, times(1)).getChannelConfigBo("ZHX");
    }
}