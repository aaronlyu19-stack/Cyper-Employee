package cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad;

import cn.caijiajia.bankgateway.common.constant.AdmissionResult;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.service.lend.light.LightLendParamService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.PRE_LOAN_ACCEPT_CREDIT_ASSET_ID_LIST;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * LightPreLoanAssetAccessService 单元测试
 * 测试轻资产预借款资方撞库功能
 *
 * @author 张能华
 * @date 2025/11/19
 */
public class LightPreLoanAssetAccessServiceTest extends BaseMockTest {

    @Mock
    private LightLendParamService lendParamService;

    @InjectMocks
    private LightPreLoanAssetAccessService serviceUnderTest;

    private ProcessContext<LightLendRouteContext> processContext;
    private LightLendRouteContext context;
    private Map<String, Object> factsMap;

    @Before
    public void setUp() {
        // 初始化 Facts Map
        factsMap = new HashMap<>();

        // 初始化 ProcessContext (使用匿名内部类模拟)
        processContext = new ProcessContext<LightLendRouteContext>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return true;
            }

            @Override
            public String getBizKey() {
                return "test_biz_key";
            }

            @Override
            public String getBizSerial() {
                return "test_serial_20251119";
            }

            @Override
            public LightLendRouteContext getRequestParam() {
                return context;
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
            public void addFact(String key, Object value) {
                factsMap.put(key, value);
            }

            @Override
            public void addFacts(Map<String, Object> facts) {
                factsMap.putAll(facts);
            }

            @Override
            public Map<String, Object> getFacts() {
                return factsMap;
            }
        };

        // 初始化 LightLendRouteContext
        context = new LightLendRouteContext();
        LightLendRouteReq req = new LightLendRouteReq();
        req.setUid("test_uid_123456");
        req.setBizSerial("test_serial_20251119");
        context.setLendRouteReq(req);

        // 初始化 LightFundInfo
        LightLendRouteContext.LightFundInfo lightFundInfo = new LightLendRouteContext.LightFundInfo();
        context.setLightFundInfo(lightFundInfo);

        // 初始化资方与银行映射
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put("asset_001", "bank_001");
        fundsAssetBankMap.put("asset_002", "bank_002");
        fundsAssetBankMap.put("asset_003", "bank_003");
        context.setFundsAssetBankMap(fundsAssetBankMap);
    }

    /**
     * 测试场景1: 正常场景 - 所有资方撞库通过（所有资方都需要撞库）
     */
    @Test
    public void testDoProcessAction_AllAssetsPass_AllAddedToResult() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002", "asset_003"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        assetNeedCreditAccessMap.put("asset_003", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回所有通过 (返回 PASS)
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_002", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_003", AdmissionResult.PASS.name());

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 processAfterPreLoanAdmission 没有被过滤
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有3个资方通过", 3, remainingAssets.size());
        assertTrue("应包含 asset_001", remainingAssets.contains("asset_001"));
        assertTrue("应包含 asset_002", remainingAssets.contains("asset_002"));
        assertTrue("应包含 asset_003", remainingAssets.contains("asset_003"));

        // 验证 Facts 中设置了 PRE_LOAN_AD_RESULT_NOT_EMPTY 标志
        Boolean preLoanAdResultNotEmpty = (Boolean) factsMap.get(BizFlowConstants.PRE_LOAN_AD_RESULT_NOT_EMPTY);
        assertTrue("预借款准入结果非空标志应该为 true", preLoanAdResultNotEmpty);

        // 验证方法被调用
        verify(lendParamService, times(1)).queryCreditAccessByBankList(anyList(), eq("test_uid_123456"), eq("test_serial_20251119"));
    }

    /**
     * 测试场景2: 正常场景 - 部分资方撞库未通过
     */
    @Test
    public void testDoProcessAction_PartialAssetsUnpass_OnlyPassedAdded() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002", "asset_003"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        assetNeedCreditAccessMap.put("asset_003", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回部分通过 (bank_002 返回 UNPASS)
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_002", AdmissionResult.UNPASS.name());  // 未通过
        mockCreditAccessResult.put("bank_003", AdmissionResult.PASS.name());

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 processAfterPreLoanAdmission 被正确过滤（应该只有 asset_001 和 asset_003）
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方通过", 2, remainingAssets.size());
        assertTrue("应包含 asset_001", remainingAssets.contains("asset_001"));
        assertFalse("不应包含 asset_002", remainingAssets.contains("asset_002"));
        assertTrue("应包含 asset_003", remainingAssets.contains("asset_003"));
    }

    /**
     * 测试场景3: 边界场景 - 所有资方撞库未通过
     */
    @Test
    public void testDoProcessAction_AllAssetsUnpass_EmptyResult() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回所有未通过
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.UNPASS.name());
        mockCreditAccessResult.put("bank_002", AdmissionResult.UNPASS.name());

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 processAfterPreLoanAdmission 被清空
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertTrue("撞库通过资方列表应该为空", remainingAssets.isEmpty());

        // 验证 Facts 中没有设置 PRE_LOAN_AD_RESULT_NOT_EMPTY 标志
        Boolean preLoanAdResultNotEmpty = (Boolean) factsMap.get(BizFlowConstants.PRE_LOAN_AD_RESULT_NOT_EMPTY);
        assertNull("预借款准入结果非空标志应该为 null", preLoanAdResultNotEmpty);
    }

    /**
     * 测试场景4: 边界场景 - 预借款准入后资方列表为空
     */
    @Test
    public void testDoProcessAction_EmptyPreLoanAdmission_NoProcessing() {
        // Given: 预借款准入后资方列表为空
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(new ArrayList<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证撞库接口未被调用
        verify(lendParamService, never()).queryCreditAccessByBankList(anyList(), anyString(), anyString());

        // 验证 Facts 中没有存储撞库结果
        assertFalse("Facts 不应包含撞库结果", factsMap.containsKey(PRE_LOAN_ACCEPT_CREDIT_ASSET_ID_LIST));
    }

    /**
     * 测试场景5: 边界场景 - 预借款准入后资方列表为 null
     */
    @Test
    public void testDoProcessAction_NullPreLoanAdmission_NoProcessing() {
        // Given: 预借款准入后资方列表为 null
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(null);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证撞库接口未被调用
        verify(lendParamService, never()).queryCreditAccessByBankList(anyList(), anyString(), anyString());

        // 验证 Facts 中没有存储撞库结果
        assertFalse("Facts 不应包含撞库结果", factsMap.containsKey(PRE_LOAN_ACCEPT_CREDIT_ASSET_ID_LIST));
    }

    /**
     * 测试场景6: 边界场景 - 撞库接口返回 null (默认放行)
     */
    @Test
    public void testDoProcessAction_CreditAccessReturnsNull_AllAssetsPass() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回 null (默认放行)
        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(null);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证所有资方都通过 (默认放行)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方通过", 2, remainingAssets.size());
        assertTrue("应包含 asset_001", remainingAssets.contains("asset_001"));
        assertTrue("应包含 asset_002", remainingAssets.contains("asset_002"));
    }

    /**
     * 测试场景7: 边界场景 - 撞库接口返回空 Map (默认放行)
     */
    @Test
    public void testDoProcessAction_CreditAccessReturnsEmpty_AllAssetsPass() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回空 Map
        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证所有资方都通过 (默认放行)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方通过", 2, remainingAssets.size());
    }

    /**
     * 测试场景8: 边界场景 - 部分银行未返回撞库结果 (默认放行)
     */
    @Test
    public void testDoProcessAction_PartialBanksNoResult_DefaultPass() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002", "asset_003"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        assetNeedCreditAccessMap.put("asset_003", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口只返回部分银行的结果 (bank_003 未返回)
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_002", AdmissionResult.UNPASS.name());
        // bank_003 未返回结果

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 asset_001 和 asset_003 通过 (bank_003 未返回结果,默认放行)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方通过", 2, remainingAssets.size());
        assertTrue("应包含 asset_001", remainingAssets.contains("asset_001"));
        assertFalse("不应包含 asset_002", remainingAssets.contains("asset_002"));
        assertTrue("应包含 asset_003 (默认放行)", remainingAssets.contains("asset_003"));
    }

    /**
     * 测试场景9: 边界场景 - 资方与银行映射关系为空
     */
    @Test
    public void testDoProcessAction_EmptyAssetBankMap_NoProcessing() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = Arrays.asList("asset_001", "asset_002");
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置空的资方与银行映射
        context.setFundsAssetBankMap(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证撞库接口未被调用 (因为无法分组)
        verify(lendParamService, never()).queryCreditAccessByBankList(anyList(), anyString(), anyString());
    }

    /**
     * 测试场景10: 边界场景 - 部分资方在映射中找不到银行编码
     */
    @Test
    public void testDoProcessAction_PartialAssetsMissingBankCode_OnlyMappedProcessed() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = Arrays.asList("asset_001", "asset_002", "asset_999");
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // asset_999 在映射中不存在

        // Mock 撞库接口返回结果 (只会调用 bank_001 和 bank_002)
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_002", AdmissionResult.PASS.name());

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证只有 asset_001 和 asset_002 通过 (asset_999 被忽略)
        List<String> acceptedAssets = (List<String>) factsMap.get(PRE_LOAN_ACCEPT_CREDIT_ASSET_ID_LIST);
        assertNotNull("撞库通过资方列表不应为 null", acceptedAssets);
        assertEquals("应该有2个资方通过", 2, acceptedAssets.size());
        assertTrue("应包含 asset_001", acceptedAssets.contains("asset_001"));
        assertTrue("应包含 asset_002", acceptedAssets.contains("asset_002"));
        assertFalse("不应包含 asset_999", acceptedAssets.contains("asset_999"));
    }

    /**
     * 测试场景11: 集成测试 - 验证 getBizNodeName
     */
    @Test
    public void testGetBizNodeName_ReturnsCorrectName() {
        // When: 调用 getBizNodeName
        String nodeName = serviceUnderTest.getBizNodeName();

        // Then: 验证名称
        assertNotNull("节点名称不应为 null", nodeName);
        assertEquals("节点名称应该正确", "轻资产预借款资方撞库", nodeName);
    }

    /**
     * 测试场景12: 异常场景 - 撞库接口抛出异常（默认放行）
     * 优化后：撞库接口异常时，不再向上传播异常，而是返回空Map，触发默认放行逻辑
     */
    @Test
    public void testDoProcessAction_CreditAccessThrowsException_DefaultPass() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = Arrays.asList("asset_001", "asset_002");
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // Mock 撞库接口返回空Map（模拟异常后的容错处理）
        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证所有资方都通过（异常场景默认放行）
        List<String> acceptedAssets = (List<String>) factsMap.get(PRE_LOAN_ACCEPT_CREDIT_ASSET_ID_LIST);
        assertNotNull("撞库通过资方列表不应为 null", acceptedAssets);
        assertEquals("异常场景应默认放行所有资方", 2, acceptedAssets.size());
        assertTrue("应包含 asset_001", acceptedAssets.contains("asset_001"));
        assertTrue("应包含 asset_002", acceptedAssets.contains("asset_002"));
    }

    /**
     * 测试场景13: 复杂场景 - 多个资方映射到同一个银行
     */
    @Test
    public void testDoProcessAction_MultipleAssetsSameBank_AllProcessedTogether() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002", "asset_003"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置 asset_001 和 asset_002 映射到同一个银行
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put("asset_001", "bank_001");
        fundsAssetBankMap.put("asset_002", "bank_001");  // 同一个银行
        fundsAssetBankMap.put("asset_003", "bank_003");
        context.setFundsAssetBankMap(fundsAssetBankMap);

        // 设置所有资方都需要撞库
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);
        assetNeedCreditAccessMap.put("asset_002", true);
        assetNeedCreditAccessMap.put("asset_003", true);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回结果
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_003", AdmissionResult.UNPASS.name());

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 asset_001 和 asset_002 都通过 (bank_001 通过)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方通过", 2, remainingAssets.size());
        assertTrue("应包含 asset_001", remainingAssets.contains("asset_001"));
        assertTrue("应包含 asset_002", remainingAssets.contains("asset_002"));
        assertFalse("不应包含 asset_003", remainingAssets.contains("asset_003"));
    }

    /**
     * 测试场景14: 复杂场景 - 部分资方需要撞库,部分不需要
     */
    @Test
    public void testDoProcessAction_MixedCreditAccessNeeds_OnlyNeededChecked() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002", "asset_003"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // 设置部分资方需要撞库,部分不需要
        Map<String, Boolean> assetNeedCreditAccessMap = new HashMap<>();
        assetNeedCreditAccessMap.put("asset_001", true);   // 需要撞库
        assetNeedCreditAccessMap.put("asset_002", false);  // 不需要撞库
        assetNeedCreditAccessMap.put("asset_003", true);   // 需要撞库
        context.getLightFundInfo().setAssetNeedCreditAccessMap(assetNeedCreditAccessMap);

        // Mock 撞库接口返回结果(只会调用需要撞库的银行)
        Map<String, String> mockCreditAccessResult = new HashMap<>();
        mockCreditAccessResult.put("bank_001", AdmissionResult.PASS.name());
        mockCreditAccessResult.put("bank_003", AdmissionResult.UNPASS.name());
        // bank_002 不会被调用,因为 asset_002 不需要撞库

        when(lendParamService.queryCreditAccessByBankList(anyList(), anyString(), anyString()))
                .thenReturn(mockCreditAccessResult);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证 asset_001 和 asset_002 通过(asset_002 不需要撞库,直接保留)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方通过", 2, remainingAssets.size());
        assertTrue("应包含 asset_001", remainingAssets.contains("asset_001"));
        assertTrue("应包含 asset_002(不需要撞库)", remainingAssets.contains("asset_002"));
        assertFalse("不应包含 asset_003", remainingAssets.contains("asset_003"));
    }

    /**
     * 测试场景15: 边界场景 - assetNeedCreditAccessMap 为 null
     */
    @Test
    public void testDoProcessAction_NullAssetNeedCreditAccessMap_NoProcessing() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // assetNeedCreditAccessMap 为 null
        context.getLightFundInfo().setAssetNeedCreditAccessMap(null);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证撞库接口未被调用(因为没有资方需要撞库)
        verify(lendParamService, never()).queryCreditAccessByBankList(anyList(), anyString(), anyString());

        // 验证所有资方都保留(因为不需要撞库检查)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方", 2, remainingAssets.size());
    }

    /**
     * 测试场景16: 边界场景 - assetNeedCreditAccessMap 为空Map
     */
    @Test
    public void testDoProcessAction_EmptyAssetNeedCreditAccessMap_NoProcessing() {
        // Given: 准备预借款准入后的资方列表
        List<String> processAfterPreLoanAdmission = new ArrayList<>(Arrays.asList("asset_001", "asset_002"));
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(processAfterPreLoanAdmission);

        // assetNeedCreditAccessMap 为空Map
        context.getLightFundInfo().setAssetNeedCreditAccessMap(new HashMap<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证撞库接口未被调用(因为没有资方需要撞库)
        verify(lendParamService, never()).queryCreditAccessByBankList(anyList(), anyString(), anyString());

        // 验证所有资方都保留(因为不需要撞库检查)
        List<String> remainingAssets = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", remainingAssets);
        assertEquals("应该有2个资方", 2, remainingAssets.size());
    }
}
