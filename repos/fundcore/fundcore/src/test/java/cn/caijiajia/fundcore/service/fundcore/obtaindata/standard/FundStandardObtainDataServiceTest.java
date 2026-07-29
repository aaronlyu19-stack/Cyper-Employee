package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl.FeatureObtainDataTypeService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl.MysqlObtainDataTypeService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl.RpcObtainDataTypeService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl.SpelObtainDataTypeService;
import cn.caijiajia.fundcore.util.ParallelTaskExecutor;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FundStandardObtainDataService 单元测试
 *
 * @author 黄士民
 * @date 2025/12/13
 */
@RunWith(MockitoJUnitRunner.class)
public class FundStandardObtainDataServiceTest {

    @InjectMocks
    private FundStandardObtainDataService fundStandardObtainDataService;

    @Mock
    private Configs configs;

    @Mock
    private ParallelTaskExecutor parallelTaskExecutor;

    @Mock
    private StandardGrayChecker standardGrayChecker;

    @Mock
    private FeatureObtainDataTypeService featureObtainDataTypeService;

    @Mock
    private MysqlObtainDataTypeService mysqlObtainDataTypeService;

    @Mock
    private RpcObtainDataTypeService rpcObtainDataTypeService;

    @Mock
    private SpelObtainDataTypeService spelObtainDataTypeService;

    private Map<String, AbstractObtainDataTypeService> obtainDataTypeMap;
    private ObtainParamBo params;

    @Before
    public void setUp() {
        // 准备基础测试数据
        params = ObtainParamBo.builder()
                .uid("12345")
                .bank("AIBANK")
                .cardNo("6222021234567890")
                .assetId("ASSET001")
                .lendAmount(10000)
                .build();

        // 初始化obtainDataTypeMap
        obtainDataTypeMap = new HashMap<>();
        obtainDataTypeMap.put("FEATURE", featureObtainDataTypeService);
        obtainDataTypeMap.put("MYSQL", mysqlObtainDataTypeService);
        obtainDataTypeMap.put("RPC", rpcObtainDataTypeService);
        obtainDataTypeMap.put("SPEL", spelObtainDataTypeService);

        // 通过反射注入obtainDataTypeMap
        try {
            java.lang.reflect.Field field = FundStandardObtainDataService.class.getDeclaredField("obtainDataTypeMap");
            field.setAccessible(true);
            field.set(fundStandardObtainDataService, obtainDataTypeMap);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 设置默认超时配置
        Map<String, Integer> timeoutConfig = new HashMap<>();
        timeoutConfig.put(CommonConstant.OBTAIN_TIME_OUT_KEY, 5000);
        when(configs.getQueryTimeOutConfig()).thenReturn(timeoutConfig);
    }

    /**
     * 测试根据场景取数 - COMMON场景成功
     */
    @Test
    public void testStandardObtainDataByScene_CommonScene_Success() {
        String scene = "REPAY";

        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");
        commonKeys.add("cardInfo");
        obtainConfigRelate.put("COMMON", commonKeys);

        Map<String, JSONObject> obtainConfigRelateMap = new HashMap<>();
        obtainConfigRelateMap.put(scene, obtainConfigRelate);

        when(configs.getObtainConfigRelate()).thenReturn(obtainConfigRelateMap);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .defaultValue("default_user")
                .build());
        obtainTemplateConf.put("cardInfo", DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .defaultValue("default_card")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        commonMapping.put("fundcore.obtaindata.common.cardInfo", "cardInfo");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查 - 不在灰度内
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());
        when(rpcObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createCardInfo());

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainDataByScene(scene, params);

        // 验证结果
        assertNotNull(result);
        verify(parallelTaskExecutor, times(1)).newBuilder();
    }

    /**
     * 测试根据场景取数 - 配置不存在
     */
    @Test
    public void testStandardObtainDataByScene_ConfigNotExist_ReturnNull() {
        String scene = "UNKNOWN_SCENE";

        when(configs.getObtainConfigRelate()).thenReturn(new HashMap<>());

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainDataByScene(scene, params);

        // 验证返回null
        assertNull(result);
    }

    /**
     * 测试根据旧key列表取数
     */
    @Test
    public void testStandardObtainDataByOldKeyList_Success() {
        List<String> oldKeyList = Arrays.asList(
                "fundcore.obtaindata.common.userInfo",
                "fundcore.obtaindata.common.cardInfo"
        );

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        commonMapping.put("fundcore.obtaindata.common.cardInfo", "cardInfo");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        obtainTemplateConf.put("cardInfo", DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());
        when(rpcObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createCardInfo());

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainDataByOldKeyList(oldKeyList, params);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试标准取数 - COMMON + BANK + ASSET层级配置
     */
    @Test
    public void testStandardObtainData_ThreeLayers_Success() {
        // 准备三层配置
        JSONObject obtainConfigRelate = new JSONObject();

        // COMMON层
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");
        obtainConfigRelate.put("COMMON", commonKeys);

        // BANK层
        JSONObject bankConfig = new JSONObject();
        JSONArray aibankKeys = new JSONArray();
        aibankKeys.add("bankSpecialInfo");
        bankConfig.put("AIBANK", aibankKeys);
        obtainConfigRelate.put("BANK", bankConfig);

        // ASSET层
        JSONObject assetConfig = new JSONObject();
        JSONArray assetKeys = new JSONArray();
        assetKeys.add("assetSpecialInfo");
        assetConfig.put("ASSET001", assetKeys);
        obtainConfigRelate.put("ASSET", assetConfig);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        obtainTemplateConf.put("bankSpecialInfo", DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .build());
        obtainTemplateConf.put("assetSpecialInfo", DynamicObtainDataBo.builder()
                .obtainType("FEATURE")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        keyMapping.put("COMMON", commonMapping);

        Map<String, String> bankMapping = new HashMap<>();
        bankMapping.put("fundcore.obtaindata.bank.bankSpecialInfo", "bankSpecialInfo");
        keyMapping.put("AIBANK", bankMapping);

        Map<String, String> assetMapping = new HashMap<>();
        assetMapping.put("fundcore.obtaindata.asset.assetSpecialInfo", "assetSpecialInfo");
        keyMapping.put("ASSET001", assetMapping);

        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查 - 不在灰度内
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());
        when(rpcObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createBankInfo());
        when(featureObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createAssetInfo());

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试标准取数 - 灰度内使用新key
     */
    @Test
    public void testStandardObtainData_InGray_UseNewKey() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查 - 在灰度内
        when(standardGrayChecker.support(eq(StandardBusinessTypeEnum.STANDARD_OBTAIN_DATA_GRAY.name()),
                eq("AIBANK"), eq("12345"), eq("ASSET001")))
                .thenReturn(true);

        // Mock取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试标准取数 - 无取数配置
     */
    @Test
    public void testStandardObtainData_NoObtainKeys_ReturnEmpty() {
        // 准备空配置
        JSONObject obtainConfigRelate = new JSONObject();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证返回空对象
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试标准取数 - 数据拍平功能
     */
    @Test
    public void testStandardObtainData_NeedFlatten_Success() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userDetails");
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置 - 需要拍平
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        DynamicObtainDataBo flattenConfig = DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .isNeedFlatten(true)
                .build();
        obtainTemplateConf.put("userDetails", flattenConfig);
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userDetails", "userDetails");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock取数结果 - 返回嵌套对象
        JSONObject nestedData = new JSONObject();
        nestedData.put("name", "John");
        nestedData.put("age", 30);
        JSONObject address = new JSONObject();
        address.put("city", "Beijing");
        address.put("street", "Main St");
        nestedData.put("address", address);

        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(nestedData);

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试标准取数 - obtainType为空
     */
    @Test
    public void testStandardObtainData_ObtainTypeEmpty_SkipTask() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("emptyTypeData");
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置 - obtainType为空
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("emptyTypeData", DynamicObtainDataBo.builder()
                .obtainType("")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.emptyTypeData", "emptyTypeData");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock ParallelTaskExecutor - 返回null表示任务失败
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();
        when(mockBuilder.getResult(anyString())).thenReturn(null);

        // 执行测试 - 应该抛出异常
        try {
            fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("并行取数失败"));
        }
    }

    /**
     * 测试标准取数 - obtainType对应的服务不存在
     */
    @Test
    public void testStandardObtainData_ServiceNotFound_ThrowException() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("unknownTypeData");
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置 - 使用不存在的obtainType
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("unknownTypeData", DynamicObtainDataBo.builder()
                .obtainType("UNKNOWN_TYPE")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.unknownTypeData", "unknownTypeData");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();
        when(mockBuilder.getResult(anyString())).thenReturn(null);

        // 执行测试 - 应该抛出异常
        try {
            fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("并行取数失败"));
        }
    }

    /**
     * 测试标准取数 - 部分任务失败
     */
    @Test(expected = RuntimeException.class)
    public void testStandardObtainData_PartialTaskFail_ThrowException() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");
        commonKeys.add("cardInfo");
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        obtainTemplateConf.put("cardInfo", DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        commonMapping.put("fundcore.obtaindata.common.cardInfo", "cardInfo");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock取数结果 - 第一个成功，第二个失败
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());
        when(rpcObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(null);

        // Mock ParallelTaskExecutor - cardInfo返回null表示失败
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mock(ParallelTaskExecutor.ParallelTaskBuilder.class);
        when(parallelTaskExecutor.newBuilder()).thenReturn(mockBuilder);
        when(mockBuilder.addTask(anyString(), any(), anyString())).thenReturn(mockBuilder);
        when(mockBuilder.description(anyString())).thenReturn(mockBuilder);
        when(mockBuilder.timeout(anyLong())).thenReturn(mockBuilder);
        when(mockBuilder.execute()).thenReturn(mockBuilder);
        when(mockBuilder.getResult("fundcore.obtaindata.common.userInfo")).thenReturn(createUserInfo());
        when(mockBuilder.getResult("fundcore.obtaindata.common.cardInfo")).thenReturn(null);

        // 执行测试 - 应该抛出异常
        fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);
    }

    /**
     * 测试标准取数 - 多种obtainType混合
     */
    @Test
    public void testStandardObtainData_MixedObtainTypes_Success() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");      // MYSQL
        commonKeys.add("cardInfo");      // RPC
        commonKeys.add("featureData");   // FEATURE
        commonKeys.add("spelData");      // SPEL
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        obtainTemplateConf.put("cardInfo", DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .build());
        obtainTemplateConf.put("featureData", DynamicObtainDataBo.builder()
                .obtainType("FEATURE")
                .build());
        obtainTemplateConf.put("spelData", DynamicObtainDataBo.builder()
                .obtainType("SPEL")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        commonMapping.put("fundcore.obtaindata.common.cardInfo", "cardInfo");
        commonMapping.put("fundcore.obtaindata.common.featureData", "featureData");
        commonMapping.put("fundcore.obtaindata.common.spelData", "spelData");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock所有类型的取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());
        when(rpcObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createCardInfo());
        when(featureObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn("feature_value");
        when(spelObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn("spel_value");

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        JSONObject result = fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试key映射比较 - 数量不一致时的警告
     */
    @Test
    public void testStandardObtainData_KeyMappingMismatch_LogWarning() {
        // 准备配置 - 包含3个key
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");
        commonKeys.add("cardInfo");
        commonKeys.add("unmappedKey");  // 这个key没有映射
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        obtainTemplateConf.put("cardInfo", DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .build());
        obtainTemplateConf.put("unmappedKey", DynamicObtainDataBo.builder()
                .obtainType("SPEL")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>) - 只映射2个key
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        commonMapping.put("fundcore.obtaindata.common.cardInfo", "cardInfo");
        // unmappedKey 没有映射
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // Mock取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());
        when(rpcObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createCardInfo());
        when(spelObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn("spel_value");

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试 - 应该记录警告日志但不抛异常
        JSONObject result = fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证仍能正常返回结果
        assertNotNull(result);
    }

    /**
     * 测试超时配置
     */
    @Test
    public void testStandardObtainData_TimeoutConfig_Applied() {
        // 准备配置
        JSONObject obtainConfigRelate = new JSONObject();
        JSONArray commonKeys = new JSONArray();
        commonKeys.add("userInfo");
        obtainConfigRelate.put("COMMON", commonKeys);

        // 准备取数模板配置
        Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();
        obtainTemplateConf.put("userInfo", DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .build());
        when(configs.getObtainTemplateConf()).thenReturn(obtainTemplateConf);

        // 准备key映射 (新格式: Map<String, Map<String, String>>)
        Map<String, Map<String, String>> keyMapping = new HashMap<>();
        Map<String, String> commonMapping = new HashMap<>();
        commonMapping.put("fundcore.obtaindata.common.userInfo", "userInfo");
        keyMapping.put("COMMON", commonMapping);
        when(configs.getObtainKeyMapping()).thenReturn(keyMapping);

        // Mock灰度检查
        when(standardGrayChecker.support(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        // 设置自定义超时配置
        Map<String, Integer> timeoutConfig = new HashMap<>();
        timeoutConfig.put(CommonConstant.OBTAIN_TIME_OUT_KEY, 3000);
        when(configs.getQueryTimeOutConfig()).thenReturn(timeoutConfig);

        // Mock取数结果
        when(mysqlObtainDataTypeService.obtainData(any(), any(), anyString(), anyString()))
                .thenReturn(createUserInfo());

        // Mock ParallelTaskExecutor
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mockParallelTaskBuilder();

        // 执行测试
        fundStandardObtainDataService.standardObtainData(obtainConfigRelate, params);

        // 验证timeout方法被调用，且传入了正确的超时值
        verify(mockBuilder, times(1)).timeout(3000);
    }

    // ==================== Helper Methods ====================

    /**
     * Mock ParallelTaskBuilder
     */
    private ParallelTaskExecutor.ParallelTaskBuilder<Object> mockParallelTaskBuilder() {
        ParallelTaskExecutor.ParallelTaskBuilder<Object> mockBuilder = mock(ParallelTaskExecutor.ParallelTaskBuilder.class);
        when(parallelTaskExecutor.newBuilder()).thenReturn(mockBuilder);
        when(mockBuilder.addTask(anyString(), any(), anyString())).thenReturn(mockBuilder);
        when(mockBuilder.description(anyString())).thenReturn(mockBuilder);
        when(mockBuilder.timeout(anyLong())).thenReturn(mockBuilder);
        when(mockBuilder.execute()).thenReturn(mockBuilder);

        // 默认所有任务都成功
        when(mockBuilder.getResult(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            if (key.contains("userInfo") || key.contains("userDetails")) {
                return createUserInfo();
            } else if (key.contains("cardInfo")) {
                return createCardInfo();
            } else if (key.contains("bankSpecialInfo")) {
                return createBankInfo();
            } else if (key.contains("assetSpecialInfo")) {
                return createAssetInfo();
            } else if (key.contains("featureData")) {
                return "feature_value";
            } else if (key.contains("spelData")) {
                return "spel_value";
            }
            return new JSONObject();
        });

        return mockBuilder;
    }

    /**
     * 创建用户信息测试数据
     */
    private JSONObject createUserInfo() {
        JSONObject userInfo = new JSONObject();
        userInfo.put("userId", "12345");
        userInfo.put("userName", "John");
        userInfo.put("age", 30);
        return userInfo;
    }

    /**
     * 创建银行卡信息测试数据
     */
    private JSONObject createCardInfo() {
        JSONObject cardInfo = new JSONObject();
        cardInfo.put("cardNo", "6222021234567890");
        cardInfo.put("cardType", "DEBIT");
        cardInfo.put("bankName", "AIBANK");
        return cardInfo;
    }

    /**
     * 创建银行特殊信息测试数据
     */
    private JSONObject createBankInfo() {
        JSONObject bankInfo = new JSONObject();
        bankInfo.put("bankCode", "AIBANK");
        bankInfo.put("bankLimit", 50000);
        return bankInfo;
    }

    /**
     * 创建资产特殊信息测试数据
     */
    private JSONObject createAssetInfo() {
        JSONObject assetInfo = new JSONObject();
        assetInfo.put("assetId", "ASSET001");
        assetInfo.put("assetType", "LOAN");
        return assetInfo;
    }
}