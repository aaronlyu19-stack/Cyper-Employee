package cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad;

import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.*;

import static org.junit.Assert.*;

/**
 * LightPreLoanAdPostProcessService 单元测试
 * 测试轻资产路由预借款准入后置处理功能
 *
 * @author 付晓飞
 * @date 2022/10/10
 */
public class LightPreLoanAdPostProcessServiceTest extends BaseMockTest {

    @InjectMocks
    private LightPreLoanAdPostProcessService serviceUnderTest;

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
                return "test_serial_20221010";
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
        req.setBizSerial("test_serial_20221010");
        req.setTraceSerial("test_trace_serial_123");
        context.setLendRouteReq(req);

        // 初始化 LightFundInfo
        LightLendRouteContext.LightFundInfo lightFundInfo = new LightLendRouteContext.LightFundInfo();
        lightFundInfo.setRejectNoList(new ArrayList<>());
        lightFundInfo.setRejectReasonList(new ArrayList<>());
        context.setLightFundInfo(lightFundInfo);
    }

    /**
     * 测试场景1: 正常场景 - 所有资方准入通过
     */
    @Test
    public void testDoProcessAction_AllAssetsPass_SuccessfullyAdded() {
        // Given: 准备预借款准入结果(所有资方通过)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(buildAdmissionResult("asset_002", "YES", null, null, 0));
        admissionResults.add(buildAdmissionResult("asset_003", "YES", null, null, 1));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证通过准入的资方列表
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", processAfterPreLoanAdmission);
        assertEquals("应该有3个资方通过", 3, processAfterPreLoanAdmission.size());
        assertTrue("应包含 asset_001", processAfterPreLoanAdmission.contains("asset_001"));
        assertTrue("应包含 asset_002", processAfterPreLoanAdmission.contains("asset_002"));
        assertTrue("应包含 asset_003", processAfterPreLoanAdmission.contains("asset_003"));

        // 验证 Facts 中存储的资方列表字符串
        String acceptBankNameListStr = (String) factsMap.get(BizFlowConstants.FACTS_ACCEPT_BANK_NAME_LIST_STR);
        assertNotNull("资方列表字符串不应为 null", acceptBankNameListStr);
        assertTrue("字符串应包含 asset_001", acceptBankNameListStr.contains("asset_001"));
        assertTrue("字符串应包含 asset_002", acceptBankNameListStr.contains("asset_002"));
        assertTrue("字符串应包含 asset_003", acceptBankNameListStr.contains("asset_003"));

        // 验证撞库标记
        Map<String, Boolean> assetNeedCreditAccessMap = context.getLightFundInfo().getAssetNeedCreditAccessMap();
        assertNotNull("撞库标记Map不应为 null", assetNeedCreditAccessMap);
        assertTrue("asset_001 需要撞库", assetNeedCreditAccessMap.get("asset_001"));
        assertFalse("asset_002 不需要撞库", assetNeedCreditAccessMap.get("asset_002"));
        assertTrue("asset_003 需要撞库", assetNeedCreditAccessMap.get("asset_003"));
    }

    /**
     * 测试场景2: 正常场景 - 部分资方准入未通过
     */
    @Test
    public void testDoProcessAction_PartialAssetsReject_OnlyPassedAdded() {
        // Given: 准备预借款准入结果(部分资方未通过)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(buildAdmissionResult("asset_002", "NO",
            Arrays.asList("REJECT_001"), Arrays.asList("额度不足"), 0));
        admissionResults.add(buildAdmissionResult("asset_003", "YES", null, null, 1));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证通过准入的资方列表(只有 asset_001 和 asset_003)
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", processAfterPreLoanAdmission);
        assertEquals("应该有2个资方通过", 2, processAfterPreLoanAdmission.size());
        assertTrue("应包含 asset_001", processAfterPreLoanAdmission.contains("asset_001"));
        assertFalse("不应包含 asset_002", processAfterPreLoanAdmission.contains("asset_002"));
        assertTrue("应包含 asset_003", processAfterPreLoanAdmission.contains("asset_003"));

        // 验证拒绝信息被记录
        List<String> rejectNoList = context.getLightFundInfo().getRejectNoList();
        List<String> rejectReasonList = context.getLightFundInfo().getRejectReasonList();
        assertNotNull("拒绝码列表不应为 null", rejectNoList);
        assertNotNull("拒绝原因列表不应为 null", rejectReasonList);
        assertTrue("应包含拒绝码 REJECT_001", rejectNoList.contains("REJECT_001"));
        assertTrue("应包含拒绝原因", rejectReasonList.contains("额度不足"));

        // 验证过滤日志
        assertNotNull("过滤日志不应为 null", context.getLightFundInfo().getFilterLog());
        assertFalse("过滤日志不应为空", context.getLightFundInfo().getFilterLog().isEmpty());
    }

    /**
     * 测试场景3: 边界场景 - 所有资方准入未通过
     */
    @Test
    public void testDoProcessAction_AllAssetsReject_EmptyResult() {
        // Given: 准备预借款准入结果(所有资方未通过)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "NO",
            Arrays.asList("REJECT_001"), Arrays.asList("风险拒绝"), 0));
        admissionResults.add(buildAdmissionResult("asset_002", "NO",
            Arrays.asList("REJECT_002"), Arrays.asList("额度不足"), 0));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证通过准入的资方列表为空
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertTrue("准入后资方列表应该为空",
            processAfterPreLoanAdmission == null || processAfterPreLoanAdmission.isEmpty());

        // 验证 Facts 中没有存储资方列表字符串
        assertFalse("Facts 不应包含资方列表字符串",
            factsMap.containsKey(BizFlowConstants.FACTS_ACCEPT_BANK_NAME_LIST_STR));

        // 验证拒绝信息被记录
        List<String> rejectNoList = context.getLightFundInfo().getRejectNoList();
        List<String> rejectReasonList = context.getLightFundInfo().getRejectReasonList();
        assertEquals("应该记录2个拒绝码", 2, rejectNoList.size());
        assertEquals("应该记录2个拒绝原因", 2, rejectReasonList.size());
    }

    /**
     * 测试场景4: 边界场景 - 准入结果为空
     */
    @Test
    public void testDoProcessAction_EmptyAdmissionResult_SkipProcessing() {
        // Given: Facts 中准入结果为空
        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, null);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证没有处理任何资方
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertTrue("准入后资方列表应该为空",
            processAfterPreLoanAdmission == null || processAfterPreLoanAdmission.isEmpty());

        // 验证 Facts 中没有存储资方列表
        assertFalse("Facts 不应包含资方列表字符串",
            factsMap.containsKey(BizFlowConstants.FACTS_ACCEPT_BANK_NAME_LIST_STR));
    }

    /**
     * 测试场景5: 边界场景 - 准入结果列表为空
     */
    @Test
    public void testDoProcessAction_EmptyAdmissionResultList_SkipProcessing() {
        // Given: Facts 中准入结果列表为空
        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, new ArrayList<>());

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证没有处理任何资方
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertTrue("准入后资方列表应该为空",
            processAfterPreLoanAdmission == null || processAfterPreLoanAdmission.isEmpty());
    }

    /**
     * 测试场景6: 边界场景 - 资方ID为空
     */
    @Test
    public void testDoProcessAction_EmptyAssetId_Filtered() {
        // Given: 准备准入结果(包含空 assetId)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(buildAdmissionResult("", "YES", null, null, 0));  // 空 assetId
        admissionResults.add(buildAdmissionResult("asset_003", "YES", null, null, 1));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证只有有效的资方被添加
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", processAfterPreLoanAdmission);
        assertEquals("应该有2个资方通过", 2, processAfterPreLoanAdmission.size());
        assertTrue("应包含 asset_001", processAfterPreLoanAdmission.contains("asset_001"));
        assertTrue("应包含 asset_003", processAfterPreLoanAdmission.contains("asset_003"));
        assertFalse("不应包含空字符串", processAfterPreLoanAdmission.contains(""));
    }

    /**
     * 测试场景7: 边界场景 - 准入结果包含 null 元素
     */
    @Test
    public void testDoProcessAction_NullElementInResult_Filtered() {
        // Given: 准备准入结果(包含 null 元素)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(null);  // null 元素
        admissionResults.add(buildAdmissionResult("asset_003", "YES", null, null, 0));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证只有有效的资方被添加
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", processAfterPreLoanAdmission);
        assertEquals("应该有2个资方通过", 2, processAfterPreLoanAdmission.size());
        assertTrue("应包含 asset_001", processAfterPreLoanAdmission.contains("asset_001"));
        assertTrue("应包含 asset_003", processAfterPreLoanAdmission.contains("asset_003"));
    }

    /**
     * 测试场景8: 边界场景 - 拒绝信息为空
     */
    @Test
    public void testDoProcessAction_EmptyRejectInfo_UseDefaultValues() {
        // Given: 准备准入结果(拒绝信息为空)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(buildAdmissionResult("asset_002", "NO", null, null, 0));  // 拒绝信息为 null
        admissionResults.add(buildAdmissionResult("asset_003", "NO",
            new ArrayList<>(), new ArrayList<>(), 0));  // 拒绝信息为空列表

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证只有 asset_001 通过
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", processAfterPreLoanAdmission);
        assertEquals("应该有1个资方通过", 1, processAfterPreLoanAdmission.size());
        assertTrue("应包含 asset_001", processAfterPreLoanAdmission.contains("asset_001"));

        // 验证拒绝信息列表为空(因为拒绝信息本身为空)
        List<String> rejectNoList = context.getLightFundInfo().getRejectNoList();
        List<String> rejectReasonList = context.getLightFundInfo().getRejectReasonList();
        assertNotNull("拒绝码列表不应为 null", rejectNoList);
        assertNotNull("拒绝原因列表不应为 null", rejectReasonList);
        assertTrue("拒绝码列表应该为空", rejectNoList.isEmpty());
        assertTrue("拒绝原因列表应该为空", rejectReasonList.isEmpty());
    }

    /**
     * 测试场景9: 复杂场景 - 混合多种情况
     */
    @Test
    public void testDoProcessAction_ComplexScenario_CorrectlyProcessed() {
        // Given: 准备复杂的准入结果(混合通过、拒绝、null、空ID)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(null);  // null 元素
        admissionResults.add(buildAdmissionResult("asset_002", "NO",
            Arrays.asList("REJECT_001"), Arrays.asList("风险拒绝"), 0));
        admissionResults.add(buildAdmissionResult("", "YES", null, null, 0));  // 空 ID
        admissionResults.add(buildAdmissionResult("asset_003", "YES", null, null, 1));
        admissionResults.add(buildAdmissionResult("asset_004", "NO",
            Arrays.asList("REJECT_002"), Arrays.asList("额度不足"), 0));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证只有有效且通过的资方被添加
        List<String> processAfterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("准入后资方列表不应为 null", processAfterPreLoanAdmission);
        assertEquals("应该有2个资方通过", 2, processAfterPreLoanAdmission.size());
        assertTrue("应包含 asset_001", processAfterPreLoanAdmission.contains("asset_001"));
        assertTrue("应包含 asset_003", processAfterPreLoanAdmission.contains("asset_003"));

        // 验证拒绝信息被正确记录
        List<String> rejectNoList = context.getLightFundInfo().getRejectNoList();
        List<String> rejectReasonList = context.getLightFundInfo().getRejectReasonList();
        assertEquals("应该记录2个拒绝码", 2, rejectNoList.size());
        assertEquals("应该记录2个拒绝原因", 2, rejectReasonList.size());
    }

    /**
     * 测试场景10: 集成测试 - 验证 getBizNodeName
     */
    @Test
    public void testGetBizNodeName_ReturnsCorrectName() {
        // When: 调用 getBizNodeName
        String nodeName = serviceUnderTest.getBizNodeName();

        // Then: 验证名称
        assertNotNull("节点名称不应为 null", nodeName);
        assertEquals("节点名称应该正确", "轻资产路由预借款准入后置处理节点", nodeName);
    }

    /**
     * 测试场景11: 边界场景 - 初始拒绝列表不为空
     */
    @Test
    public void testDoProcessAction_ExistingRejectLists_Appended() {
        // Given: 设置已有的拒绝信息
        List<String> existingRejectNoList = new ArrayList<>(Arrays.asList("EXIST_001"));
        List<String> existingRejectReasonList = new ArrayList<>(Arrays.asList("已有拒绝原因"));
        context.getLightFundInfo().setRejectNoList(existingRejectNoList);
        context.getLightFundInfo().setRejectReasonList(existingRejectReasonList);

        // 准备准入结果(包含新的拒绝信息)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "YES", null, null, 1));
        admissionResults.add(buildAdmissionResult("asset_002", "NO",
            Arrays.asList("NEW_REJECT_001"), Arrays.asList("新拒绝原因"), 0));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证拒绝信息被追加
        List<String> rejectNoList = context.getLightFundInfo().getRejectNoList();
        List<String> rejectReasonList = context.getLightFundInfo().getRejectReasonList();
        assertEquals("应该有2个拒绝码", 2, rejectNoList.size());
        assertEquals("应该有2个拒绝原因", 2, rejectReasonList.size());
        assertTrue("应包含已有拒绝码", rejectNoList.contains("EXIST_001"));
        assertTrue("应包含新拒绝码", rejectNoList.contains("NEW_REJECT_001"));
        assertTrue("应包含已有拒绝原因", rejectReasonList.contains("已有拒绝原因"));
        assertTrue("应包含新拒绝原因", rejectReasonList.contains("新拒绝原因"));
    }

    /**
     * 测试场景12: 边界场景 - 多个拒绝码和拒绝原因
     */
    @Test
    public void testDoProcessAction_MultipleRejectCodesAndReasons_AllRecorded() {
        // Given: 准备准入结果(包含多个拒绝码和原因)
        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(buildAdmissionResult("asset_001", "NO",
            Arrays.asList("REJECT_001", "REJECT_002", "REJECT_003"),
            Arrays.asList("拒绝原因1", "拒绝原因2", "拒绝原因3"), 0));

        factsMap.put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, admissionResults);

        // When: 调用 doProcessAction
        ProcessResult result = serviceUnderTest.doProcessAction(processContext, context);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);

        // 验证所有拒绝信息被记录
        List<String> rejectNoList = context.getLightFundInfo().getRejectNoList();
        List<String> rejectReasonList = context.getLightFundInfo().getRejectReasonList();
        assertEquals("应该记录3个拒绝码", 3, rejectNoList.size());
        assertEquals("应该记录3个拒绝原因", 3, rejectReasonList.size());
        assertTrue("应包含 REJECT_001", rejectNoList.contains("REJECT_001"));
        assertTrue("应包含 REJECT_002", rejectNoList.contains("REJECT_002"));
        assertTrue("应包含 REJECT_003", rejectNoList.contains("REJECT_003"));
    }

    // ============ 辅助方法 ============

    /**
     * 构建准入结果对象
     *
     * @param assetId        资方ID
     * @param decisionResult 决策结果 (YES/NO)
     * @param rejectNos      拒绝码列表
     * @param rejectReasons  拒绝原因列表
     * @param isAcZc         是否需要撞库 (1:需要, 0:不需要)
     * @return 准入结果Map
     */
    private Map<String, Object> buildAdmissionResult(String assetId, String decisionResult,
                                                      List<String> rejectNos, List<String> rejectReasons,
                                                      Integer isAcZc) {
        Map<String, Object> result = new HashMap<>();

        // 构建 originalObject
        Map<String, String> originalObject = new HashMap<>();
        originalObject.put(BizFlowConstants.FACTS_ASSET_ID, assetId);
        result.put(BizFlowConstants.FACTS_RISK_DEAD_KEY, originalObject);

        // 设置决策结果
        result.put(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY, decisionResult);

        // 设置拒绝信息
        if (rejectNos != null) {
            result.put(BizFlowConstants.LIGHT_ROUTE_REJECT_NO_KEY, rejectNos);
        }
        if (rejectReasons != null) {
            result.put(BizFlowConstants.LIGHT_ROUTE_REJECT_REASON_KEY, rejectReasons);
        }

        // 设置撞库标记
        if (isAcZc != null) {
            result.put(BizFlowConstants.LIGHT_ROUTE_AC_ZC_KEY, isAcZc);
        }

        return result;
    }
}
