package cn.caijiajia.lendengine.service.function;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.RepairBo;
import cn.caijiajia.lendengine.common.bo.SimpleValueResp;
import cn.caijiajia.lendengine.common.req.LightStatusRepairReq;
import cn.caijiajia.lendengine.common.resp.LendSourceCodeQueryResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月27日4:38 下午
 * @Description:
 */
public class LendFunctionMockTest extends BaseMockTest {

    @InjectMocks
    private LendFunctionService lendFunctionService;

    @Mock
    private LendPropertyValidator lendPropertyValidator;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private ILendRecordService lendRecordService;

    @Mock
    private FundConfigUtilService fundConfigUtilService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Mock
    private IOrderPayOffService orderPayOffService;

    @Mock
    private LendSourceService lendSourceService;

    @Mock
    private Configs configs;


    @Test
    public void test() {

        Mockito.doNothing().when(lendPropertyValidator).validate(Mockito.any());
        LendApply apply = new LendApply();
        apply.setAssetBank("bank");
        Mockito.when(lendApplyService.getByOrderNo(Mockito.anyString(), Mockito.anyBoolean())).thenReturn(apply);

        Mockito.when(lendRecordService.getByOrderNo(Mockito.anyString())).thenReturn(new LendRecord());
        Mockito.when(fundConfigUtilService.isLightAssetBank(Mockito.anyString())).thenReturn(Boolean.TRUE);
        Mockito.doNothing().when(lendApplyProxyRepository).updateStatusForRepair(Mockito.any(), Mockito.any());
        Mockito.when(configs.getFunGraySwitchNew()).thenReturn(new FunSwitchSmartGrayConfig());
        Mockito.when(orderPayOffService.saveNoError(Mockito.any())).thenReturn(1);
        LightStatusRepairReq req = new LightStatusRepairReq();
        Map map = Maps.newHashMap();
        for (int i = 0; i < 4; i++) {
            RepairBo bo = new RepairBo();
            bo.setOderNo("orderNo");
            if (i == 0) {
                bo.setNewOrderStatus("FAILED");
                bo.setOldOrderStatus("LENDING");
                map.put("stageOrderStatus", "FAILED");

            } else if (i == 1) {
                bo.setNewOrderStatus("LENDING");
                bo.setOldOrderStatus("FAILED");
                map.put("stageOrderStatus", "SUCCESS");

            } else if (i == 2) {
                bo.setNewOrderStatus("PAY_OFF");
                bo.setOldOrderStatus("LENDING");
                map.put("stageOrderStatus", "SUCCESS");
            } else if (i == 3) {
                bo.setNewOrderStatus("PAY_OFF");
                bo.setOldOrderStatus("FAILED");
                map.put("stageOrderStatus", "SUCCESS");
            }
            bo.setUid("uid");

            req.setRepairBos(Lists.newArrayList(bo));

            Mockito.when(bankGatewayProxyService.queryTradeStatus(Mockito.any())).thenReturn(map);
            lendFunctionService.lightRepair(req);


        }


    }

    /**
     * 测试用例：TC001
     * getAllLendSourceCode 返回空列表
     */
    @Test
    public void testQueryLendSource_ReturnsEmptyList() {
        // 模拟返回空列表
        when(lendSourceService.getAllLendSourceCode()).thenReturn(new ArrayList<>());

        // 调用被测方法
        LendSourceCodeQueryResp result = lendFunctionService.queryLendSource();

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getLendSourceCodeList());
        assertTrue(result.getLendSourceCodeList().isEmpty());

        // 验证方法被调用一次
        verify(lendSourceService, times(1)).getAllLendSourceCode();
    }

    /**
     * 测试用例：TC002
     * getAllLendSourceCode 返回两个元素的列表
     */
    @Test
    public void testQueryLendSource_ReturnsNonEmptyList() {
        // 构造模拟数据
        SimpleValueResp resp1 = SimpleValueResp.builder().value("APP").caption("APP渠道").build();
        SimpleValueResp resp2 = SimpleValueResp.builder().value("H5").caption("H5渠道").build();
        List<SimpleValueResp> mockList = Arrays.asList(resp1, resp2);

        // 模拟返回数据
        when(lendSourceService.getAllLendSourceCode()).thenReturn(mockList);

        // 调用被测方法
        LendSourceCodeQueryResp result = lendFunctionService.queryLendSource();

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getLendSourceCodeList());
        assertEquals(2, result.getLendSourceCodeList().size());
        assertEquals("APP", result.getLendSourceCodeList().get(0).getValue());
        assertEquals("H5", result.getLendSourceCodeList().get(1).getValue());

        // 验证方法被调用一次
        verify(lendSourceService, times(1)).getAllLendSourceCode();
    }

    // ========== getTwentyFourFeeRate 方法的单元测试 ==========

    /**
     * 测试用例：TC003
     * 配置为空时,返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_ConfigIsNull_ReturnsDefaultRate() {
        // 模拟配置为null
        when(configs.getTwentyFourFeeRateConf()).thenReturn(null);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC004
     * 配置为空Map时,返回默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_ConfigIsEmpty_ReturnsDefaultRate() {
        // 模拟配置为空Map
        when(configs.getTwentyFourFeeRateConf()).thenReturn(new HashMap<>());

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC005
     * 根据资金包assetId获取利率,优先级最高
     */
    @Test
    public void testGetTwentyFourFeeRate_ByAssetId_ReturnsAssetIdRate() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB-ZYB", "0.2299");      // 资金包配置
        configMap.put("ZYB", "0.2199");          // 资方配置
        configMap.put("default", "0.2099");      // 默认配置

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果 - 应返回资金包对应的利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2299"), result);
    }

    /**
     * 测试用例：TC006
     * 资金包不存在时,根据资方bank获取利率
     */
    @Test
    public void testGetTwentyFourFeeRate_ByBank_ReturnsBankRate() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB", "0.2199");          // 资方配置
        configMap.put("default", "0.2099");      // 默认配置

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法 - 传入不存在的资金包
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "NON_EXIST_ASSET");

        // 验证结果 - 应返回资方对应的利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2199"), result);
    }

    /**
     * 测试用例：TC007
     * 资金包和资方都不存在时,使用default key获取利率
     */
    @Test
    public void testGetTwentyFourFeeRate_ByDefault_ReturnsDefaultConfigRate() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("default", "0.2099");      // 默认配置

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法 - 传入不存在的资金包和资方
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "NON_EXIST_BANK", "NON_EXIST_ASSET");

        // 验证结果 - 应返回default配置的利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2099"), result);
    }

    /**
     * 测试用例：TC008
     * 所有配置都不存在时,返回硬编码的默认利率 0.2399
     */
    @Test
    public void testGetTwentyFourFeeRate_NoMatchingConfig_ReturnsHardcodedDefault() {
        // 构造配置数据 - 不包含匹配的key
        Map<String, String> configMap = new HashMap<>();
        configMap.put("OTHER_BANK", "0.2199");

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果 - 应返回硬编码的默认利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC009
     * 配置值格式错误时(NumberFormatException),返回硬编码的默认利率
     */
    @Test
    public void testGetTwentyFourFeeRate_InvalidFormat_ReturnsDefaultRate() {
        // 构造配置数据 - 包含格式错误的值
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB-ZYB", "INVALID_NUMBER");  // 无效的数字格式

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果 - 应返回硬编码的默认利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC010
     * default key的值格式错误时,返回硬编码的默认利率
     */
    @Test
    public void testGetTwentyFourFeeRate_DefaultKeyInvalidFormat_ReturnsHardcodedDefault() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("default", "NOT_A_NUMBER");  // default值格式错误

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果 - 应返回硬编码的默认利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC011
     * bank参数为null时,跳过bank查找,使用default配置
     */
    @Test
    public void testGetTwentyFourFeeRate_BankIsNull_UsesDefaultConfig() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB", "0.2199");
        configMap.put("default", "0.2099");

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法 - bank为null
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", null, "NON_EXIST");

        // 验证结果 - 应使用default配置
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2099"), result);
    }

    /**
     * 测试用例：TC012
     * bank参数为空字符串时,跳过bank查找,使用default配置
     */
    @Test
    public void testGetTwentyFourFeeRate_BankIsEmpty_UsesDefaultConfig() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB", "0.2199");
        configMap.put("default", "0.2099");

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法 - bank为空字符串
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "", "NON_EXIST");

        // 验证结果 - 应使用default配置
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2099"), result);
    }

    /**
     * 测试用例：TC013
     * assetId参数为null时,跳过assetId查找,使用bank配置
     */
    @Test
    public void testGetTwentyFourFeeRate_AssetIdIsNull_UsesBankConfig() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB-ZYB", "0.2299");
        configMap.put("ZYB", "0.2199");
        configMap.put("default", "0.2099");

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法 - assetId为null
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", null);

        // 验证结果 - 应使用bank配置
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2199"), result);
    }

    /**
     * 测试用例：TC014
     * assetId参数为空字符串时,跳过assetId查找,使用bank配置
     */
    @Test
    public void testGetTwentyFourFeeRate_AssetIdIsEmpty_UsesBankConfig() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("ZYB-ZYB", "0.2299");
        configMap.put("ZYB", "0.2199");
        configMap.put("default", "0.2099");

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法 - assetId为空字符串
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "");

        // 验证结果 - 应使用bank配置
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2199"), result);
    }

    /**
     * 测试用例：TC015
     * default key的值为null时,返回硬编码的默认利率
     */
    @Test
    public void testGetTwentyFourFeeRate_DefaultValueIsNull_ReturnsHardcodedDefault() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("default", null);  // default值为null

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果 - 应返回硬编码的默认利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC016
     * default key的值为空字符串时,返回硬编码的默认利率
     */
    @Test
    public void testGetTwentyFourFeeRate_DefaultValueIsEmpty_ReturnsHardcodedDefault() {
        // 构造配置数据
        Map<String, String> configMap = new HashMap<>();
        configMap.put("default", "");  // default值为空字符串

        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        // 调用被测方法
        BigDecimal result = lendFunctionService.getTwentyFourFeeRate("uid123", "ZYB", "ZYB-ZYB");

        // 验证结果 - 应返回硬编码的默认利率
        assertNotNull(result);
        assertEquals(new BigDecimal("0.2399"), result);
    }

    /**
     * 测试用例：TC017
     * 测试优先级：资金包 > 资方 > default > 硬编码默认值
     */
    @Test
    public void testGetTwentyFourFeeRate_PriorityVerification() {
        Map<String, String> configMap = new HashMap<>();

        // 场景1: 所有配置都存在,应使用资金包配置
        configMap.put("ASSET_001", "0.2299");
        configMap.put("BANK_001", "0.2199");
        configMap.put("default", "0.2099");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        BigDecimal result1 = lendFunctionService.getTwentyFourFeeRate("uid", "BANK_001", "ASSET_001");
        assertEquals(new BigDecimal("0.2299"), result1, "应优先使用资金包配置");

        // 场景2: 无资金包配置,应使用资方配置
        configMap.clear();
        configMap.put("BANK_002", "0.2199");
        configMap.put("default", "0.2099");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        BigDecimal result2 = lendFunctionService.getTwentyFourFeeRate("uid", "BANK_002", "ASSET_002");
        assertEquals(new BigDecimal("0.2199"), result2, "无资金包配置时应使用资方配置");

        // 场景3: 无资金包和资方配置,应使用default配置
        configMap.clear();
        configMap.put("default", "0.2099");
        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        BigDecimal result3 = lendFunctionService.getTwentyFourFeeRate("uid", "BANK_003", "ASSET_003");
        assertEquals(new BigDecimal("0.2099"), result3, "无资金包和资方配置时应使用default配置");

        // 场景4: 所有配置都不存在,应使用硬编码默认值
        configMap.clear();
        when(configs.getTwentyFourFeeRateConf()).thenReturn(configMap);

        BigDecimal result4 = lendFunctionService.getTwentyFourFeeRate("uid", "BANK_004", "ASSET_004");
        assertEquals(new BigDecimal("0.2399"), result4, "所有配置都不存在时应使用硬编码默认值");
    }
}
