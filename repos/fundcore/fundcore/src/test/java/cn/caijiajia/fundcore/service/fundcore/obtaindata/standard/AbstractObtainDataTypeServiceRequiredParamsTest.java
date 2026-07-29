package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.FeatureQueryApiAdaptor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * AbstractObtainDataTypeService 必需参数功能单元测试
 * 测试 requiredParams 配置的各种场景
 *
 * @author 黄士民
 * @date 2025/12/23
 */
@RunWith(MockitoJUnitRunner.class)
public class AbstractObtainDataTypeServiceRequiredParamsTest {

    @Mock
    private Configs configs;

    @Mock
    private StageOrderService stageOrderService;

    @Mock
    private SpringHelper springHelper;

    @Mock
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;

    private TestObtainDataTypeService testService;
    private DynamicObtainDataBo config;
    private ObtainParamBo params;

    /**
     * 测试用的具体实现类
     */
    private class TestObtainDataTypeService extends AbstractObtainDataTypeService {
        private int callCount = 0;
        private Object mockResult = "success_result";

        @Override
        public String supportType() {
            return "TEST";
        }

        @Override
        protected Object doObtainData(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo,
                                      String uid, String bank) {
            callCount++;
            return mockResult;
        }

        public int getCallCount() {
            return callCount;
        }

        public void resetCallCount() {
            this.callCount = 0;
        }

        public void setMockResult(Object result) {
            this.mockResult = result;
        }
    }

    @Before
    public void setUp() {
        testService = new TestObtainDataTypeService();
        testService.configs = configs;
        testService.stageOrderService = stageOrderService;
        testService.springHelper = springHelper;
        testService.featureQueryApiAdaptor = featureQueryApiAdaptor;

        // 准备基础配置
        config = DynamicObtainDataBo.builder()
                .obtainType("TEST")
                .defaultValue("default_value")
                .retryEnabled(false)
                .build();

        // 准备基础参数
        params = ObtainParamBo.builder()
                .uid("12345")
                .cardNo("6222021234567890")
                .bank("AIBANK")
                .orderNo("ORDER123")
                .assetId("ASSET456")
                .lendAmount(100000)
                .build();
    }

    /**
     * 测试场景1：未配置必需参数，正常执行取数
     */
    @Test
    public void testNoRequiredParams_NormalExecution() {
        // 不配置requiredParams
        config.setRequiredParams(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证正常执行
        assertEquals("success_result", result);
        assertEquals(1, testService.getCallCount());
    }

    /**
     * 测试场景2：配置必需参数为空列表，正常执行取数
     */
    @Test
    public void testEmptyRequiredParams_NormalExecution() {
        // 配置空的必需参数列表
        config.setRequiredParams(Collections.emptyList());

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证正常执行
        assertEquals("success_result", result);
        assertEquals(1, testService.getCallCount());
    }

    /**
     * 测试场景3：配置必需参数cardNo，参数存在，正常执行取数
     */
    @Test
    public void testRequiredParamCardNo_ParamExists_NormalExecution() {
        // 配置cardNo为必需参数
        config.setRequiredParams(Collections.singletonList("cardNo"));

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证正常执行
        assertEquals("success_result", result);
        assertEquals(1, testService.getCallCount());
    }

    /**
     * 测试场景4：配置必需参数cardNo，参数为null，直接返回默认值，不执行取数
     */
    @Test
    public void testRequiredParamCardNo_ParamIsNull_ReturnDefaultValue() {
        // 配置cardNo为必需参数
        config.setRequiredParams(Collections.singletonList("cardNo"));

        // cardNo设置为null
        params.setCardNo(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        // 验证ignoreFail被设置为true
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景5：配置必需参数cardNo，参数为空字符串，直接返回默认值
     */
    @Test
    public void testRequiredParamCardNo_ParamIsEmpty_ReturnDefaultValue() {
        // 配置cardNo为必需参数
        config.setRequiredParams(Collections.singletonList("cardNo"));

        // cardNo设置为空字符串
        params.setCardNo("");

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景6：配置必需参数cardNo，参数为空白字符串，直接返回默认值
     */
    @Test
    public void testRequiredParamCardNo_ParamIsBlank_ReturnDefaultValue() {
        // 配置cardNo为必需参数
        config.setRequiredParams(Collections.singletonList("cardNo"));

        // cardNo设置为空白字符串
        params.setCardNo("   ");

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景7：配置多个必需参数，所有参数都存在，正常执行
     */
    @Test
    public void testMultipleRequiredParams_AllExist_NormalExecution() {
        // 配置多个必需参数
        config.setRequiredParams(Arrays.asList("cardNo", "orderNo", "assetId"));

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证正常执行
        assertEquals("success_result", result);
        assertEquals(1, testService.getCallCount());
    }

    /**
     * 测试场景8：配置多个必需参数，其中一个参数缺失，返回默认值
     */
    @Test
    public void testMultipleRequiredParams_OneMissing_ReturnDefaultValue() {
        // 配置多个必需参数
        config.setRequiredParams(Arrays.asList("cardNo", "orderNo", "assetId"));

        // orderNo设置为null
        params.setOrderNo(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景9：配置必需参数，参数缺失且开启重试，不会重试
     */
    @Test
    public void testRequiredParamMissing_RetryEnabled_NoRetry() {
        // 配置cardNo为必需参数，并开启重试
        config.setRequiredParams(Collections.singletonList("cardNo"));
        config.setRetryEnabled(true);

        // cardNo设置为null
        params.setCardNo(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData（证明没有重试）
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景10：配置必需参数，参数存在但取数失败，会重试
     */
    @Test
    public void testRequiredParamExists_ObtainDataFails_WillRetry() {
        // 配置cardNo为必需参数，并开启重试
        config.setRequiredParams(Collections.singletonList("cardNo"));
        config.setRetryEnabled(true);

        // 第一次返回null，第二次返回成功
        testService.setMockResult(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证调用了2次（第一次返回null，触发重试）
        assertEquals(2, testService.getCallCount());
    }

    /**
     * 测试场景11：配置必需参数，参数缺失且没有默认值，返回null
     */
    @Test
    public void testRequiredParamMissing_NoDefaultValue_ReturnNull() {
        // 配置cardNo为必需参数，不设置默认值
        config.setRequiredParams(Collections.singletonList("cardNo"));
        config.setDefaultValue(null);

        // cardNo设置为null
        params.setCardNo(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回null，且没有调用doObtainData
        assertNull(result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景12：配置不存在的字段作为必需参数，返回默认值
     */
    @Test
    public void testRequiredParamNotExistField_ReturnDefaultValue() {
        // 配置一个不存在的字段作为必需参数
        config.setRequiredParams(Collections.singletonList("nonExistField"));

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData（因为字段不存在，视为参数缺失）
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景13：配置Integer类型的必需参数lendAmount，参数存在，正常执行
     */
    @Test
    public void testRequiredParamInteger_ParamExists_NormalExecution() {
        // 配置lendAmount为必需参数（Integer类型）
        config.setRequiredParams(Collections.singletonList("lendAmount"));

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证正常执行
        assertEquals("success_result", result);
        assertEquals(1, testService.getCallCount());
    }

    /**
     * 测试场景14：配置Integer类型的必需参数lendAmount，参数为null，返回默认值
     */
    @Test
    public void testRequiredParamInteger_ParamIsNull_ReturnDefaultValue() {
        // 配置lendAmount为必需参数
        config.setRequiredParams(Collections.singletonList("lendAmount"));

        // lendAmount设置为null
        params.setLendAmount(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景15：参数缺失场景下，其他取数异常不影响必需参数的处理
     */
    @Test
    public void testRequiredParamMissing_PriorToOtherExceptions() {
        // 配置cardNo为必需参数
        config.setRequiredParams(Collections.singletonList("cardNo"));

        // cardNo设置为null
        params.setCardNo(null);

        // 配置doObtainData会抛出异常（但不应该被调用）
        testService.setMockResult(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景16：ObtainParamBo为null时的处理
     */
    @Test
    public void testRequiredParam_ObtainParamBoIsNull_ReturnDefaultValue() {
        // 配置cardNo为必需参数
        config.setRequiredParams(Collections.singletonList("cardNo"));

        // ObtainParamBo设置为null
        Object result = testService.obtainData(config, null, "12345", "AIBANK");

        // 验证返回默认值，且没有调用doObtainData
        assertEquals("default_value", result);
        assertEquals(0, testService.getCallCount());
        assertTrue(config.isIgnoreFail());
    }

    /**
     * 测试场景17：配置必需参数，参数存在但取数返回null，会使用默认值
     */
    @Test
    public void testRequiredParamExists_ObtainDataReturnsNull_UseDefaultValue() {
        // 配置cardNo为必需参数，不开启重试
        config.setRequiredParams(Collections.singletonList("cardNo"));
        config.setRetryEnabled(false);

        // doObtainData返回null
        testService.setMockResult(null);

        Object result = testService.obtainData(config, params, "12345", "AIBANK");

        // 验证调用了doObtainData，但由于返回null，使用默认值
        assertEquals("default_value", result);
        assertEquals(1, testService.getCallCount());
    }

    /**
     * 测试场景18：测试ignoreFail标志只在参数缺失时设置
     */
    @Test
    public void testIgnoreFail_OnlySetWhenParamMissing() {
        // 场景1：参数存在，ignoreFail应该保持原值
        config.setRequiredParams(Collections.singletonList("cardNo"));
        config.setIgnoreFail(false);

        testService.obtainData(config, params, "12345", "AIBANK");
        assertFalse(config.isIgnoreFail()); // 应该保持false

        // 场景2：参数缺失，ignoreFail应该被设置为true
        testService.resetCallCount();
        params.setCardNo(null);

        testService.obtainData(config, params, "12345", "AIBANK");
        assertTrue(config.isIgnoreFail()); // 应该被设置为true
    }
}
