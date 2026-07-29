package cn.caijiajia.lendengine.service.impl.function;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.configuration.Configs;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * LendFunctionService 单元测试
 *
 * @author Generated
 */
public class LendFunctionServiceTest extends BaseMockTest {

    @InjectMocks
    private LendFunctionService lendFunctionService;

    @Mock
    private Configs configs;

    private static final String TEST_UID = "test_uid_12345";
    private static final String TEST_BANK = "ICBC";
    private static final String TEST_ASSET_ID = "ASSET_001";
    private static final BigDecimal DEFAULT_FEE_RATE = new BigDecimal("0.2399");
    private static final BigDecimal MAX_FEE_RATE = new BigDecimal("0.3599");

    @Before
    public void setUp() {
        // 清理ThreadLocal,避免测试间相互影响
        ParameterThreadLocal.clear();
    }

    @After
    public void tearDown() {
        // 清理ThreadLocal
        ParameterThreadLocal.clear();
    }

    /**
     * 测试场景1: 配置为空或null,返回默认利率
     *
     * 测试条件:
     * - twentyFourFeeRateConf = null
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_ConfigNull_ReturnDefault() {
        // Arrange
        when(configs.getTwentyFourFeeRateConf()).thenReturn(null);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("配置为null时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景2: 配置为空Map,返回默认利率
     *
     * 测试条件:
     * - twentyFourFeeRateConf = {}
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_ConfigEmpty_ReturnDefault() {
        // Arrange
        Map<String, String> emptyConfig = new HashMap<>();
        when(configs.getTwentyFourFeeRateConf()).thenReturn(emptyConfig);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("配置为空Map时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景3: 根据资金包获取利率(优先级最高)
     *
     * 测试条件:
     * - assetId = "ASSET_001"
     * - config包含 ASSET_001 → 0.1800
     * - config也包含 bank 和 default
     *
     * 预期结果:
     * - 返回资金包对应的利率 0.1800
     */
    @Test
    public void testGetTwentyFourFeeRate_ByAssetId_Success() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0.1800");
        config.put(TEST_BANK, "0.2000");
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("应优先使用资金包配置的利率", new BigDecimal("0.1800"), result);
    }

    /**
     * 测试场景4: assetId为空,根据资方获取利率
     *
     * 测试条件:
     * - assetId = null
     * - bank = "ICBC"
     * - config包含 ICBC → 0.2000
     *
     * 预期结果:
     * - 返回资方对应的利率 0.2000
     */
    @Test
    public void testGetTwentyFourFeeRate_ByBank_Success() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_BANK, "0.2000");
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, null);

        // Assert
        assertEquals("assetId为空时应使用资方配置的利率", new BigDecimal("0.2000"), result);
    }

    /**
     * 测试场景5: assetId为空字符串,根据资方获取利率
     *
     * 测试条件:
     * - assetId = ""
     * - bank = "ICBC"
     * - config包含 ICBC → 0.2000
     *
     * 预期结果:
     * - 返回资方对应的利率 0.2000
     */
    @Test
    public void testGetTwentyFourFeeRate_ByBank_AssetIdBlank() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_BANK, "0.2000");
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, "");

        // Assert
        assertEquals("assetId为空字符串时应使用资方配置的利率", new BigDecimal("0.2000"), result);
    }

    /**
     * 测试场景6: assetId和bank都不匹配,使用default配置
     *
     * 测试条件:
     * - assetId = "ASSET_999" (不存在)
     * - bank = "UNKNOWN_BANK" (不存在)
     * - config包含 default → 0.2200
     *
     * 预期结果:
     * - 返回default配置的利率 0.2200
     */
    @Test
    public void testGetTwentyFourFeeRate_UseDefault_Success() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, "UNKNOWN_BANK", "ASSET_999");

        // Assert
        assertEquals("assetId和bank都不匹配时应使用default配置", new BigDecimal("0.2200"), result);
    }

    /**
     * 测试场景7: 配置的利率为null,返回默认利率
     *
     * 测试条件:
     * - config中的值为null
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_ConfigValueNull_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, null);
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("配置值为null时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景8: 配置的利率 ≤ 0,返回默认利率
     *
     * 测试条件:
     * - config包含 ASSET_001 → "0"
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_RateZero_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("利率为0时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景9: 配置的利率为负数,返回默认利率
     *
     * 测试条件:
     * - config包含 ASSET_001 → "-0.1000"
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_RateNegative_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "-0.1000");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("利率为负数时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景10: 配置的利率 > maxFeeRate,返回默认利率
     *
     * 测试条件:
     * - config包含 ASSET_001 → "0.3600" (超过最大利率 0.3599)
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_RateExceedMax_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0.3600");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("利率超过最大值时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景11: 配置的利率 = maxFeeRate (边界值测试)
     *
     * 测试条件:
     * - config包含 ASSET_001 → "0.3599" (等于最大利率)
     *
     * 预期结果:
     * - 返回配置的利率 0.3599
     */
    @Test
    public void testGetTwentyFourFeeRate_RateEqualsMax_Success() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0.3599");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("利率等于最大值时应返回配置的利率", new BigDecimal("0.3599"), result);
    }

    /**
     * 测试场景12: 配置的利率 = 0.0001 (边界值测试,刚好大于0)
     *
     * 测试条件:
     * - config包含 ASSET_001 → "0.0001"
     *
     * 预期结果:
     * - 返回配置的利率 0.0001
     */
    @Test
    public void testGetTwentyFourFeeRate_RateMinPositive_Success() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0.0001");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("利率为最小正数时应返回配置的利率", new BigDecimal("0.0001"), result);
    }

    /**
     * 测试场景13: 配置格式错误,抛出NumberFormatException,返回默认利率
     *
     * 测试条件:
     * - config包含 ASSET_001 → "invalid_number"
     *
     * 预期结果:
     * - 捕获异常,返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_InvalidFormat_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "invalid_number");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("配置格式错误时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景14: uid参数传入,验证ThreadLocal设置
     *
     * 测试条件:
     * - uid = "test_uid_12345"
     * - config正常
     *
     * 预期结果:
     * - ThreadLocal中uid被正确设置
     * - 返回配置的利率
     */
    @Test
    public void testGetTwentyFourFeeRate_UidSetInThreadLocal() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0.1800");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("应返回配置的利率", new BigDecimal("0.1800"), result);
        assertEquals("ThreadLocal中uid应被设置", TEST_UID, ParameterThreadLocal.getUid());
    }

    /**
     * 测试场景15: assetId和bank都为null,使用default配置
     *
     * 测试条件:
     * - assetId = null
     * - bank = null
     * - config包含 default → 0.2200
     *
     * 预期结果:
     * - 返回default配置的利率 0.2200
     */
    @Test
    public void testGetTwentyFourFeeRate_AllParamsNull_UseDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, null, null);

        // Assert
        assertEquals("所有参数为null时应使用default配置", new BigDecimal("0.2200"), result);
    }

    /**
     * 测试场景16: default配置也不存在,返回默认利率
     *
     * 测试条件:
     * - config中不包含 assetId、bank、default
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_NoDefaultConfig_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put("OTHER_KEY", "0.2000");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, "UNKNOWN_BANK", "ASSET_999");

        // Assert
        assertEquals("没有default配置时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景17: default配置为空字符串,返回默认利率
     *
     * 测试条件:
     * - config包含 default → ""
     *
     * 预期结果:
     * - 返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_DefaultConfigBlank_ReturnDefault() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put("default", "");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, "UNKNOWN_BANK", "ASSET_999");

        // Assert
        assertEquals("default配置为空字符串时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景18: 优先级验证 - assetId存在但不匹配,bank匹配
     *
     * 测试条件:
     * - assetId = "ASSET_999" (不存在于config)
     * - bank = "ICBC" (存在于config)
     * - config包含 ICBC → 0.2000
     *
     * 预期结果:
     * - 返回bank对应的利率 0.2000
     */
    @Test
    public void testGetTwentyFourFeeRate_AssetIdNotMatch_BankMatch() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_BANK, "0.2000");
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, "ASSET_999");

        // Assert
        assertEquals("assetId不匹配时应降级使用bank配置", new BigDecimal("0.2000"), result);
    }

    /**
     * 测试场景19: configs.getTwentyFourFeeRateConf()抛出异常
     *
     * 测试条件:
     * - configs.getTwentyFourFeeRateConf() 抛出RuntimeException
     *
     * 预期结果:
     * - 捕获异常,返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_ConfigThrowsException_ReturnDefault() {
        // Arrange
        when(configs.getTwentyFourFeeRateConf()).thenThrow(new RuntimeException("Config error"));

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("配置获取异常时应返回默认利率", DEFAULT_FEE_RATE, result);
    }

    /**
     * 测试场景20: 正常场景 - 所有参数有效,返回正确的利率
     *
     * 测试条件:
     * - uid = "test_uid_12345"
     * - bank = "ICBC"
     * - assetId = "ASSET_001"
     * - config包含 ASSET_001 → 0.1899
     *
     * 预期结果:
     * - 返回 0.1899
     */
    @Test
    public void testGetTwentyFourFeeRate_NormalCase_Success() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put(TEST_ASSET_ID, "0.1899");
        config.put(TEST_BANK, "0.2000");
        config.put("default", "0.2200");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(config);

        // Act
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate(TEST_UID, TEST_BANK, TEST_ASSET_ID);

        // Assert
        assertEquals("正常场景应返回资金包对应的利率", new BigDecimal("0.1899"), result);
    }
}
