package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.FeatureQueryApiAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FeatureObtainDataTypeService 单元测试
 *
 * @author 黄士民
 * @date 2025/12/13
 */
@RunWith(MockitoJUnitRunner.class)
public class FeatureObtainDataTypeServiceTest {

    @InjectMocks
    private FeatureObtainDataTypeService featureObtainDataTypeService;

    @Mock
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;

    @Mock
    private Configs configs;

    @Mock
    private StageOrderService stageOrderService;

    @Mock
    private SpringHelper springHelper;

    private DynamicObtainDataBo config;
    private ObtainParamBo params;

    @Before
    public void setUp() {
        // 准备基础测试数据
        config = DynamicObtainDataBo.builder()
                .obtainType("FEATURE")
                .featureKey("test_feature_key")
                .defaultValue("default_value")
                .retryEnabled(false)
                .build();

        params = ObtainParamBo.builder()
                .uid("12345")
                .bank("AIBANK")
                .cardNo("6222021234567890")
                .build();
    }

    /**
     * 测试获取支持的类型
     */
    @Test
    public void testSupportType() {
        String supportType = featureObtainDataTypeService.supportType();
        assertEquals("FEATURE", supportType);
    }

    /**
     * 测试正常取数成功
     */
    @Test
    public void testObtainData_Success() {
        // 准备mock数据
        JSONObject mockResponse = new JSONObject();
        mockResponse.put("test_feature_key", "feature_value");

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果
        assertEquals("feature_value", result);
        verify(featureQueryApiAdaptor, times(1)).obtainData(anyList(), anyMap());
    }

    /**
     * 测试取数返回null，使用默认值
     */
    @Test
    public void testObtainData_ReturnNull_UseDefaultValue() {
        // mock返回null
        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(null);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
    }

    /**
     * 测试取数返回空值（D#999），使用默认值
     */
    @Test
    public void testObtainData_ReturnEmptyValue_UseDefaultValue() {
        // 准备mock数据 - 返回D#999空值标记
        JSONObject mockResponse = new JSONObject();
        mockResponse.put("test_feature_key", FeatureKeyConstant.EMPTY_VALUE);

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
    }

    /**
     * 测试取数返回空字符串，使用默认值
     */
    @Test
    public void testObtainData_ReturnBlankString_UseDefaultValue() {
        // 准备mock数据 - 返回空字符串
        JSONObject mockResponse = new JSONObject();
        mockResponse.put("test_feature_key", "   ");

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
    }

    /**
     * 测试取数异常，使用默认值
     */
    @Test
    public void testObtainData_Exception_UseDefaultValue() {
        // mock抛出异常
        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenThrow(new RuntimeException("Feature query failed"));

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
    }

    /**
     * 测试取数异常且无默认值，抛出异常
     */
    @Test(expected = RuntimeException.class)
    public void testObtainData_Exception_NoDefaultValue_ThrowException() {
        // 配置无默认值
        config.setDefaultValue(null);

        // mock抛出异常
        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenThrow(new RuntimeException("Feature query failed"));

        // 执行测试 - 应该抛出异常
        featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");
    }

    /**
     * 测试带重试的取数 - 第一次失败，第二次成功
     */
    @Test
    public void testObtainData_WithRetry_FirstFailSecondSuccess() {
        // 启用重试
        config.setRetryEnabled(true);

        // 第一次返回null，第二次返回正常值
        JSONObject mockResponse = new JSONObject();
        mockResponse.put("test_feature_key", "retry_success_value");

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(null)
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果
        assertEquals("retry_success_value", result);
        // 验证调用了2次（第一次失败，第二次重试）
        verify(featureQueryApiAdaptor, times(2)).obtainData(anyList(), anyMap());
    }

    /**
     * 测试带重试的取数 - 两次都失败，使用默认值
     */
    @Test
    public void testObtainData_WithRetry_BothFail_UseDefaultValue() {
        // 启用重试
        config.setRetryEnabled(true);

        // 两次都返回null
        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(null);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
        // 验证调用了2次
        verify(featureQueryApiAdaptor, times(2)).obtainData(anyList(), anyMap());
    }

    /**
     * 测试参数校验 - 配置为null
     */
    @Test(expected = IllegalArgumentException.class)
    public void testObtainData_NullConfig_ThrowException() {
        featureObtainDataTypeService.obtainData(null, params, "12345", "AIBANK");
    }

    /**
     * 测试提取单个输出参数
     */
    @Test
    public void testObtainData_WithSingleOutputParam() {
        // 配置输出参数
        config.setOutPutParams(Collections.singletonList("$.value"));

        // 准备mock数据 - 返回复杂对象
        JSONObject mockResponse = new JSONObject();
        JSONObject featureData = new JSONObject();
        featureData.put("value", "extracted_value");
        featureData.put("other", "other_value");
        mockResponse.put("test_feature_key", featureData);

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证只返回提取的值
        assertEquals("extracted_value", result);
    }

    /**
     * 测试提取多个输出参数
     */
    @Test
    public void testObtainData_WithMultipleOutputParams() {
        // 配置多个输出参数
        config.setOutPutParams(Arrays.asList("$.value1", "$.value2"));

        // 准备mock数据
        JSONObject mockResponse = new JSONObject();
        JSONObject featureData = new JSONObject();
        featureData.put("value1", "first_value");
        featureData.put("value2", "second_value");
        mockResponse.put("test_feature_key", featureData);

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回Map
        assertTrue(result instanceof java.util.Map);
        java.util.Map<String, Object> resultMap = (java.util.Map<String, Object>) result;
        assertEquals("first_value", resultMap.get("value1"));
        assertEquals("second_value", resultMap.get("value2"));
    }

    /**
     * 测试复杂对象取数
     */
    @Test
    public void testObtainData_ComplexObject() {
        // 准备复杂的mock数据
        JSONObject mockResponse = new JSONObject();
        JSONObject complexData = new JSONObject();
        complexData.put("name", "John");
        complexData.put("age", 30);
        JSONObject address = new JSONObject();
        address.put("city", "Beijing");
        address.put("street", "Main St");
        complexData.put("address", address);
        mockResponse.put("test_feature_key", complexData);

        when(featureQueryApiAdaptor.obtainData(anyList(), anyMap()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = featureObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果是完整的对象
        assertTrue(result instanceof JSONObject);
        JSONObject resultJson = (JSONObject) result;
        assertEquals("John", resultJson.getString("name"));
        assertEquals(Integer.valueOf(30), resultJson.getInteger("age"));
    }
}