package cn.caijiajia.hbloandeal.service.lendv4.trialScheme;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.bo.configs.MoreThanRateConfig;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.RaiseWithReductionBo;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.TrialSchemeV2Service;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LendRateManage 单元测试类
 * 基于JDK17,覆盖所有公共和私有方法
 *
 * @author gyk
 */
public class LendRateManageTest extends BaseMockTest {

    @InjectMocks
    private LendRateManage lendRateManage;

    @Mock
    private Configs configs;

    @Mock
    private TrialSchemeV2Service trialSchemeV2Service;

    @Mock
    private AssetBankConfigService assetBankConfigService;

    @Mock
    private FeatureHubLendService featureHubLendService;

    @Mock
    private LogMonitorService logMonitorService;

    @Mock
    private LendSchemeConfigs schemeConfigs;

    @Mock
    private LendUpgradeConfigs upgradeConfigs;

    @Mock
    private LendV2CacheService cacheService;

    /**
     * 测试场景1: 轻资产银行利率管理
     * 验证轻资产走原始逻辑
     */
    @Test
    public void testLendRateManage_LightAssetBank() {
        // 准备测试数据
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        RateInfo rateInfo = RateInfo.builder().rate("7.2%").build();

        // Mock配置
        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(true);
        when(trialSchemeV2Service.buildLightRateInfo(any(), eq(assetBank), eq(stage), any(), any(), eq("testToken")))
                .thenReturn(rateInfo);

        // 执行测试
        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getRateInfo());
        assertEquals("7.2%", result.getRateInfo().getRate());
        verify(trialSchemeV2Service, times(1)).buildLightRateInfo(any(), any(), any(), any(), any(), any());
    }

    /**
     * 测试场景2: 重资产原逻辑(灰度配置为0)
     */
    @Test
    public void testLendRateManage_HeavyAssetOldLogic() {
        String assetBank = "JSBANK";
        String assetProductId = "JSBANK_001";
        Integer stage = 12;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        TryLendV2Info tryLendV2Info = new TryLendV2Info();

        RateInfo rateInfo = RateInfo.builder().rate("8.5%").build();

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(0);
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(trialSchemeV2Service.buildHeavyRateInfo(any(), any(), any(), any(), any())).thenReturn(rateInfo);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, tryLendV2Info, new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getRateInfo());
        assertEquals("8.5%", result.getRateInfo().getRate());
        verify(trialSchemeV2Service, times(1)).buildHeavyRateInfo(any(), any(), any(), any(), any());
    }

    /**
     * 测试场景3: 重资产新流程(灰度配置为1,无竞品对齐)
     */
    @Test
    public void testLendRateManage_HeavyAssetNewLogic() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        LendRateConstraintConfigBo constraintConfig = toObject("mockData/LendRateConstraintConfig.json", LendRateConstraintConfigBo.class);
        Map<String, LendRateConfigBo> lendRateConfigBo = JSON.parseObject(
                toJsonString("mockData/LendRateConfig.json"),
                new TypeReference<Map<String, LendRateConfigBo>>() {});

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
    }

    /**
     * 测试场景4: 重资产新流程-竞品对齐灰度开启
     */
    @Test
    public void testLendRateManage_WithCompetingProductsAlignment() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        LendRateConstraintConfigBo constraintConfig = toObject("mockData/LendRateConstraintConfig.json", LendRateConstraintConfigBo.class);
        Map<String, LendRateConfigBo> lendRateConfigBo = JSON.parseObject(
                toJsonString("mockData/LendRateConfig.json"),
                new TypeReference<Map<String, LendRateConfigBo>>() {});

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(1);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
    }

    /**
     * 测试场景5: 重资产新流程扩展配置(日息费)
     */
    @Test
    public void testLendRateManage_WithExtendConfig() {
        String assetBank = "JSBANK";
        String assetProductId = "JSBANK_001";
        Integer stage = 6;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        LendRateConstraintConfigBo constraintConfig = toObject("mockData/LendRateConstraintConfig.json", LendRateConstraintConfigBo.class);
        Map<String, LendRateConfigBo> lendRateConfigExtend = JSON.parseObject(
                toJsonString("mockData/LendRateConfigExtend.json"),
                new TypeReference<Map<String, LendRateConfigBo>>() {});
        Map<String, OtherLendAreaConfig> otherLendAreaInfo = JSON.parseObject(
                toJsonString("mockData/OtherLendAreaConfig.json"),
                new TypeReference<Map<String, OtherLendAreaConfig>>() {});

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigExtend);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(1);
        when(schemeConfigs.getOtherLendAreaInfo()).thenReturn(otherLendAreaInfo);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
    }

    /**
     * 测试场景6: 重资产新流程异常降级
     */
    @Test
    public void testLendRateManage_HeavyAssetNewLogic_Exception() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        TrialSchemeV2Req req = new TrialSchemeV2Req();

        RateInfo rateInfo = RateInfo.builder().rate("fallback").build();

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenThrow(new RuntimeException("Config error"));
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(trialSchemeV2Service.buildHeavyRateInfo(any(), any(), any(), any(), any())).thenReturn(rateInfo);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, tryLendV2Info, new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getRateInfo());
        assertEquals("fallback", result.getRateInfo().getRate());
    }

    /**
     * 测试场景7: 借款5.0标识测试
     */
    @Test
    public void testLendRateManage_LendV5Flag() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;
        LendSchemeTrailResp lendSchemeTrailResp = toObject("mockData/LendV2PageConfig.json", LendSchemeTrailResp.class);
        CouponBuildInfo couponBuildInfo = toObject("mockData/CouponBuildInfo.json", CouponBuildInfo.class);
        LendRateConstraintConfigBo constraintConfig = toObject("mockData/LendRateConstraintConfig.json", LendRateConstraintConfigBo.class);
        Map<String, LendRateConfigBo> lendV5RateConfig = JSON.parseObject(
                toJsonString("mockData/LendRateConfig.json"),
                new TypeReference<Map<String, LendRateConfigBo>>() {});

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(upgradeConfigs.getLendV5RateConfig()).thenReturn(lendV5RateConfig);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                true, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        assertNull(result.getRateInfo());
    }

    /**
     * 测试场景8: FeatureHub灰度命中
     */
    @Test
    public void testHitGrayByFeatureHub_Hit() {
        ParameterThreadLocal.setUid("test-uid-123");

        String dataStr = "[{\"UID\":\"test-uid-123\",\"clc_usr_grp_test\":\"1\"}]";
        List<Map<String, String>> maps = JSON.parseObject(dataStr, new TypeReference<List<Map<String, String>>>() {});

        when(featureHubLendService.getFeatureValues(eq("test-uid-123"), any(), eq(1000)))
                .thenReturn(maps);

        List<LendFeatureHubInfo> featureHubList = Lists.newArrayList();
        LendFeatureHubInfo info = new LendFeatureHubInfo();
        info.setKey("clc_usr_grp_test");
        info.setValue("1");
        featureHubList.add(info);

        boolean result = lendRateManage.hitGrayByFeatureHub(featureHubList, 1000);

        assertTrue(result);
        verify(featureHubLendService, times(1)).getFeatureValues(any(), any(), any());
    }

    /**
     * 测试场景9: FeatureHub灰度未命中
     */
    @Test
    public void testHitGrayByFeatureHub_NotHit() {
        ParameterThreadLocal.setUid("test-uid-456");

        String dataStr = "[{\"UID\":\"test-uid-456\",\"clc_usr_grp_test\":\"0\"}]";
        List<Map<String, String>> maps = JSON.parseObject(dataStr, new TypeReference<List<Map<String, String>>>() {});

        when(featureHubLendService.getFeatureValues(any(), any(), anyInt())).thenReturn(maps);

        List<LendFeatureHubInfo> featureHubList = Lists.newArrayList();
        LendFeatureHubInfo info = new LendFeatureHubInfo();
        info.setKey("clc_usr_grp_test");
        info.setValue("1");  // 期望值是1,但实际返回0
        featureHubList.add(info);

        boolean result = lendRateManage.hitGrayByFeatureHub(featureHubList, 1000);

        assertFalse(result);
    }

    /**
     * 测试场景10: FeatureHub灰度列表为空
     */
    @Test
    public void testHitGrayByFeatureHub_EmptyList() {
        ParameterThreadLocal.setUid("test-uid-789");

        List<LendFeatureHubInfo> featureHubList = Lists.newArrayList();

        boolean result = lendRateManage.hitGrayByFeatureHub(featureHubList, 1000);

        assertTrue(result);  // 空列表返回true
        verify(featureHubLendService, never()).getFeatureValues(any(), any(), any());
    }

    /**
     * 测试场景11: FeatureHub灰度异常降级
     */
    @Test
    public void testHitGrayByFeatureHub_Exception() {
        ParameterThreadLocal.setUid("test-uid-error");

        when(featureHubLendService.getFeatureValues(any(), any(), anyInt()))
                .thenThrow(new RuntimeException("FeatureHub error"));

        List<LendFeatureHubInfo> featureHubList = Lists.newArrayList();
        LendFeatureHubInfo info = new LendFeatureHubInfo();
        info.setKey("clc_usr_grp_test");
        info.setValue("1");
        featureHubList.add(info);

        boolean result = lendRateManage.hitGrayByFeatureHub(featureHubList, 1000);

        assertTrue(result);  // 异常时返回true(降级策略)
    }

    /**
     * 测试场景12: 利率格式化-百分号展示
     */
    @Test
    public void testRateDecimalToStr_Percent() {
        BigDecimal rate = new BigDecimal("0.072");  // 7.2%年化

        // 日利率百分号
        String dayPercent = LendRateManage.rateDecimalToStr(rate, "PERCENT", 360);
        assertEquals("0.02%", dayPercent);

        // 期利率百分号(6期)
        String stagePercent = LendRateManage.rateDecimalToStr(rate, "PERCENT", 6);
        assertEquals("1.2%", stagePercent);

        // 年利率百分号
        String yearPercent = LendRateManage.rateDecimalToStr(rate, "PERCENT", 1);
        assertEquals("7.2%", yearPercent);
    }

    /**
     * 测试场景13: 利率格式化-千分号展示
     */
    @Test
    public void testRateDecimalToStr_Thousand() {
        BigDecimal rate = new BigDecimal("0.072");

        // 日利率千分号
        String dayThousand = LendRateManage.rateDecimalToStr(rate, "THOUSAND", 360);
        assertEquals("0.2‰", dayThousand);

        // 期利率千分号(12期)
        String stageThousand = LendRateManage.rateDecimalToStr(rate, "THOUSAND", 12);
        assertEquals("6‰", stageThousand);

        // 年利率千分号
        String yearThousand = LendRateManage.rateDecimalToStr(rate, "THOUSAND", 1);
        assertEquals("72‰", yearThousand);
    }

    /**
     * 测试场景14: 利率格式化-小数点展示
     */
    @Test
    public void testRateDecimalToStr_Number() {
        BigDecimal rate = new BigDecimal("0.072");

        // 日利率小数点
        String dayNumber = LendRateManage.rateDecimalToStr(rate, "NUMBER", 360);
        assertEquals("0.0002", dayNumber);

        // 期利率小数点(6期)
        String stageNumber = LendRateManage.rateDecimalToStr(rate, "NUMBER", 6);
        assertEquals("0.012", stageNumber);

        // 年利率小数点
        String yearNumber = LendRateManage.rateDecimalToStr(rate, "NUMBER", 1);
        assertEquals("0.072", yearNumber);
    }

    /**
     * 测试场景15: 利率格式化-千元文案
     */
    @Test
    public void testRateDecimalToStr_ThousandMessage() {
        BigDecimal rate = new BigDecimal("0.036");  // 3.6%年化

        // 日利率千元文案
        String dayThousandMsg = LendRateManage.rateDecimalToStr(rate, "THOUSAND_MESSAGE", 360);
        assertEquals("0.1", dayThousandMsg);  // 0.036/360*1000 = 0.1
    }

    /**
     * 测试场景16: 利率格式化-万元文案
     */
    @Test
    public void testRateDecimalToStr_TenThousandMessage() {
        BigDecimal rate = new BigDecimal("0.072");  // 7.2%年化

        // 日利率万元文案
        String dayTenThousandMsg = LendRateManage.rateDecimalToStr(rate, "TEN_THOUSAND_MESSAGE", 360);
        assertEquals("2", dayTenThousandMsg);  // 0.072/360*10000 = 2
    }

    /**
     * 测试场景17: 利率格式化-空值处理
     */
    @Test
    public void testRateDecimalToStr_Null() {
        String result = LendRateManage.rateDecimalToStr(null, "PERCENT", 360);
        assertNull(result);
    }

    /**
     * 测试场景18: 利率格式化-去除尾部零
     */
    @Test
    public void testRateDecimalToStr_StripTrailingZeros() {
        BigDecimal rate = new BigDecimal("0.100");  // 10%年化

        String yearPercent = LendRateManage.rateDecimalToStr(rate, "PERCENT", 1);
        assertEquals("10%", yearPercent);  // 10.00% -> 10%
    }

    /**
     * 测试场景19: 利率格式化-默认类型(百分号)
     */
    @Test
    public void testRateDecimalToStr_DefaultType() {
        BigDecimal rate = new BigDecimal("0.06");

        String result = LendRateManage.rateDecimalToStr(rate, "UNKNOWN_TYPE", 1);
        assertEquals("6%", result);  // 默认按百分号处理
    }

    /**
     * 测试场景20: 测试有优惠券且选择优惠券时realAnnualFeeRate大于lendRateIRRPreposition
     */
    @Test
    public void testLendRateManage_WithCouponAndRealRateGreater() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;

        // 构造lendSchemeTrailResp,使realAnnualFeeRate > lendRateIRRPreposition
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setLendRateIRRPreposition(new BigDecimal("0.072")); // 7.2%
        lendSchemeTrailResp.setRealAnnualFeeRate(new BigDecimal("0.10")); // 10% (大于7.2%)
        lendSchemeTrailResp.setRiskPricing(new BigDecimal("0.08"));
        lendSchemeTrailResp.setLendDays(30);

        // 构造还款计划
        RepayPlanBo plan1 = new RepayPlanBo();
        plan1.setFee(1000);
        plan1.setWarrantyFee(500);
        lendSchemeTrailResp.setRepayPlans(Arrays.asList(plan1));

        // 构造有效优惠券
        CouponBo couponBo = new CouponBo();
        couponBo.setCouponId("coupon-001");
        couponBo.setEffective(true);

        CouponDto couponDto = new CouponDto();
        couponDto.setCouponBoList(Arrays.asList(couponBo));

        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        couponBuildInfo.setCouponDto(couponDto);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setCouponId("coupon-001");
        req.setLoanLifeToken("testToken");

        LendRateConstraintConfigBo constraintConfig = new LendRateConstraintConfigBo();
        constraintConfig.setHaveCouponRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setDeletedRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoInterestMessage("0息费");
        constraintConfig.setRealRateIrrUp("0.37");
        constraintConfig.setLendRateIrrUp("0.36");

        Map<String, LendRateConfigBo> lendRateConfigBo = new HashMap<>();
        LendRateConfigBo configBo = new LendRateConfigBo();
        configBo.setRate("年化综合息费率: {$yearPercent}");
        configBo.setRateDefault("年化综合息费率: {$yearPercent}");
        configBo.setAmountRate("金额利率: {$dayPercent}");
        configBo.setAmountRateDefault("金额利率默认: {$dayPercent}");
        configBo.setRepayWayRate("还款方式: {$stagePercent}");
        configBo.setRepayWayRateDefault("还款方式默认: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(DEFAULT, configBo);

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        assertNotNull(result.getLendRateResp().getLendRateMappingInfo());
        // 验证使用了lendRateIRRPreposition(因为realAnnualFeeRate更大)
        assertEquals("7.20%", result.getLendRateResp().getLendRateMappingInfo().getLendRateMapping().getYearPercent());
    }

    /**
     * 测试场景21: 测试选择权益时使用风险定价作为划线利率
     */
    @Test
    public void testLendRateManage_WithEquityUseRiskIrr() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;

        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setLendRateIRRPreposition(new BigDecimal("0.072")); // 7.2%
        lendSchemeTrailResp.setRealAnnualFeeRate(new BigDecimal("0.05")); // 5%
        lendSchemeTrailResp.setRiskPricing(new BigDecimal("0.08")); // 8% 风险定价
        lendSchemeTrailResp.setLendDays(30);

        RepayPlanBo plan = new RepayPlanBo();
        plan.setFee(1000);
        plan.setWarrantyFee(200);
        lendSchemeTrailResp.setRepayPlans(Arrays.asList(plan));

        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setHasSelectedEquity(true);  // 勾选权益
        req.setLoanLifeToken("testToken");

        LendRateConstraintConfigBo constraintConfig = new LendRateConstraintConfigBo();
        constraintConfig.setHaveCouponRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setDeletedRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoInterestMessage("0息费");
        constraintConfig.setRealRateIrrUp("0.37");
        constraintConfig.setLendRateIrrUp("0.36");

        Map<String, LendRateConfigBo> lendRateConfigBo = new HashMap<>();
        LendRateConfigBo configBo = new LendRateConfigBo();
        configBo.setRate("年化: {$yearPercent}");
        configBo.setRateDefault("年化: {$yearPercent}");
        configBo.setAmountRate("金额: {$dayPercent}");
        configBo.setAmountRateDefault("金额: {$dayPercent}");
        configBo.setRepayWayRate("还款: {$stagePercent}");
        configBo.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(DEFAULT, configBo);

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);
        when(cacheService.queryCanUseEquity("testToken")).thenReturn(true);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        // 验证划线利率使用了风险定价(8%)
        assertEquals("8.00%", result.getLendRateResp().getLendRateMappingInfo().getLendRateDeleteMapping().getYearPercentDelete());
    }



    /**
     * 测试场景23: 测试利率为0时的特殊展示
     */
    @Test
    public void testLendRateManage_ZeroRate() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;

        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setLendRateIRRPreposition(BigDecimal.ZERO); // 0利率
        lendSchemeTrailResp.setRealAnnualFeeRate(BigDecimal.ZERO);
        lendSchemeTrailResp.setRiskPricing(BigDecimal.ZERO);
        lendSchemeTrailResp.setLendDays(30);

        RepayPlanBo plan = new RepayPlanBo();
        plan.setFee(0);
        plan.setWarrantyFee(0);
        lendSchemeTrailResp.setRepayPlans(Arrays.asList(plan));

        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        LendRateConstraintConfigBo constraintConfig = new LendRateConstraintConfigBo();
        constraintConfig.setHaveCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setNoCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setDeletedRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoInterestMessage("恭喜您,本次借款0息费!");
        constraintConfig.setRealRateIrrUp("0.37");
        constraintConfig.setLendRateIrrUp("0.36");

        Map<String, LendRateConfigBo> lendRateConfigBo = new HashMap<>();
        LendRateConfigBo configBo = new LendRateConfigBo();
        configBo.setRate("年化: {$yearPercent}");
        configBo.setRateDefault("年化: {$yearPercent}");
        configBo.setAmountRate("金额: {$dayPercent}");
        configBo.setAmountRateDefault("金额: {$dayPercent}");
        configBo.setRepayWayRate("还款: {$stagePercent}");
        configBo.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(DEFAULT, configBo);

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        // 验证0利率时显示特殊文案
        assertEquals("0.00%", result.getLendRateResp().getLendRateMappingInfo().getLendRateMapping().getYearPercent());
    }

    /**
     * 测试场景24: 测试包含删除线但无差异的情况
     */
    @Test
    public void testLendRateManage_WithDeleteLineNoDifference() {
        String assetBank = "MSXF_TEST";
        String assetProductId = "MSXF_TEST";
        Integer stage = 6;

        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setLendRateIRRPreposition(new BigDecimal("0.072")); // 7.2%
        lendSchemeTrailResp.setRealAnnualFeeRate(new BigDecimal("0.072")); // 7.2% (相同)
        lendSchemeTrailResp.setRiskPricing(new BigDecimal("0.072"));
        lendSchemeTrailResp.setLendDays(30);

        RepayPlanBo plan = new RepayPlanBo();
        plan.setFee(1000);
        plan.setWarrantyFee(200);
        lendSchemeTrailResp.setRepayPlans(Arrays.asList(plan));

        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        LendRateConstraintConfigBo constraintConfig = new LendRateConstraintConfigBo();
        constraintConfig.setHaveCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setNoCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setDeletedRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoInterestMessage("0息费");
        constraintConfig.setRealRateIrrUp("0.37");
        constraintConfig.setLendRateIrrUp("0.36");

        Map<String, LendRateConfigBo> lendRateConfigBo = new HashMap<>();
        LendRateConfigBo configBo = new LendRateConfigBo();
        configBo.setRate("年化: {$yearPercent} {$yearPercentDelete}");  // 包含删除线
        configBo.setRateDefault("年化: {$yearPercent}");  // 无差异时使用的模板
        configBo.setAmountRate("金额: {$dayPercent}");
        configBo.setAmountRateDefault("金额: {$dayPercent}");
        configBo.setRepayWayRate("还款: {$stagePercent}");
        configBo.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(DEFAULT, configBo);

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        // 验证无差异时使用默认模板
        assertEquals("年化: {$yearPercent}", result.getLendRateResp().getRateTemplate());
    }

    /**
     * 测试场景25: 测试日息费文案构建
     */
    @Test
    public void testLendRateManage_DayInterestMessage() {
        String assetBank = "JSBANK";
        String assetProductId = "JSBANK_001";
        Integer stage = 6;

        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setLendRateIRRPreposition(new BigDecimal("0.072"));
        lendSchemeTrailResp.setRealAnnualFeeRate(new BigDecimal("0.06"));
        lendSchemeTrailResp.setRiskPricing(new BigDecimal("0.08"));
        lendSchemeTrailResp.setLendDays(30);  // 30天

        // 总费用: (3000 + 1500) / 30 = 150分 = 1.5元/天
        RepayPlanBo plan1 = new RepayPlanBo();
        plan1.setFee(2000);
        plan1.setWarrantyFee(1000);
        RepayPlanBo plan2 = new RepayPlanBo();
        plan2.setFee(1000);
        plan2.setWarrantyFee(500);
        lendSchemeTrailResp.setRepayPlans(Arrays.asList(plan1, plan2));

        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        LendRateConstraintConfigBo constraintConfig = new LendRateConstraintConfigBo();
        constraintConfig.setHaveCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setNoCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setDeletedRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoInterestMessage("0息费");
        constraintConfig.setRealRateIrrUp("0.37");
        constraintConfig.setLendRateIrrUp("0.36");

        Map<String, LendRateConfigBo> lendRateConfigBo = new HashMap<>();
        LendRateConfigBo configBo = new LendRateConfigBo();
        configBo.setRate("日息费: {$dayInterestMessage}元");  // 使用日息费
        configBo.setRateDefault("日息费: {$dayInterestMessage}元");
        configBo.setAmountRate("息费平均每天{$dayInterestMessage}元");
        configBo.setAmountRateDefault("息费平均每天{$dayInterestMessage}元");
        configBo.setRepayWayRate("还款: {$stagePercent}");
        configBo.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(DEFAULT, configBo);

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        // 验证日息费计算: (2000+1000+1000+500)/100/30 = 1.5元
        assertEquals("1.5", result.getLendRateResp().getLendRateMappingInfo().getLendRateMapping().getDayInterestMessage());
    }

    /**
     * 测试场景26: 测试资金包优先匹配配置
     */
    @Test
    public void testLendRateManage_AssetIdPriority() {
        String assetBank = "JSBANK";
        String assetId = "JSBANK_SPECIAL_001";  // 特殊资金包
        Integer stage = 6;

        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setLendRateIRRPreposition(new BigDecimal("0.072"));
        lendSchemeTrailResp.setRealAnnualFeeRate(new BigDecimal("0.06"));
        lendSchemeTrailResp.setRiskPricing(new BigDecimal("0.08"));
        lendSchemeTrailResp.setLendDays(30);

        RepayPlanBo plan = new RepayPlanBo();
        plan.setFee(1000);
        plan.setWarrantyFee(500);
        lendSchemeTrailResp.setRepayPlans(Arrays.asList(plan));

        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("testToken");

        LendRateConstraintConfigBo constraintConfig = new LendRateConstraintConfigBo();
        constraintConfig.setHaveCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setNoCouponRateType(RATE_TYPE_LEND_RATE_IRR);
        constraintConfig.setDeletedRateType(RATE_TYPE_REAL_RATE_IRR);
        constraintConfig.setNoInterestMessage("0息费");
        constraintConfig.setRealRateIrrUp("0.37");
        constraintConfig.setLendRateIrrUp("0.36");

        Map<String, LendRateConfigBo> lendRateConfigBo = new HashMap<>();

        // 资金包特殊配置
        LendRateConfigBo assetIdConfig = new LendRateConfigBo();
        assetIdConfig.setRate("【资金包特殊】年化: {$yearPercent}");
        assetIdConfig.setRateDefault("【资金包特殊】年化: {$yearPercent}");
        assetIdConfig.setAmountRate("金额: {$dayPercent}");
        assetIdConfig.setAmountRateDefault("金额: {$dayPercent}");
        assetIdConfig.setRepayWayRate("还款: {$stagePercent}");
        assetIdConfig.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(assetId, assetIdConfig);

        // 银行通用配置
        LendRateConfigBo bankConfig = new LendRateConfigBo();
        bankConfig.setRate("【银行通用】年化: {$yearPercent}");
        bankConfig.setRateDefault("【银行通用】年化: {$yearPercent}");
        bankConfig.setAmountRate("金额: {$dayPercent}");
        bankConfig.setAmountRateDefault("金额: {$dayPercent}");
        bankConfig.setRepayWayRate("还款: {$stagePercent}");
        bankConfig.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(assetBank, bankConfig);

        // 默认配置
        LendRateConfigBo defaultConfig = new LendRateConfigBo();
        defaultConfig.setRate("【默认】年化: {$yearPercent}");
        defaultConfig.setRateDefault("【默认】年化: {$yearPercent}");
        defaultConfig.setAmountRate("金额: {$dayPercent}");
        defaultConfig.setAmountRateDefault("金额: {$dayPercent}");
        defaultConfig.setRepayWayRate("还款: {$stagePercent}");
        defaultConfig.setRepayWayRateDefault("还款: {$stagePercent}");
        // dialog字段类型为TryLendResp.ConfirmInfo,测试中可以不设置
        lendRateConfigBo.put(DEFAULT, defaultConfig);

        when(configs.getMoreThanRateConfig()).thenReturn(new MoreThanRateConfig());
        when(configs.getLendRateGrayConfig()).thenReturn(1);
        when(configs.getLendRateConfig()).thenReturn(lendRateConfigBo);
        when(configs.getLendRateConstraintConfig()).thenReturn(constraintConfig);
        when(configs.getLendRateFeatureHubListGray()).thenReturn(
                LendRateFeatureHubGrayBo.builder().timeOutTime(10000).build());
        when(assetBankConfigService.isLightAssetBank(assetBank)).thenReturn(false);
        when(schemeConfigs.getLendAlignmentCompetingProductsGray()).thenReturn(0);

        LendRateManageResp result = lendRateManage.lendRateManage(
                false, new TryLendV2Info(), new RaiseWithReductionBo(),
                assetBank, assetId, stage, lendSchemeTrailResp, couponBuildInfo, req);

        assertNotNull(result);
        assertNotNull(result.getLendRateResp());
        // 验证优先使用资金包配置
        assertEquals("【资金包特殊】年化: {$yearPercent}", result.getLendRateResp().getRateTemplate());
    }
}
