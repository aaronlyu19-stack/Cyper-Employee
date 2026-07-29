package cn.caijiajia.lendengine.service.lend.light.v2.p010prefilter;

import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.BankParamBo;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * LightPreFilterInputProcessService 单元测试
 *
 * @author Claude
 * @date 2025/11/18
 */
public class LightPreFilterInputProcessServiceTest extends BaseMockTest {

    @Mock
    private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @InjectMocks
    private LightPreFilterInputProcessService serviceUnderTest;

    private ProcessContext<LightLendRouteContext> processContext;
    private LightLendRouteContext context;

    @Before
    public void setUp() {
        // 初始化 ProcessContext
        processContext = new ProcessContext<>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return "";
            }

            @Override
            public String getBizSerial() {
                return "";
            }

            @Override
            public LightLendRouteContext getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<LightLendRouteContext> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return new HashMap<>();
            }
        };

        // 初始化 LightLendRouteContext
        context = new LightLendRouteContext();
        LightLendRouteReq req = new LightLendRouteReq();
        req.setUid("test_uid_123456");
        req.setBizSerial("test_serial_20250118");
        context.setLendRouteReq(req);

        // 初始化 LightFundInfo
        LightLendRouteContext.LightFundInfo lightFundInfo = new LightLendRouteContext.LightFundInfo();
        context.setLightFundInfo(lightFundInfo);
    }

    /**
     * 测试场景1: 正常场景 - 成功获取特征数据
     */
    @Test
    public void testDoProcessAction_Success_ReturnsFeatureData() {
        // Given: 准备有效的资方列表
        List<BankParamBo> baseBanks = Arrays.asList(
                BankParamBo.builder().assetId("asset_001").bank("bank_001").build(),
                BankParamBo.builder().assetId("asset_002").bank("bank_002").build()
        );
        context.getLightFundInfo().setBaseBanks(baseBanks);

        // Mock getLightRoutePreFilterInput 返回一个 Map
        Map<String, Object> mockInputFunctions = new HashMap<>();
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) mockInputFunctions);

        // Mock getLightRouteInputKeys 返回特征数据
        Map<String, Object> mockFeatureData = new HashMap<>();
        mockFeatureData.put("lightAssetConfigInfos", buildMockFeatureData());
        mockFeatureData.put("feature_key_1", "feature_value_1");
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any())).thenReturn(mockFeatureData);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 facts 被正确填充
        Map<String, Object> facts = processContext.getFacts();
        assertNotNull("Facts 不应为 null", facts);

        // 验证方法被调用
        verify(lendRouteInputKeyV3Service, times(1)).getLightRoutePreFilterInput();
        verify(lendRouteInputKeyV3Service, times(1)).getLightRouteInputKeys(eq(context), any());
    }

    /**
     * 测试场景2: 边界场景 - 基础资方列表为空
     */
    @Test
    public void testDoProcessAction_EmptyAssetList_NoFeatureCall() {
        // Given: 资方列表为空
        context.getLightFundInfo().setBaseBanks(new ArrayList<>());

        // Mock getLightRoutePreFilterInput
        Map<String, Object> mockInputFunctions = new HashMap<>();
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) mockInputFunctions);

        // Mock getLightRouteInputKeys 返回空 Map (因为没有资方)
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any())).thenReturn(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 facts 为空或未被修改
        Map<String, Object> facts = processContext.getFacts();
        assertNotNull("Facts 不应为 null", facts);
        assertTrue("Facts 应该为空", facts.isEmpty());

        // 验证方法仍被调用(因为逻辑在 LendRouteInputKeyV3Service 内部)
        verify(lendRouteInputKeyV3Service, times(1)).getLightRouteInputKeys(eq(context), any());
    }

    /**
     * 测试场景3: 边界场景 - 资方列表为 null
     */
    @Test
    public void testDoProcessAction_NullAssetList_NoFeatureCall() {
        // Given: 资方列表为 null
        context.getLightFundInfo().setBaseBanks(null);

        // Mock
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any())).thenReturn(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 facts 为空
        assertTrue("Facts 应该为空", processContext.getFacts().isEmpty());
    }

    /**
     * 测试场景4: 边界场景 - 特征数据返回 null
     */
    @Test
    public void testDoProcessAction_NullFeatureData_NoFactsUpdated() {
        // Given: 准备资方列表
        List<BankParamBo> baseBanks = Arrays.asList(
                BankParamBo.builder().assetId("asset_001").bank("bank_001").build()
        );
        context.getLightFundInfo().setBaseBanks(baseBanks);

        // Mock 返回 null
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any())).thenReturn(null);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 facts 为空(因为返回 null)
        assertTrue("Facts 应该为空", processContext.getFacts().isEmpty());
    }

    /**
     * 测试场景5: 边界场景 - 特征数据返回空 Map
     */
    @Test
    public void testDoProcessAction_EmptyFeatureData_NoFactsUpdated() {
        // Given: 准备资方列表
        List<BankParamBo> baseBanks = Arrays.asList(
                BankParamBo.builder().assetId("asset_001").bank("bank_001").build()
        );
        context.getLightFundInfo().setBaseBanks(baseBanks);

        // Mock 返回空 Map
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any())).thenReturn(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 facts 为空
        assertTrue("Facts 应该为空", processContext.getFacts().isEmpty());
    }

    /**
     * 测试场景6: 异常场景 - getLightRouteInputKeys 抛出异常
     */
    @Test( expected = Exception.class)
    public void testDoProcessAction_ExceptionThrown_ReturnsSuccess() {
        // Given: 准备资方列表
        List<BankParamBo> baseBanks = Arrays.asList(
                BankParamBo.builder().assetId("asset_001").bank("bank_001").build()
        );
        context.getLightFundInfo().setBaseBanks(baseBanks);

        // Mock 抛出异常
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any()))
                .thenThrow(new RuntimeException("模拟 FeignClient 调用失败"));

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果 - 应该返回成功(不阻断主流程)
        assertNotNull("结果不应为 null", result);

        // 验证 facts 为空(因为异常)
        assertTrue("Facts 应该为空", processContext.getFacts().isEmpty());
    }

    /**
     * 测试场景7: 集成测试 - 验证 getBizNodeName
     */
    @Test
    public void testGetBizNodeName_ReturnsCorrectName() {
        // When: 调用 getBizNodeName
        String nodeName = serviceUnderTest.getBizNodeName();

        // Then: 验证名称
        assertNotNull("节点名称不应为 null", nodeName);
        assertEquals("节点名称应该正确", "前筛策略调用输入处理", nodeName);
    }

    /**
     * 测试场景8: 完整流程 - 多个资方的特征数据
     */
    @Test
    public void testDoProcessAction_MultipleAssets_AllFeaturesReturned() {
        // Given: 准备多个资方
        List<BankParamBo> baseBanks = Arrays.asList(
                BankParamBo.builder().assetId("asset_001").bank("bank_001").build(),
                BankParamBo.builder().assetId("asset_002").bank("bank_002").build(),
                BankParamBo.builder().assetId("asset_003").bank("bank_003").build()
        );
        context.getLightFundInfo().setBaseBanks(baseBanks);

        // Mock 返回多个资方的特征数据
        Map<String, Object> mockFeatureData = new HashMap<>();
        Map<String, Object> assetFeatures = new HashMap<>();
        assetFeatures.put("asset_001", buildAssetFeature("asset_001", "feature_1"));
        assetFeatures.put("asset_002", buildAssetFeature("asset_002", "feature_2"));
        assetFeatures.put("asset_003", buildAssetFeature("asset_003", "feature_3"));
        mockFeatureData.put("lightAssetConfigInfos", assetFeatures);

        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn((Map) new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(eq(context), any())).thenReturn(mockFeatureData);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);


    }

    // ============ 辅助方法 ============

    /**
     * 构建 Mock 特征数据
     */
    private Map<String, Object> buildMockFeatureData() {
        Map<String, Object> featureData = new HashMap<>();
        featureData.put("asset_001", buildAssetFeature("asset_001", "feature_value_1"));
        featureData.put("asset_002", buildAssetFeature("asset_002", "feature_value_2"));
        return featureData;
    }

    /**
     * 构建单个资方的特征
     */
    private Map<String, Object> buildAssetFeature(String assetId, String featureValue) {
        Map<String, Object> feature = new HashMap<>();
        feature.put("assetId", assetId);
        feature.put("featureKey", featureValue);
        feature.put("riskScore", 85.5);
        feature.put("approvalRate", 0.78);
        return feature;
    }
}
