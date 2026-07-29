package cn.caijiajia.repayfront.gray;

import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchAccountingConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchFundNewConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchGrayConfig;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/4/26.
 */
class RepayRuleConfigGrayTest {

    @InjectMocks
    private RepayRuleConfigGray repayRuleConfigGray;

    @Mock
    private Configs configs;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetRepayRuleFromAccountingConfigGray_LightAsset() {
        String assetId = "asset1";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String assetsAttribute = AssetAttributeEnum.LIGNT_ASSET.getCode();
        String uid = "123456";
        mockManualRepayGray();
        Boolean result = repayRuleConfigGray.getRepayRuleFromAccountingConfigGray(assetId, repayWay, assetsAttribute, uid);
        assertFalse(result);
    }

    @Test
    public void testGetRepayRuleFromAccountingConfigGray_InGray() {
        String assetId = "asset1";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String assetsAttribute = AssetAttributeEnum.HEAVY_ASSET.getCode();
        String uid = "123456";
        mockManualRepayGray();
        Boolean result = repayRuleConfigGray.getRepayRuleFromAccountingConfigGray(assetId, repayWay, assetsAttribute, uid);
        assertTrue(result);
    }

    @Test
    public void testGetRepayRuleFromAccountingConfigGray_OutGray() {
        String assetId = "asset1";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String assetsAttribute = AssetAttributeEnum.HEAVY_ASSET.getCode();
        String uid = "23456";
        mockManualRepayGray();
        Boolean result = repayRuleConfigGray.getRepayRuleFromAccountingConfigGray(assetId, repayWay, assetsAttribute, uid);
        assertFalse(result);
    }

    @Test
    public void testGetRepayRuleFromAccountingConfigGray_AllGray() {
        String assetId = "asset1";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String assetsAttribute = AssetAttributeEnum.HEAVY_ASSET.getCode();
        String uid = "23456";
        mockManualRepayAllGray();
        Boolean result = repayRuleConfigGray.getRepayRuleFromAccountingConfigGray(assetId, repayWay, assetsAttribute, uid);
        assertTrue(result);
    }

    @Test
    void testGetRepayRuleFromAccountingConfigCheckGray_LightAsset() {
        String assetId = "lightAssetId";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String assetsAttribute = "lightAsset";
        RepayRuleSwitchGrayConfig result = repayRuleConfigGray.getRepayRuleFromAccountingConfigCheckGray(assetId, repayWay, assetsAttribute);
        assertNull(result, "The result should be null for light assets.");
    }

    @Test
    void testGetRepayRuleFromAccountingConfigCheckGray_GrayConfigExists() {
        String assetId = "grayAssetId";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String assetsAttribute = "HEAVY_ASSET";


        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setAsyncCheck(true);
        grayConfig.setProbability(100);
        grayConfig.setWeight(100);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        RepayRuleSwitchGrayConfig result = repayRuleConfigGray.getRepayRuleFromAccountingConfigCheckGray(assetId, repayWay, assetsAttribute);

        assertNotNull(result, "The result should not be null when gray config exists and fund is in gray.");
        assertEquals(grayConfig, result, "The result should be the same as the mocked gray config.");
    }

    @Test
    void testGetRepayRuleFromFundConfigNewGray_NotLightAsset() {
        // 资金属性为非轻资产
        String assetId = "assetId1";
        String assetsAttribute = "NON_LIGHT_ASSET";
        String uid = "user123";

        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewGray(assetId, assetsAttribute, uid);
        assertFalse(result); // 预期返回false
    }

    @Test
    void testGetRepayRuleFromFundConfigNewGray_InGraySwitchOn() {
        // 资金属性为轻资产，且在灰度范围内，开关开启
        String assetId = "assetId2";
        String assetsAttribute = "lightAsset";
        String uid = "user456";

        RepayRuleSwitchFundNewConfig configMock = mock(RepayRuleSwitchFundNewConfig.class);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(configMock);
        when(configMock.isLightAssetSwitchFundNewConf()).thenReturn(true);
        Map<String, List<String>> lightAssetSwitchFundNewGray = Maps.newHashMap();
        lightAssetSwitchFundNewGray.put(assetId, Lists.newArrayList("use"));
        when(configMock.getLightAssetSwitchFundNewGray()).thenReturn(lightAssetSwitchFundNewGray);
        mockFundRepayRuleSwitchNew();

        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewGray(assetId, assetsAttribute, uid);
        assertTrue(result);
    }

    @Test
    void testGetRepayRuleFromFundConfigNewGray_OutGraySwitchOn() {
        // 资金属性为轻资产，且在灰度范围内，开关开启
        String assetId = "assetId2";
        String assetsAttribute = "lightAsset";
        String uid = "user456";

        RepayRuleSwitchFundNewConfig configMock = mock(RepayRuleSwitchFundNewConfig.class);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(configMock);
        when(configMock.isLightAssetSwitchFundNewConf()).thenReturn(true);
        Map<String, List<String>> lightAssetSwitchFundNewGray = Maps.newHashMap();
        lightAssetSwitchFundNewGray.put(assetId, Lists.newArrayList("se"));
        when(configMock.getLightAssetSwitchFundNewGray()).thenReturn(lightAssetSwitchFundNewGray);
        mockFundRepayRuleSwitchNew();

        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewGray(assetId, assetsAttribute, uid);
        assertFalse(result);
    }

    @Test
    void testGetRepayRuleFromFundConfigNewGray_AllGraySwitchOn() {
        // 资金属性为轻资产，且在灰度范围内，开关开启
        String assetId = "assetId2";
        String assetsAttribute = "lightAsset";
        String uid = "user456";

        RepayRuleSwitchFundNewConfig configMock = mock(RepayRuleSwitchFundNewConfig.class);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(configMock);
        when(configMock.isLightAssetSwitchFundNewConf()).thenReturn(true);
        when(configMock.isLightAssetSwitchFundNewCompleted()).thenReturn(true);
        Map<String, List<String>> lightAssetSwitchFundNewGray = Maps.newHashMap();
        lightAssetSwitchFundNewGray.put(assetId, Lists.newArrayList("se"));
        when(configMock.getLightAssetSwitchFundNewGray()).thenReturn(lightAssetSwitchFundNewGray);
        mockFundRepayRuleSwitchNew();

        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewGray(assetId, assetsAttribute, uid);
        assertTrue(result);
    }

    @Test
    public void testGetRepayRuleFromFundConfigNewCheckGrayWithNonLightAsset() {
        String assetId = "assetId";
        String assetsAttribute = "NON_LIGHT_ASSET"; // 假设NON_LIGHT_ASSET不是轻资产的代码

        // 当资金属性为非轻资产时，应该返回false
        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewCheckGray(assetId, assetsAttribute);
        assertFalse(result);
    }

    // 测试资金属性为轻资产，且开关配置为开启时的逻辑
    @Test
    public void testGetRepayRuleFromFundConfigNewCheckGrayWithLightAssetAndSwitchOn() {
        String assetId = "assetId";
        String assetsAttribute = "lightAsset"; // 假设LIGHT_ASSET是轻资产的代码

        RepayRuleSwitchFundNewConfig switchConfig = mock(RepayRuleSwitchFundNewConfig.class);
        when(switchConfig.isAsyncCheckLightAsset()).thenReturn(true);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(switchConfig);
        mockFundRepayRuleSwitchNew();

        // 当资金属性为轻资产，并且开关为开启状态时，应该返回true
        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewCheckGray(assetId, assetsAttribute);
        assertTrue(result);
    }

    // 测试资金属性为轻资产，但开关配置为关闭时的逻辑
    @Test
    public void testGetRepayRuleFromFundConfigNewCheckGrayWithLightAssetAndSwitchOff() {
        String assetId = "assetId";
        String assetsAttribute = "lightAsset"; // 假设LIGHT_ASSET是轻资产的代码

        RepayRuleSwitchFundNewConfig switchConfig = mock(RepayRuleSwitchFundNewConfig.class);
        when(switchConfig.isAsyncCheckLightAsset()).thenReturn(false);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(switchConfig);
        mockFundRepayRuleSwitchNew();

        // 当资金属性为轻资产，但开关为关闭状态时，应该返回false
        Boolean result = repayRuleConfigGray.getRepayRuleFromFundConfigNewCheckGray(assetId, assetsAttribute);
        assertFalse(result);
    }

    @Test
    void testFundRepayRuleSwitchNew_InGrayRange_AssetId() {
        // 模拟配置，使得指定的资产ID在灰度测试范围内
        String assetId = "assetIdTest";
        Map<String, Map<String, List<String>>> fundStandardBusinessGray = new HashMap<>();
        Map<String, List<String>> assetGray = new HashMap<>();
        assetGray.put(assetId, Lists.newArrayList());
        fundStandardBusinessGray.put(Constants.FUND_REPAY_CHECK_GRAY, assetGray);
        when(configs.getFundStandardBusinessGray()).thenReturn(JSONObject.parseObject(JSONObject.toJSONString(fundStandardBusinessGray)));

        // 断言该资产ID在灰度范围内，应返回true
        assertTrue(repayRuleConfigGray.fundRepayRuleSwitchNew(assetId));
    }

    @Test
    void testFundRepayRuleSwitchNew_InGrayRange_AllBank() {
        // 模拟配置，使得ALL_BANK在灰度测试范围内
        Map<String, Map<String, List<String>>> fundStandardBusinessGray = new HashMap<>();
        Map<String, List<String>> assetGray = new HashMap<>();
        assetGray.put(Constants.FUND_ALL_BANK_GRAY, Lists.newArrayList());
        fundStandardBusinessGray.put(Constants.FUND_REPAY_CHECK_GRAY, assetGray);
        when(configs.getFundStandardBusinessGray()).thenReturn(JSONObject.parseObject(JSONObject.toJSONString(fundStandardBusinessGray)));

        // 断言ALL_BANK在灰度范围内，应返回true
        assertTrue(repayRuleConfigGray.fundRepayRuleSwitchNew("anyAssetId"));
    }

    @Test
    void testFundRepayRuleSwitchNew_NotInGrayRange() {
        // 模拟配置，没有任何资产在灰度测试范围内
        Map<String, Map<String, List<String>>> fundStandardBusinessGray = new HashMap<>();
        Map<String, List<String>> assetGray = new HashMap<>();
        fundStandardBusinessGray.put(Constants.FUND_REPAY_CHECK_GRAY, assetGray);
        when(configs.getFundStandardBusinessGray()).thenReturn(JSONObject.parseObject(JSONObject.toJSONString(fundStandardBusinessGray)));

        // 断言任何资产ID不在灰度范围内，应返回false
        assertFalse(repayRuleConfigGray.fundRepayRuleSwitchNew("anyAssetId"));
    }

    // 测试当所有条件都满足时，函数应返回true
    @Test
    void testRepayToolSwitchAccountingConfigConf_AllConditionsMet() {
        String assetId = "someAssetId";
        String uid = "someUid";
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(true);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        grayConfig.setCompleted(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.repayToolSwitchAccountingConfigConf(assetId, uid);

        assertTrue(result);
    }

    // 测试当总开关关闭时，函数应返回false
    @Test
    void testRepayToolSwitchAccountingConfigConf_SwitchOff() {
        String assetId = "someAssetId";
        String uid = "someUid";
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(false);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        grayConfig.setCompleted(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.repayToolSwitchAccountingConfigConf(assetId, uid);

        assertFalse(result);
    }

    // 账务车间灰度不满足
    @Test
    void testRepayToolSwitchAccountingConfigConf_ManualRepayOff() {
        String assetId = "someAssetId";
        String uid = "someUid";
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(true);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.repayToolSwitchAccountingConfigConf(assetId, uid);

        assertFalse(result);
    }

    @Test
    public void testFreeRepaySwitchAccountingConfigConf_AllConditionsMet() {
        String assetId = "someAssetId";
        String uid = "someUid";
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(true);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        grayConfig.setCompleted(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.freeRepaySwitchAccountingConfigConf(assetId, uid);

        assertTrue(result);
    }

    @Test
    public void testFreeRepaySwitchAccountingConfigConf_SomeConditionsNotMet() {
        String assetId = "someAssetId";
        String uid = "someUid";
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(false);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        grayConfig.setCompleted(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.freeRepaySwitchAccountingConfigConf(assetId, uid);

        assertFalse(result);
    }

    @Test
    public void testFreeRepaySwitchAccountingConfigConf_ManualRepayOff() {
        String assetId = "someAssetId";
        String uid = "someUid";
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(true);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.freeRepaySwitchAccountingConfigConf(assetId, uid);

        assertFalse(result);
    }

    @Test
    public void changeNewRuleGrayConfigConf() {
        String assetId = "someAssetId";
        String uid = "someUid";

        Map<String, List<String>> map = Maps.newHashMap();
        map.put(assetId,Lists.newArrayList(uid));
        when(configs.getChangeNewRuleGrayUidConf()).thenReturn(map);
//        mockFundRepayRuleSwitchNew();

        boolean result = repayRuleConfigGray.changeNewRuleGrayConfigConf(assetId, uid,RepayWay.MANUAL_REPAY);

        assertTrue(result);

        boolean result1 = repayRuleConfigGray.changeNewRuleGrayConfigConf(assetId, uid,RepayWay.AO_OFFLINE);

        assertFalse(result1);
    }


    private void mockManualRepayGray() {
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        Map<String, List<String>> assetGray = new HashMap<>();
        assetGray.put("asset1", Lists.newArrayList("12"));
        grayConfig.setAssetGray(assetGray);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();
    }

    private void mockManualRepayAllGray() {
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        grayConfig.setCompleted(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        mockFundRepayRuleSwitchNew();
    }

    private void mockFundRepayRuleSwitchNew() {
        Map<String, Map<String, List<String>>> fundStandardBusinessGray = new HashMap<>();
        Map<String, List<String>> assetGray = new HashMap<>();
        assetGray.put(Constants.FUND_ALL_BANK_GRAY, Lists.newArrayList());
        fundStandardBusinessGray.put(Constants.FUND_REPAY_CHECK_GRAY, assetGray);
        when(configs.getFundStandardBusinessGray()).thenReturn(JSONObject.parseObject(JSONObject.toJSONString(fundStandardBusinessGray)));
    }


    @Test
    public void maxExceedStatusGrayConfig(){
        when(configs.getMaxExceedStatusGrayUidConf()).thenReturn(Lists.newArrayList());
        boolean result = repayRuleConfigGray.maxExceedStatusGrayConfig("uiddd");
        assertFalse(result);

        when(configs.getMaxExceedStatusGrayUidConf()).thenReturn(Lists.newArrayList("u"));
        boolean result1 = repayRuleConfigGray.maxExceedStatusGrayConfig("uiddd");
        assertTrue(result1);

        when(configs.getMaxExceedStatusGrayUidConf()).thenReturn(Lists.newArrayList("1"));
        boolean result2 = repayRuleConfigGray.maxExceedStatusGrayConfig("uiddd");
        assertFalse(result2);
    }

}