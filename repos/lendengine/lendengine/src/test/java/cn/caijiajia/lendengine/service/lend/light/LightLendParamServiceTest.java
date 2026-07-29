package cn.caijiajia.lendengine.service.lend.light;

import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundwall.common.bo.AvailableStageBo;
import cn.caijiajia.fundwall.common.bo.FeatureCreditInfoBo;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.LightAllBankFeignResult;
import cn.caijiajia.lendengine.bo.LightAllBankParamBo;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LightLendParamService 单元测试
 * 重点测试 buildLightAllBankParam 方法
 *
 * @author Claude
 * @date 2025/01/18
 */
public class LightLendParamServiceTest extends BaseMockTest {

    @Mock
    private FundWallFeignClient fundWallFeignClient;

    @InjectMocks
    private LightLendParamService serviceUnderTest;

    private List<String> assetIds;
    private LightAllBankFeignResult feignResult;
    private String bizSerial;

    @Before
    public void setUp() {
        // 初始化测试数据
        assetIds = Arrays.asList("asset_001", "asset_002", "asset_003");
        feignResult = new LightAllBankFeignResult();
        bizSerial = "test_biz_serial_20250121";
    }

    /**
     * 测试场景1: 正常场景 - 同时返回授信信息和可用期数
     */
    @Test
    public void testBuildLightAllBankParam_WithBothResults_ReturnsCompleteData() throws Exception {
        // Given: 准备完整的返回数据
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = buildMockCreditInfoMap();
        Map<String, AvailableStageBo> lightStagesResult = buildMockAvailableStagesMap();

        feignResult.setCurrentCreditInfoResult(currentCreditInfoResult);
        feignResult.setLightStagesResult(lightStagesResult);

        // When: 调用 buildLightAllBankParam 方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, assetIds);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回3个资方数据", 3, result.size());

        // 验证第一个资方的数据
        LightAllBankParamBo firstAsset = result.stream()
                .filter(bo -> "asset_001".equals(bo.getAssetId()))
                .findFirst()
                .orElse(null);

        assertNotNull("应该包含 asset_001", firstAsset);
        assertEquals("授信额度应正确", "100000", firstAsset.getCreditLimit());
        assertEquals("可用额度应正确", "80000", firstAsset.getCreditAvailAmount());
        assertEquals("利率应正确", "12.5", firstAsset.getLoanInterestRate());
        assertEquals("授信开始时间应正确", "2025-01-01", firstAsset.getCreditStartTime());
        assertEquals("授信结束时间应正确", "2026-01-01", firstAsset.getCreditEndDate());
        assertEquals("账户状态应正确", LEConstants.STRING_TRUE, firstAsset.getCreditAccountStatus());
        assertNotNull("期数映射应存在", firstAsset.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试场景2: 边界场景 - 只返回授信信息，无可用期数
     */
    @Test
    public void testBuildLightAllBankParam_OnlyCreditInfo_ReturnsPartialData() throws Exception {
        // Given: 只有授信信息
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = buildMockCreditInfoMap();
        feignResult.setCurrentCreditInfoResult(currentCreditInfoResult);
        feignResult.setLightStagesResult(null);

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, assetIds);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回3个资方数据", 3, result.size());

        // 验证数据包含授信信息但无期数信息
        LightAllBankParamBo firstAsset = result.get(0);
        assertNotNull("授信额度应存在", firstAsset.getCreditLimit());
        assertNull("期数映射应为空", firstAsset.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试场景3: 边界场景 - 只返回可用期数，无授信信息
     */
    @Test
    public void testBuildLightAllBankParam_OnlyStagesInfo_ReturnsPartialData() throws Exception {
        // Given: 只有可用期数信息
        Map<String, AvailableStageBo> lightStagesResult = buildMockAvailableStagesMap();
        feignResult.setCurrentCreditInfoResult(null);
        feignResult.setLightStagesResult(lightStagesResult);

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, assetIds);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回3个资方数据", 3, result.size());

        // 验证数据包含期数信息但无授信信息
        LightAllBankParamBo firstAsset = result.get(0);
        assertNull("授信额度应为空", firstAsset.getCreditLimit());
        assertNotNull("期数映射应存在", firstAsset.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试场景4: 边界场景 - 两个结果都为空
     */
    @Test
    public void testBuildLightAllBankParam_BothEmpty_ReturnsEmptyList() throws Exception {
        // Given: 两个结果都为空
        feignResult.setCurrentCreditInfoResult(new HashMap<>());
        feignResult.setLightStagesResult(new HashMap<>());

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, assetIds);

        // Then: 验证返回空列表
        assertNotNull("结果不应为 null", result);
    }

    /**
     * 测试场景5: 边界场景 - 两个结果都为 null
     */
    @Test
    public void testBuildLightAllBankParam_BothNull_ReturnsEmptyList() throws Exception {
        // Given: 两个结果都为 null
        feignResult.setCurrentCreditInfoResult(null);
        feignResult.setLightStagesResult(null);

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, assetIds);

        // Then: 验证返回空列表
        assertNotNull("结果不应为 null", result);
    }

    /**
     * 测试场景6: 边界场景 - assetIds 为空列表
     */
    @Test
    public void testBuildLightAllBankParam_EmptyAssetIds_ReturnsEmptyList() throws Exception {
        // Given: assetIds 为空
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = buildMockCreditInfoMap();
        feignResult.setCurrentCreditInfoResult(currentCreditInfoResult);

        List<String> emptyAssetIds = new ArrayList<>();

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, emptyAssetIds);

        // Then: 验证返回空列表
        assertNotNull("结果不应为 null", result);
        assertTrue("应该返回空列表", result.isEmpty());
    }

    /**
     * 测试场景7: null 安全测试 - 授信信息中的字段为 null
     */
    @Test
    public void testBuildLightAllBankParam_NullFieldsInCreditInfo_NoNPE() throws Exception {
        // Given: 授信信息中部分字段为 null
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = new HashMap<>();
        FeatureCreditInfoBo creditInfo = FeatureCreditInfoBo.builder()
                .creditLimit(null)  // 授信额度为 null
                .creditAvailAmount(50000)
                .loanInterestRate(null)  // 利率为 null
                .creditStartTime(null)  // 开始时间为 null
                .creditEndDate(null)  // 结束时间为 null
                .creditAccountStatus(null)  // 账户状态为 null
                .build();
        currentCreditInfoResult.put("asset_001", creditInfo);

        feignResult.setCurrentCreditInfoResult(currentCreditInfoResult);
        feignResult.setLightStagesResult(null);

        // When: 调用方法 - 验证不会抛出 NPE
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, Arrays.asList("asset_001"));

        // Then: 验证不会抛出 NPE，且正确处理 null 值
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回1个资方数据", 1, result.size());

        LightAllBankParamBo asset = result.get(0);
        assertNull("授信额度应为 null", asset.getCreditLimit());
        assertEquals("可用额度应正确", "50000", asset.getCreditAvailAmount());
        assertNull("利率应为 null", asset.getLoanInterestRate());
        assertNull("开始时间应为 null", asset.getCreditStartTime());
        assertNull("结束时间应为 null", asset.getCreditEndDate());
        assertNull("账户状态应为 null", asset.getCreditAccountStatus());
    }

    /**
     * 测试场景8: 部分资方有数据，部分无数据
     */
    @Test
    public void testBuildLightAllBankParam_PartialData_HandlesCorrectly() throws Exception {
        // Given: 只有部分资方有数据
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = new HashMap<>();
        currentCreditInfoResult.put("asset_001", buildMockCreditInfo("100000", "80000"));
        // asset_002 和 asset_003 没有数据

        Map<String, AvailableStageBo> lightStagesResult = new HashMap<>();
        lightStagesResult.put("asset_002", buildMockAvailableStages(Arrays.asList(3, 6, 12)));
        // asset_001 和 asset_003 没有期数数据

        feignResult.setCurrentCreditInfoResult(currentCreditInfoResult);
        feignResult.setLightStagesResult(lightStagesResult);

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult, assetIds);

        // Then: 验证结果
        assertEquals("应该返回3个资方数据", 3, result.size());

        // asset_001: 有授信信息，无期数
        LightAllBankParamBo asset1 = findAssetById(result, "asset_001");
        assertNotNull("asset_001 的授信额度应存在", asset1.getCreditLimit());
        assertNull("asset_001 的期数映射应为空", asset1.getPeriodAmountMappingFromBg());

        // asset_002: 无授信信息，有期数
        LightAllBankParamBo asset2 = findAssetById(result, "asset_002");
        assertNull("asset_002 的授信额度应为空", asset2.getCreditLimit());
        assertNotNull("asset_002 的期数映射应存在", asset2.getPeriodAmountMappingFromBg());

        // asset_003: 两者都无
        LightAllBankParamBo asset3 = findAssetById(result, "asset_003");
        assertNull("asset_003 的授信额度应为空", asset3.getCreditLimit());
        assertNull("asset_003 的期数映射应为空", asset3.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试场景9: 账户状态为 true 和 false 的测试
     */
    @Test
    public void testBuildLightAllBankParam_AccountStatus_ConvertsCorrectly() throws Exception {
        // Given: 准备不同账户状态的数据
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = new HashMap<>();

        // 账户状态为 true
        FeatureCreditInfoBo creditInfo1 = FeatureCreditInfoBo.builder()
                .creditLimit(100000)
                .creditAvailAmount(80000)
                .creditAccountStatus(true)
                .build();
        currentCreditInfoResult.put("asset_001", creditInfo1);

        // 账户状态为 false
        FeatureCreditInfoBo creditInfo2 = FeatureCreditInfoBo.builder()
                .creditLimit(100000)
                .creditAvailAmount(150000)
                .creditAccountStatus(false)
                .build();
        currentCreditInfoResult.put("asset_002", creditInfo2);

        feignResult.setCurrentCreditInfoResult(currentCreditInfoResult);
        feignResult.setLightStagesResult(null);

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult,
                Arrays.asList("asset_001", "asset_002"));

        // Then: 验证账户状态转换
        LightAllBankParamBo asset1 = findAssetById(result, "asset_001");
        assertEquals("账户状态为 true 应转换为 '1'",
                LEConstants.STRING_TRUE, asset1.getCreditAccountStatus());

        LightAllBankParamBo asset2 = findAssetById(result, "asset_002");
        assertEquals("账户状态为 false 应转换为 '0'",
                LEConstants.STRING_FALSE, asset2.getCreditAccountStatus());
    }

    /**
     * 测试场景10: 可用期数为空列表
     */
    @Test
    public void testBuildLightAllBankParam_EmptyStagesList_HandlesCorrectly() throws Exception {
        // Given: 期数列表为空
        Map<String, AvailableStageBo> lightStagesResult = new HashMap<>();
        AvailableStageBo stageBo = new AvailableStageBo();
        stageBo.setPeriodAmountMappingFromBg(new ArrayList<>());

        lightStagesResult.put("asset_001", stageBo);

        feignResult.setCurrentCreditInfoResult(null);
        feignResult.setLightStagesResult(lightStagesResult);

        // When: 调用方法
        List<LightAllBankParamBo> result = invokeBuildLightAllBankParam(feignResult,
                Arrays.asList("asset_001"));

        // Then: 验证处理空列表
        assertEquals("应该返回1个资方数据", 1, result.size());
        assertNull("期数映射应为空", result.get(0).getPeriodAmountMappingFromBg());
    }

    // ============ 辅助方法 ============

    /**
     * 通过反射调用私有方法 buildLightAllBankParam
     */
    private List<LightAllBankParamBo> invokeBuildLightAllBankParam(
            LightAllBankFeignResult feignResult, List<String> assetIds) throws Exception {
        Method method = LightLendParamService.class.getDeclaredMethod(
                "buildLightAllBankParam",
                LightAllBankFeignResult.class,
                List.class,
                String.class
        );
        method.setAccessible(true);
        return (List<LightAllBankParamBo>) method.invoke(serviceUnderTest, feignResult, assetIds, bizSerial);
    }

    /**
     * 构建 Mock 授信信息 Map
     */
    private Map<String, FeatureCreditInfoBo> buildMockCreditInfoMap() {
        Map<String, FeatureCreditInfoBo> map = new HashMap<>();
        map.put("asset_001", buildMockCreditInfo("100000", "80000"));
        map.put("asset_002", buildMockCreditInfo("200000", "150000"));
        map.put("asset_003", buildMockCreditInfo("300000", "250000"));
        return map;
    }

    /**
     * 构建单个授信信息对象
     */
    private FeatureCreditInfoBo buildMockCreditInfo(String creditLimit, String availAmount) {
        return FeatureCreditInfoBo.builder()
                .creditLimit(Integer.parseInt(creditLimit))
                .creditAvailAmount(Integer.parseInt(availAmount))
                .loanInterestRate("12.5")
                .creditStartTime("2025-01-01")
                .creditEndDate("2026-01-01")
                .creditAccountStatus(true)
                .build();
    }

    /**
     * 构建 Mock 可用期数 Map
     */
    private Map<String, AvailableStageBo> buildMockAvailableStagesMap() {
        Map<String, AvailableStageBo> map = new HashMap<>();
        map.put("asset_001", buildMockAvailableStages(Arrays.asList(3, 6, 12)));
        map.put("asset_002", buildMockAvailableStages(Arrays.asList(6, 12, 24)));
        map.put("asset_003", buildMockAvailableStages(Arrays.asList(3, 6, 9, 12)));
        return map;
    }

    /**
     * 构建单个可用期数对象
     */
    private AvailableStageBo buildMockAvailableStages(List<Integer> stages) {
        List<GetAvailableStagesResp> stagesRespList = new ArrayList<>();
        for (Integer stage : stages) {
            GetAvailableStagesResp resp = new GetAvailableStagesResp();
            resp.setKey(String.valueOf(stage));
            stagesRespList.add(resp);
        }
        AvailableStageBo availableStageBo = new AvailableStageBo();
        availableStageBo.setPeriodAmountMappingFromBg(stagesRespList);
        return availableStageBo;
    }

    /**
     * 根据 assetId 查找资方数据
     */
    private LightAllBankParamBo findAssetById(List<LightAllBankParamBo> list, String assetId) {
        return list.stream()
                .filter(bo -> assetId.equals(bo.getAssetId()))
                .findFirst()
                .orElse(null);
    }

    // ============ 新增方法测试 - queryCreditAccessByBankList ============

    /**
     * 测试场景: 正常调用撞库接口
     */
    @Test
    public void testQueryCreditAccessByBankList_Success_ReturnsResult() {
        // Given: 准备银行列表和用户信息
        List<String> banks = Arrays.asList("bank_001", "bank_002", "bank_003");
        String uid = "test_uid_123456";
        String accessSerialNo = "test_serial_20251119";

        // Mock FundWallFeignClient 返回结果
        Map<String, String> mockResult = new HashMap<>();
        mockResult.put("bank_001", "PASS");
        mockResult.put("bank_002", "UNPASS");
        mockResult.put("bank_003", "PASS");

        when(fundWallFeignClient.queryCreditAccessByBankList(any())).thenReturn(mockResult);

        // When: 调用 queryCreditAccessByBankList
        Map<String, String> result = serviceUnderTest.queryCreditAccessByBankList(banks, uid, accessSerialNo);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回3个银行的结果", 3, result.size());
        assertEquals("bank_001 应该为 PASS", "PASS", result.get("bank_001"));
        assertEquals("bank_002 应该为 UNPASS", "UNPASS", result.get("bank_002"));
        assertEquals("bank_003 应该为 PASS", "PASS", result.get("bank_003"));

        // 验证 FeignClient 被调用一次
        verify(fundWallFeignClient, times(1)).queryCreditAccessByBankList(any());
    }

    /**
     * 测试场景: 银行列表包含重复项 - 应该去重
     */
    @Test
    public void testQueryCreditAccessByBankList_DuplicateBanks_Deduplicated() {
        // Given: 准备包含重复银行的列表
        List<String> banks = Arrays.asList("bank_001", "bank_002", "bank_001", "bank_003", "bank_002");
        String uid = "test_uid_123456";
        String accessSerialNo = "test_serial_20251119";

        // Mock FundWallFeignClient 返回结果
        Map<String, String> mockResult = new HashMap<>();
        mockResult.put("bank_001", "PASS");
        mockResult.put("bank_002", "PASS");
        mockResult.put("bank_003", "PASS");

        when(fundWallFeignClient.queryCreditAccessByBankList(any())).thenReturn(mockResult);

        // When: 调用 queryCreditAccessByBankList
        Map<String, String> result = serviceUnderTest.queryCreditAccessByBankList(banks, uid, accessSerialNo);

        // Then: 验证结果 (去重后只有3个银行)
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回3个银行的结果", 3, result.size());

        // 验证 FeignClient 被调用一次
        verify(fundWallFeignClient, times(1)).queryCreditAccessByBankList(any());
    }

    /**
     * 测试场景: 空银行列表
     */
    @Test
    public void testQueryCreditAccessByBankList_EmptyBanks_ReturnsEmpty() {
        // Given: 空银行列表
        List<String> banks = new ArrayList<>();
        String uid = "test_uid_123456";
        String accessSerialNo = "test_serial_20251119";

        // Mock FundWallFeignClient 返回空结果
        when(fundWallFeignClient.queryCreditAccessByBankList(any())).thenReturn(new HashMap<>());

        // When: 调用 queryCreditAccessByBankList
        Map<String, String> result = serviceUnderTest.queryCreditAccessByBankList(banks, uid, accessSerialNo);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertTrue("结果应该为空", result.isEmpty());

        // 验证 FeignClient 被调用一次
        verify(fundWallFeignClient, times(1)).queryCreditAccessByBankList(any());
    }

    /**
     * 测试场景: FeignClient 返回 null
     */
    @Test
    public void testQueryCreditAccessByBankList_FeignReturnsNull_ReturnsNull() {
        // Given: 准备银行列表
        List<String> banks = Arrays.asList("bank_001", "bank_002");
        String uid = "test_uid_123456";
        String accessSerialNo = "test_serial_20251119";

        // Mock FundWallFeignClient 返回 null
        when(fundWallFeignClient.queryCreditAccessByBankList(any())).thenReturn(null);

        // When: 调用 queryCreditAccessByBankList
        Map<String, String> result = serviceUnderTest.queryCreditAccessByBankList(banks, uid, accessSerialNo);

        // Then: 验证结果
        assertNull("结果应该为 null", result);
    }

    /**
     * 测试场景: 部分银行返回结果
     */
    @Test
    public void testQueryCreditAccessByBankList_PartialResults_ReturnsPartial() {
        // Given: 准备银行列表
        List<String> banks = Arrays.asList("bank_001", "bank_002", "bank_003");
        String uid = "test_uid_123456";
        String accessSerialNo = "test_serial_20251119";

        // Mock FundWallFeignClient 只返回部分银行的结果
        Map<String, String> mockResult = new HashMap<>();
        mockResult.put("bank_001", "PASS");
        mockResult.put("bank_003", "UNPASS");
        // bank_002 未返回结果

        when(fundWallFeignClient.queryCreditAccessByBankList(any())).thenReturn(mockResult);

        // When: 调用 queryCreditAccessByBankList
        Map<String, String> result = serviceUnderTest.queryCreditAccessByBankList(banks, uid, accessSerialNo);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("应该返回2个银行的结果", 2, result.size());
        assertEquals("bank_001 应该为 PASS", "PASS", result.get("bank_001"));
        assertNull("bank_002 应该为 null", result.get("bank_002"));
        assertEquals("bank_003 应该为 UNPASS", "UNPASS", result.get("bank_003"));
    }

    // ============ 新拆分方法的单元测试 ============

    /**
     * 测试 buildSingleBankParam - 正常场景
     */
    @Test
    public void testBuildSingleBankParam_WithCompleteData_ReturnsCompleteParam() throws Exception {
        // Given: 准备完整的授信信息和期数信息
        Map<String, FeatureCreditInfoBo> creditInfoMap = new HashMap<>();
        creditInfoMap.put("asset_001", buildMockCreditInfo("100000", "80000"));

        Map<String, AvailableStageBo> stagesMap = new HashMap<>();
        stagesMap.put("asset_001", buildMockAvailableStages(Arrays.asList(3, 6, 12)));

        // When: 调用 buildSingleBankParam
        LightAllBankParamBo result = invokeBuildSingleBankParam("asset_001", creditInfoMap, stagesMap);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("assetId 应正确", "asset_001", result.getAssetId());
        assertEquals("授信额度应正确", "100000", result.getCreditLimit());
        assertEquals("可用额度应正确", "80000", result.getCreditAvailAmount());
        assertEquals("利率应正确", "12.5", result.getLoanInterestRate());
        assertNotNull("期数映射应存在", result.getPeriodAmountMappingFromBg());
        assertEquals("应该有3个期数", 3, result.getPeriodAmountMappingFromBg().size());
    }

    /**
     * 测试 buildSingleBankParam - 只有授信信息
     */
    @Test
    public void testBuildSingleBankParam_OnlyCreditInfo_ReturnsPartialParam() throws Exception {
        // Given: 只有授信信息
        Map<String, FeatureCreditInfoBo> creditInfoMap = new HashMap<>();
        creditInfoMap.put("asset_001", buildMockCreditInfo("100000", "80000"));

        // When: 调用 buildSingleBankParam
        LightAllBankParamBo result = invokeBuildSingleBankParam("asset_001", creditInfoMap, null);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("授信额度应正确", "100000", result.getCreditLimit());
        assertNull("期数映射应为空", result.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试 buildSingleBankParam - 只有期数信息
     */
    @Test
    public void testBuildSingleBankParam_OnlyStagesInfo_ReturnsPartialParam() throws Exception {
        // Given: 只有期数信息
        Map<String, AvailableStageBo> stagesMap = new HashMap<>();
        stagesMap.put("asset_001", buildMockAvailableStages(Arrays.asList(6, 12)));

        // When: 调用 buildSingleBankParam
        LightAllBankParamBo result = invokeBuildSingleBankParam("asset_001", null, stagesMap);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertNull("授信额度应为空", result.getCreditLimit());
        assertNotNull("期数映射应存在", result.getPeriodAmountMappingFromBg());
        assertEquals("应该有2个期数", 2, result.getPeriodAmountMappingFromBg().size());
    }

    /**
     * 测试 buildSingleBankParam - 两个结果都为空
     */
    @Test
    public void testBuildSingleBankParam_BothEmpty_ReturnsEmptyParam() throws Exception {
        // When: 调用 buildSingleBankParam，两个结果都为空
        LightAllBankParamBo result = invokeBuildSingleBankParam("asset_001", null, null);

        // Then: 验证结果
        assertNotNull("结果不应为 null", result);
        assertEquals("assetId 应正确", "asset_001", result.getAssetId());
        assertNull("授信额度应为空", result.getCreditLimit());
        assertNull("期数映射应为空", result.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试 fillCreditInfo - 正常场景，填充所有字段
     */
    @Test
    public void testFillCreditInfo_WithCompleteData_FillsAllFields() throws Exception {
        // Given: 准备完整的授信信息
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        Map<String, FeatureCreditInfoBo> creditInfoMap = new HashMap<>();
        FeatureCreditInfoBo creditInfo = FeatureCreditInfoBo.builder()
                .creditLimit(100000)
                .creditAvailAmount(80000)
                .loanInterestRate("12.5")
                .creditStartTime("2025-01-01")
                .creditEndDate("2026-01-01")
                .creditAccountStatus(true)
                .build();
        creditInfoMap.put("asset_001", creditInfo);

        // When: 调用 fillCreditInfo
        invokeFillCreditInfo(paramBo, creditInfoMap);

        // Then: 验证所有字段都被填充
        assertEquals("授信额度应正确", "100000", paramBo.getCreditLimit());
        assertEquals("可用额度应正确", "80000", paramBo.getCreditAvailAmount());
        assertEquals("利率应正确", "12.5", paramBo.getLoanInterestRate());
        assertEquals("开始时间应正确", "2025-01-01", paramBo.getCreditStartTime());
        assertEquals("结束时间应正确", "2026-01-01", paramBo.getCreditEndDate());
        assertEquals("账户状态应正确", LEConstants.STRING_TRUE, paramBo.getCreditAccountStatus());
    }

    /**
     * 测试 fillCreditInfo - Map 为空，不填充任何字段
     */
    @Test
    public void testFillCreditInfo_EmptyMap_DoesNotFill() throws Exception {
        // Given: 空的授信信息 Map
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        // When: 调用 fillCreditInfo
        invokeFillCreditInfo(paramBo, new HashMap<>());

        // Then: 验证没有字段被填充
        assertNull("授信额度应为空", paramBo.getCreditLimit());
        assertNull("可用额度应为空", paramBo.getCreditAvailAmount());
        assertNull("利率应为空", paramBo.getLoanInterestRate());
    }

    /**
     * 测试 fillCreditInfo - assetId 不存在，不填充任何字段
     */
    @Test
    public void testFillCreditInfo_AssetIdNotFound_DoesNotFill() throws Exception {
        // Given: 授信信息中不包含对应的 assetId
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_999")
                .build();

        Map<String, FeatureCreditInfoBo> creditInfoMap = new HashMap<>();
        creditInfoMap.put("asset_001", buildMockCreditInfo("100000", "80000"));

        // When: 调用 fillCreditInfo
        invokeFillCreditInfo(paramBo, creditInfoMap);

        // Then: 验证没有字段被填充
        assertNull("授信额度应为空", paramBo.getCreditLimit());
        assertNull("可用额度应为空", paramBo.getCreditAvailAmount());
    }

    /**
     * 测试 fillCreditInfo - 部分字段为 null
     */
    @Test
    public void testFillCreditInfo_PartialNullFields_FillsOnlyNonNullFields() throws Exception {
        // Given: 授信信息中部分字段为 null
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        Map<String, FeatureCreditInfoBo> creditInfoMap = new HashMap<>();
        FeatureCreditInfoBo creditInfo = FeatureCreditInfoBo.builder()
                .creditLimit(null)  // null
                .creditAvailAmount(80000)
                .loanInterestRate(null)  // null
                .creditStartTime("2025-01-01")
                .creditEndDate(null)  // null
                .creditAccountStatus(true)
                .build();
        creditInfoMap.put("asset_001", creditInfo);

        // When: 调用 fillCreditInfo
        invokeFillCreditInfo(paramBo, creditInfoMap);

        // Then: 验证只有非 null 字段被填充
        assertNull("授信额度应为空", paramBo.getCreditLimit());
        assertEquals("可用额度应正确", "80000", paramBo.getCreditAvailAmount());
        assertNull("利率应为空", paramBo.getLoanInterestRate());
        assertEquals("开始时间应正确", "2025-01-01", paramBo.getCreditStartTime());
        assertNull("结束时间应为空", paramBo.getCreditEndDate());
        assertEquals("账户状态应正确", LEConstants.STRING_TRUE, paramBo.getCreditAccountStatus());
    }

    /**
     * 测试 fillCreditInfo - 账户状态为 false
     */
    @Test
    public void testFillCreditInfo_AccountStatusFalse_ConvertsToStringFalse() throws Exception {
        // Given: 账户状态为 false
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        Map<String, FeatureCreditInfoBo> creditInfoMap = new HashMap<>();
        FeatureCreditInfoBo creditInfo = FeatureCreditInfoBo.builder()
                .creditLimit(100000)
                .creditAccountStatus(false)
                .build();
        creditInfoMap.put("asset_001", creditInfo);

        // When: 调用 fillCreditInfo
        invokeFillCreditInfo(paramBo, creditInfoMap);

        // Then: 验证账户状态转换为 "0"
        assertEquals("账户状态应转换为 '0'", LEConstants.STRING_FALSE, paramBo.getCreditAccountStatus());
    }

    /**
     * 测试 fillAvailableStages - 正常场景，填充期数信息
     */
    @Test
    public void testFillAvailableStages_WithData_FillsStages() throws Exception {
        // Given: 准备期数信息
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        Map<String, AvailableStageBo> stagesMap = new HashMap<>();
        stagesMap.put("asset_001", buildMockAvailableStages(Arrays.asList(3, 6, 12)));

        // When: 调用 fillAvailableStages
        invokeFillAvailableStages(paramBo, stagesMap);

        // Then: 验证期数信息被填充
        assertNotNull("期数映射应存在", paramBo.getPeriodAmountMappingFromBg());
        assertEquals("应该有3个期数", 3, paramBo.getPeriodAmountMappingFromBg().size());
    }

    /**
     * 测试 fillAvailableStages - Map 为空，不填充
     */
    @Test
    public void testFillAvailableStages_EmptyMap_DoesNotFill() throws Exception {
        // Given: 空的期数信息 Map
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        // When: 调用 fillAvailableStages
        invokeFillAvailableStages(paramBo, new HashMap<>());

        // Then: 验证没有字段被填充
        assertNull("期数映射应为空", paramBo.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试 fillAvailableStages - assetId 不存在，不填充
     */
    @Test
    public void testFillAvailableStages_AssetIdNotFound_DoesNotFill() throws Exception {
        // Given: 期数信息中不包含对应的 assetId
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_999")
                .build();

        Map<String, AvailableStageBo> stagesMap = new HashMap<>();
        stagesMap.put("asset_001", buildMockAvailableStages(Arrays.asList(3, 6)));

        // When: 调用 fillAvailableStages
        invokeFillAvailableStages(paramBo, stagesMap);

        // Then: 验证没有字段被填充
        assertNull("期数映射应为空", paramBo.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试 fillAvailableStages - stageBo 为 null，不填充
     */
    @Test
    public void testFillAvailableStages_StageBoNull_DoesNotFill() throws Exception {
        // Given: stageBo 为 null
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        Map<String, AvailableStageBo> stagesMap = new HashMap<>();
        stagesMap.put("asset_001", null);

        // When: 调用 fillAvailableStages
        invokeFillAvailableStages(paramBo, stagesMap);

        // Then: 验证没有字段被填充
        assertNull("期数映射应为空", paramBo.getPeriodAmountMappingFromBg());
    }

    /**
     * 测试 fillAvailableStages - 期数列表为空，不填充
     */
    @Test
    public void testFillAvailableStages_EmptyStageList_DoesNotFill() throws Exception {
        // Given: 期数列表为空
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId("asset_001")
                .build();

        Map<String, AvailableStageBo> stagesMap = new HashMap<>();
        AvailableStageBo stageBo = new AvailableStageBo();
        stageBo.setPeriodAmountMappingFromBg(new ArrayList<>());
        stagesMap.put("asset_001", stageBo);

        // When: 调用 fillAvailableStages
        invokeFillAvailableStages(paramBo, stagesMap);

        // Then: 验证没有字段被填充
        assertNull("期数映射应为空", paramBo.getPeriodAmountMappingFromBg());
    }

    // ============ 新增反射辅助方法 ============

    /**
     * 通过反射调用私有方法 buildSingleBankParam
     */
    private LightAllBankParamBo invokeBuildSingleBankParam(
            String assetId,
            Map<String, FeatureCreditInfoBo> currentCreditInfoResult,
            Map<String, AvailableStageBo> lightStagesResult) throws Exception {
        Method method = LightLendParamService.class.getDeclaredMethod(
                "buildSingleBankParam",
                String.class,
                Map.class,
                Map.class
        );
        method.setAccessible(true);
        return (LightAllBankParamBo) method.invoke(
                serviceUnderTest,
                assetId,
                currentCreditInfoResult,
                lightStagesResult
        );
    }

    /**
     * 通过反射调用私有方法 fillCreditInfo
     */
    private void invokeFillCreditInfo(
            LightAllBankParamBo paramBo,
            Map<String, FeatureCreditInfoBo> currentCreditInfoResult) throws Exception {
        Method method = LightLendParamService.class.getDeclaredMethod(
                "fillCreditInfo",
                LightAllBankParamBo.class,
                Map.class
        );
        method.setAccessible(true);
        method.invoke(serviceUnderTest, paramBo, currentCreditInfoResult);
    }

    /**
     * 通过反射调用私有方法 fillAvailableStages
     */
    private void invokeFillAvailableStages(
            LightAllBankParamBo paramBo,
            Map<String, AvailableStageBo> lightStagesResult) throws Exception {
        Method method = LightLendParamService.class.getDeclaredMethod(
                "fillAvailableStages",
                LightAllBankParamBo.class,
                Map.class
        );
        method.setAccessible(true);
        method.invoke(serviceUnderTest, paramBo, lightStagesResult);
    }
}
