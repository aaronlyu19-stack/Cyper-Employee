package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl;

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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * MysqlObtainDataTypeService 单元测试
 *
 * @author 黄士民
 * @date 2025/12/13
 */
@RunWith(MockitoJUnitRunner.class)
public class MysqlObtainDataTypeServiceTest {

    @InjectMocks
    private MysqlObtainDataTypeService mysqlObtainDataTypeService;

    @Mock
    private SpringHelper springHelper;

    @Mock
    private Configs configs;

    @Mock
    private StageOrderService stageOrderService;

    @Mock
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;

    private DynamicObtainDataBo config;
    private ObtainParamBo params;

    @Before
    public void setUp() {
        // 准备基础测试数据
        config = DynamicObtainDataBo.builder()
                .obtainType("MYSQL")
                .spelExpression("@userMapper.selectUserById(#uid)")
                .defaultValue("default_value")
                .retryEnabled(false)
                .build();

        params = ObtainParamBo.builder()
                .uid("12345")
                .bank("AIBANK")
                .cardNo("6222021234567890")
                .lendAmount(10000)
                .build();
    }

    /**
     * 测试获取支持的类型
     */
    @Test
    public void testSupportType() {
        String supportType = mysqlObtainDataTypeService.supportType();
        assertEquals("MYSQL", supportType);
    }

    /**
     * 测试正常MySQL取数成功
     */
    @Test
    public void testObtainData_Success() {
        // mock返回数据库查询结果
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("userId", "12345");
        mockResult.put("userName", "John");
        mockResult.put("email", "john@example.com");

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockResult);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果
        assertEquals(mockResult, result);
        verify(springHelper, times(1)).request(eq(config.getSpelExpression()), eq(params));
    }

    /**
     * 测试MySQL查询返回null，使用默认值
     */
    @Test
    public void testObtainData_ReturnNull_UseDefaultValue() {
        // mock返回null
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(null);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
    }

    /**
     * 测试MySQL查询异常，使用默认值
     */
    @Test
    public void testObtainData_Exception_UseDefaultValue() {
        // mock抛出数据库异常
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenThrow(new RuntimeException("Database query failed"));

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
    }

    /**
     * 测试MySQL查询异常且无默认值，抛出异常
     */
    @Test(expected = RuntimeException.class)
    public void testObtainData_Exception_NoDefaultValue_ThrowException() {
        // 配置无默认值
        config.setDefaultValue(null);

        // mock抛出异常
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenThrow(new RuntimeException("Database query failed"));

        // 执行测试 - 应该抛出异常
        mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");
    }

    /**
     * 测试带重试的MySQL查询 - 第一次失败，第二次成功
     */
    @Test
    public void testObtainData_WithRetry_FirstFailSecondSuccess() {
        // 启用重试
        config.setRetryEnabled(true);

        // 第一次返回null，第二次返回正常值
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("retrySuccess", true);

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(null)
                .thenReturn(mockResult);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证结果
        assertEquals(mockResult, result);
        // 验证调用了2次
        verify(springHelper, times(2)).request(anyString(), any(ObtainParamBo.class));
    }

    /**
     * 测试带重试的MySQL查询 - 两次都失败，使用默认值
     */
    @Test
    public void testObtainData_WithRetry_BothFail_UseDefaultValue() {
        // 启用重试
        config.setRetryEnabled(true);

        // 两次都返回null
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(null);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值
        assertEquals("default_value", result);
        // 验证调用了2次
        verify(springHelper, times(2)).request(anyString(), any(ObtainParamBo.class));
    }

    /**
     * 测试返回单条记录
     */
    @Test
    public void testObtainData_ReturnSingleRecord() {
        Map<String, Object> mockRecord = new HashMap<>();
        mockRecord.put("id", 1);
        mockRecord.put("name", "John");

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockRecord);

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertTrue(result instanceof Map);
        Map<String, Object> resultMap = (Map<String, Object>) result;
        assertEquals(1, resultMap.get("id"));
        assertEquals("John", resultMap.get("name"));
    }

    /**
     * 测试返回多条记录（List）
     */
    @Test
    public void testObtainData_ReturnMultipleRecords() {
        // 准备多条记录
        Map<String, Object> record1 = new HashMap<>();
        record1.put("id", 1);
        record1.put("name", "John");

        Map<String, Object> record2 = new HashMap<>();
        record2.put("id", 2);
        record2.put("name", "Jane");

        java.util.List<Map<String, Object>> mockRecords = Arrays.asList(record1, record2);

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockRecords);

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertTrue(result instanceof java.util.List);
        java.util.List<Map<String, Object>> resultList = (java.util.List<Map<String, Object>>) result;
        assertEquals(2, resultList.size());
    }

    /**
     * 测试返回基本类型（字符串）
     */
    @Test
    public void testObtainData_ReturnString() {
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn("string_result");

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals("string_result", result);
    }

    /**
     * 测试返回数字类型
     */
    @Test
    public void testObtainData_ReturnNumber() {
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(12345);

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals(12345, result);
    }

    /**
     * 测试提取单个输出参数
     */
    @Test
    public void testObtainData_WithSingleOutputParam() {
        // 配置输出参数
        config.setOutPutParams(Collections.singletonList("$.name"));

        // mock返回复杂对象
        JSONObject mockResult = new JSONObject();
        mockResult.put("id", 1);
        mockResult.put("name", "John");
        mockResult.put("email", "john@example.com");

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockResult);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证只返回提取的值
        assertEquals("John", result);
    }

    /**
     * 测试提取多个输出参数
     */
    @Test
    public void testObtainData_WithMultipleOutputParams() {
        // 配置多个输出参数
        config.setOutPutParams(Arrays.asList("$.id", "$.name"));

        // mock返回数据
        JSONObject mockResult = new JSONObject();
        mockResult.put("id", 1);
        mockResult.put("name", "John");
        mockResult.put("email", "john@example.com");

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockResult);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回Map
        assertTrue(result instanceof Map);
        Map<String, Object> resultMap = (Map<String, Object>) result;
        assertEquals(1, resultMap.get("id"));
        assertEquals("John", resultMap.get("name"));
        assertFalse(resultMap.containsKey("email")); // 不包含未配置的字段
    }

    /**
     * 测试嵌套对象的JsonPath提取
     */
    @Test
    public void testObtainData_WithNestedJsonPath() {
        // 配置嵌套的JsonPath
        config.setOutPutParams(Collections.singletonList("$.user.address.city"));

        // mock返回嵌套对象
        JSONObject mockResult = new JSONObject();
        JSONObject user = new JSONObject();
        JSONObject address = new JSONObject();
        address.put("city", "Beijing");
        address.put("street", "Main St");
        user.put("address", address);
        mockResult.put("user", user);

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockResult);

        // 执行测试
        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        // 验证提取嵌套值
        assertEquals("Beijing", result);
    }

    /**
     * 测试参数校验 - 配置为null
     */
    @Test(expected = IllegalArgumentException.class)
    public void testObtainData_NullConfig_ThrowException() {
        mysqlObtainDataTypeService.obtainData(null, params, "12345", "AIBANK");
    }

    /**
     * 测试复杂的SPEL表达式（联表查询）
     */
    @Test
    public void testObtainData_ComplexSpelExpression() {
        // 配置复杂的SPEL表达式
        config.setSpelExpression("@orderMapper.selectOrderWithUser(#uid, #bank)");

        // mock返回联表查询结果
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("orderId", "ORD123");
        mockResult.put("userId", "12345");
        mockResult.put("userName", "John");
        mockResult.put("orderAmount", 10000);

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(mockResult);

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals(mockResult, result);
    }

    /**
     * 测试聚合查询结果
     */
    @Test
    public void testObtainData_AggregationResult() {
        // 配置聚合查询
        config.setSpelExpression("@orderMapper.countOrdersByUser(#uid)");

        // mock返回聚合结果
        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(15); // 订单数量

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals(15, result);
    }

    /**
     * 测试返回布尔类型（存在性检查）
     */
    @Test
    public void testObtainData_ReturnBoolean() {
        // 配置存在性检查
        config.setSpelExpression("@userMapper.existsUser(#uid)");

        when(springHelper.request(anyString(), any(ObtainParamBo.class)))
                .thenReturn(true);

        Object result = mysqlObtainDataTypeService.obtainData(config, params, "12345", "AIBANK");

        assertEquals(true, result);
    }
}