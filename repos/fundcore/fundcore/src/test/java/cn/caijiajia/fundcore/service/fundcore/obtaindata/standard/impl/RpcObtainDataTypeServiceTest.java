package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.FeatureQueryApiAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RpcObtainDataTypeService 单元测试
 *
 * @author 黄士民
 * @date 2025/12/13
 */
@RunWith(MockitoJUnitRunner.class)
public class RpcObtainDataTypeServiceTest {

    @InjectMocks
    private RpcObtainDataTypeService rpcObtainDataTypeService;

    @Mock
    private HttpClientServiceTemplate httpClient;

    @Mock
    private Configs configs;

    @Mock
    private StageOrderService stageOrderService;

    @Mock
    private SpringHelper springHelper;

    @Mock
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;

    private DynamicObtainDataBo config;
    private ObtainParamBo params;

    @Before
    public void setUp() {
        // 准备基础测试数据
        config = DynamicObtainDataBo.builder()
                .obtainType("RPC")
                .serviceId("imagedata")
                .url("/getLastFacePhoto/{uid}")
                .requestMethod("GET")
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
        String supportType = rpcObtainDataTypeService.supportType();
        assertEquals("RPC", supportType);
    }

    /**
     * 测试GET请求成功
     */
    @Test
    public void testObtainData_GetRequest_Success() {
        // mock HTTP返回
        String mockResponse = "{\"photo1\":\"http://example.com/photo.jpg\",\"status\":\"SUCCESS\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果
        assertTrue(result instanceof JSONObject);
        JSONObject resultJson = (JSONObject) result;
        assertEquals("http://example.com/photo.jpg", resultJson.getString("photo1"));

        // 验证HTTP调用
        verify(httpClient, times(1)).doGet(
                eq("imagedata"),
                eq("imagedata/getLastFacePhoto/12345"),
                anyMap(),
                isNull(),
                isNull());
    }

    /**
     * 测试POST请求成功
     */
    @Test
    public void testObtainData_PostRequest_Success() {
        // 配置POST请求
        config.setRequestMethod("POST");
        config.setUrl("/getUserInfo");

        // mock HTTP返回
        String mockResponse = "{\"name\":\"John\",\"age\":30}";
        when(httpClient.doPostJson(anyString(), anyString(), anyString(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果
        assertTrue(result instanceof JSONObject);
        JSONObject resultJson = (JSONObject) result;
        assertEquals("John", resultJson.getString("name"));

        // 验证HTTP调用
        verify(httpClient, times(1)).doPostJson(
                eq("imagedata"),
                eq("imagedata/getUserInfo"),
                anyString(),
                isNull(),
                isNull());
    }

    /**
     * 测试URL路径参数自动提取和替换
     */
    @Test
    public void testObtainData_UrlParamReplacement() {
        // 配置多个路径参数
        config.setUrl("/api/{uid}/card/{cardNo}");

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证URL替换正确
        verify(httpClient, times(1)).doGet(
                eq("imagedata"),
                eq("imagedata/api/12345/card/6222021234567890"),
                anyMap(),
                isNull(),
                isNull());
    }

    /**
     * 测试不传递任何query/body参数（只使用URL路径参数）
     */
    @Test
    public void testObtainData_NoRequestParams() {
        // 配置requestParams为空数组
        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .requestParams(Collections.emptyList())
                .build();
        config.setRequestParamConfig(paramConfig);

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证不传递额外参数
        verify(httpClient, times(1)).doGet(
                eq("imagedata"),
                anyString(),
                eq(new HashMap<>()), // 空Map
                isNull(),
                isNull());
    }

    /**
     * 测试只传递指定的参数
     */
    @Test
    public void testObtainData_SpecificRequestParams() {
        // 配置只传递bank参数
        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .requestParams(Collections.singletonList("bank"))
                .build();
        config.setRequestParamConfig(paramConfig);

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证参数传递 - 使用ArgumentCaptor捕获实际传递的参数
        org.mockito.ArgumentCaptor<Map> paramCaptor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(httpClient, times(1)).doGet(
                eq("imagedata"),
                anyString(),
                paramCaptor.capture(),
                isNull(),
                isNull());

        Map<String, String> capturedParams = paramCaptor.getValue();
        assertTrue(capturedParams.containsKey("bank"));
        assertFalse(capturedParams.containsKey("cardNo")); // 不包含未配置的参数
    }

    /**
     * 测试包装为对象传递（wrapAsObject）
     */
    @Test
    public void testObtainData_WrapAsObject() {
        // 配置包装为对象
        config.setRequestMethod("POST");
        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .wrapAsObject(true)
                .wrapKey("request")
                .requestParams(Arrays.asList("uid", "bank"))
                .build();
        config.setRequestParamConfig(paramConfig);

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doPostJson(anyString(), anyString(), anyString(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证POST body包装
        org.mockito.ArgumentCaptor<String> bodyCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(httpClient, times(1)).doPostJson(
                eq("imagedata"),
                anyString(),
                bodyCaptor.capture(),
                isNull(),
                isNull());

        // 验证body中包含request包装
        String capturedBody = bodyCaptor.getValue();
        assertTrue(capturedBody.contains("\"request\""));
    }

    /**
     * 测试RPC调用返回null，使用默认值
     */
    @Test
    public void testObtainData_ReturnNull_UseDefaultValue() {
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(null);

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals("default_value", result);
    }

    /**
     * 测试RPC调用异常，使用默认值
     */
    @Test
    public void testObtainData_Exception_UseDefaultValue() {
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenThrow(new RuntimeException("HTTP call failed"));

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals("default_value", result);
    }

    /**
     * 测试RPC调用异常且无默认值，抛出异常
     */
    @Test(expected = RuntimeException.class)
    public void testObtainData_Exception_NoDefaultValue_ThrowException() {
        config.setDefaultValue(null);

        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenThrow(new RuntimeException("HTTP call failed"));

        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");
    }

    /**
     * 测试带重试的RPC调用 - 第一次失败，第二次成功
     */
    @Test
    public void testObtainData_WithRetry_FirstFailSecondSuccess() {
        config.setRetryEnabled(true);

        String mockResponse = "{\"result\":\"retry_success\"}";

        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(null)
                .thenReturn(mockResponse);

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertTrue(result instanceof JSONObject);
        JSONObject resultJson = (JSONObject) result;
        assertEquals("retry_success", resultJson.getString("result"));

        // 验证调用了2次
        verify(httpClient, times(2)).doGet(anyString(), anyString(), anyMap(), isNull(), isNull());
    }

    /**
     * 测试提取单个输出参数
     */
    @Test
    public void testObtainData_WithSingleOutputParam() {
        config.setOutPutParams(Collections.singletonList("$.photo1"));

        String mockResponse = "{\"photo1\":\"http://example.com/photo.jpg\",\"photo2\":\"http://example.com/photo2.jpg\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证只返回提取的值
        assertEquals("http://example.com/photo.jpg", result);
    }

    /**
     * 测试提取多个输出参数
     */
    @Test
    public void testObtainData_WithMultipleOutputParams() {
        config.setOutPutParams(Arrays.asList("$.photo1", "$.status"));

        String mockResponse = "{\"photo1\":\"http://example.com/photo.jpg\",\"status\":\"SUCCESS\",\"extra\":\"data\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertTrue(result instanceof Map);
        Map<String, Object> resultMap = (Map<String, Object>) result;
        assertEquals("http://example.com/photo.jpg", resultMap.get("photo1"));
        assertEquals("SUCCESS", resultMap.get("status"));
        assertFalse(resultMap.containsKey("extra"));
    }

    /**
     * 测试不支持的请求方法
     */
    @Test(expected = RuntimeException.class)
    public void testObtainData_UnsupportedMethod_ThrowException() {
        config.setRequestMethod("PUT");
        config.setDefaultValue(null);

        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");
    }

    /**
     * 测试响应非JSON格式的字符串
     */
    @Test
    public void testObtainData_NonJsonResponse() {
        String mockResponse = "plain text response";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回原始字符串
        assertEquals("plain text response", result);
    }

    /**
     * 测试参数校验 - 配置为null
     */
    @Test(expected = IllegalArgumentException.class)
    public void testObtainData_NullConfig_ThrowException() {
        rpcObtainDataTypeService.obtainData(null, params, "12345", "AIBANK");
    }

    /**
     * 测试嵌套JsonPath提取
     */
    @Test
    public void testObtainData_WithNestedJsonPath() {
        config.setOutPutParams(Collections.singletonList("$.data.user.name"));

        String mockResponse = "{\"data\":{\"user\":{\"name\":\"John\",\"age\":30}}}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        Object result = rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals("John", result);
    }

    /**
     * 测试requestParams为null（兼容旧配置，传递所有非pathParams参数）
     */
    @Test
    public void testObtainData_RequestParamsNull_PassAllParams() {
        // requestParamConfig为null或requestParams为null，传递所有非路径参数
        config.setRequestParamConfig(null);

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证传递了除uid之外的所有参数（uid在URL路径中）
        org.mockito.ArgumentCaptor<Map> paramCaptor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(httpClient, times(1)).doGet(
                anyString(),
                anyString(),
                paramCaptor.capture(),
                isNull(),
                isNull());

        Map<String, String> capturedParams = paramCaptor.getValue();
        assertTrue(capturedParams.containsKey("bank"));
        assertTrue(capturedParams.containsKey("cardNo"));
        assertFalse(capturedParams.containsKey("uid")); // uid在URL中，不在query参数中
    }

    /**
     * 测试固定参数配置 - 只有固定参数
     */
    @Test
    public void testObtainData_WithFixedParamsOnly() {
        // 配置只传递固定参数
        Map<String, Object> fixedParams = new HashMap<>();
        fixedParams.put("type", "address");
        fixedParams.put("version", "1.0");
        fixedParams.put("source", "fundcore");

        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .requestParams(Collections.emptyList())  // 不传递动态参数
                .fixedParams(fixedParams)
                .build();
        config.setRequestParamConfig(paramConfig);
        config.setUrl("/api/test");  // 移除路径参数

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证参数传递
        org.mockito.ArgumentCaptor<Map> paramCaptor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(httpClient, times(1)).doGet(
                eq("imagedata"),
                anyString(),
                paramCaptor.capture(),
                isNull(),
                isNull());

        Map<String, String> capturedParams = paramCaptor.getValue();
        assertEquals("address", capturedParams.get("type"));
        assertEquals("1.0", capturedParams.get("version"));
        assertEquals("fundcore", capturedParams.get("source"));
        assertEquals(3, capturedParams.size());  // 只有3个固定参数
    }

    /**
     * 测试固定参数配置 - 动态参数 + 固定参数
     */
    @Test
    public void testObtainData_WithDynamicAndFixedParams() {
        // 配置动态参数和固定参数
        Map<String, Object> fixedParams = new HashMap<>();
        fixedParams.put("type", "address");
        fixedParams.put("version", "2.0");

        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .requestParams(Arrays.asList("bank", "cardNo"))  // 动态参数
                .fixedParams(fixedParams)                         // 固定参数
                .build();
        config.setRequestParamConfig(paramConfig);
        config.setUrl("/api/test");  // 移除路径参数

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证参数传递
        org.mockito.ArgumentCaptor<Map> paramCaptor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(httpClient, times(1)).doGet(
                anyString(),
                anyString(),
                paramCaptor.capture(),
                isNull(),
                isNull());

        Map<String, String> capturedParams = paramCaptor.getValue();
        // 动态参数
        assertEquals("AIBANK", capturedParams.get("bank"));
        assertEquals("6222021234567890", capturedParams.get("cardNo"));
        // 固定参数
        assertEquals("address", capturedParams.get("type"));
        assertEquals("2.0", capturedParams.get("version"));
        assertEquals(4, capturedParams.size());  // 2个动态参数 + 2个固定参数
    }

    /**
     * 测试固定参数覆盖动态参数（固定参数优先级更高）
     */
    @Test
    public void testObtainData_FixedParamsOverrideDynamicParams() {
        // 配置固定参数覆盖动态参数
        Map<String, Object> fixedParams = new HashMap<>();
        fixedParams.put("bank", "FIXED_BANK");  // 覆盖动态的bank参数

        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .requestParams(Arrays.asList("bank", "cardNo"))  // 动态参数包含bank
                .fixedParams(fixedParams)                         // 固定参数也包含bank，应该覆盖
                .build();
        config.setRequestParamConfig(paramConfig);
        config.setUrl("/api/test");

        String mockResponse = "{\"result\":\"success\"}";
        when(httpClient.doGet(anyString(), anyString(), anyMap(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证参数传递
        org.mockito.ArgumentCaptor<Map> paramCaptor = org.mockito.ArgumentCaptor.forClass(Map.class);
        verify(httpClient, times(1)).doGet(
                anyString(),
                anyString(),
                paramCaptor.capture(),
                isNull(),
                isNull());

        Map<String, String> capturedParams = paramCaptor.getValue();
        // 固定参数覆盖了动态参数
        assertEquals("FIXED_BANK", capturedParams.get("bank"));  // 应该是固定值，不是AIBANK
        assertEquals("6222021234567890", capturedParams.get("cardNo"));
    }

    /**
     * 测试POST请求 + 固定参数 + wrapAsObject
     */
    @Test
    public void testObtainData_PostWithFixedParamsAndWrapAsObject() {
        // 配置POST请求，包装为对象，带固定参数
        config.setRequestMethod("POST");
        config.setUrl("/parse/addressInfo");

        Map<String, Object> fixedParams = new HashMap<>();
        fixedParams.put("type", "address");
        fixedParams.put("version", "1.0");

        DynamicObtainDataBo.RequestParamConfig paramConfig = DynamicObtainDataBo.RequestParamConfig.builder()
                .wrapAsObject(true)
                .requestParams(Collections.singletonList("cardNo"))
                .fixedParams(fixedParams)
                .build();
        config.setRequestParamConfig(paramConfig);

        String mockResponse = "{\"data\":{\"province\":\"北京市\"}}";
        when(httpClient.doPostJson(anyString(), anyString(), anyString(), isNull(), isNull()))
                .thenReturn(mockResponse);

        // 执行测试
        rpcObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证POST body
        org.mockito.ArgumentCaptor<String> bodyCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(httpClient, times(1)).doPostJson(
                eq("imagedata"),
                anyString(),
                bodyCaptor.capture(),
                isNull(),
                isNull());

        // 验证body中包含动态参数和固定参数
        String capturedBody = bodyCaptor.getValue();
        assertTrue(capturedBody.contains("\"cardNo\""));
        assertTrue(capturedBody.contains("\"type\":\"address\""));
        assertTrue(capturedBody.contains("\"version\":\"1.0\""));
    }
}