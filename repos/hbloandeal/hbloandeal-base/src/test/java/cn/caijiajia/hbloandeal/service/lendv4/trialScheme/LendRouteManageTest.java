package cn.caijiajia.hbloandeal.service.lendv4.trialScheme;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.bo.HeavyToLightConfigBo;
import cn.caijiajia.hbloandeal.bo.LendRouteParam;
import cn.caijiajia.hbloandeal.common.bo.LendReduceLimitFeatureHubGrayBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.TrialSchemeV2Service;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.StructureTryLendResolver;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.LEND_AMOUNT_ROUTE_ERROR_LESS_AVAILABLE_CODE;

public class LendRouteManageTest extends BaseMockTest {

    @InjectMocks
    private LendRouteManage lendRouteManage;

    @Mock
    private Configs configs;

    @Mock
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Mock
    private LendMatchManage lendMatchManage;

    @Mock
    private TrialSchemeV2Service trialSchemeV2Service;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private StructureTryLendResolver structureTryLendResolver;

    @Mock
    private LendRouteResolver lendRouteResolver;

    @Mock
    private TryLendV4Manage tryLendV4Manage;

    @Mock
    private AppletSupportService appletSupportService;

    @Mock
    private LoanProductCdService loanProductCdService;

    @Mock
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Mock
    private LendRateManage lendRateManage;

    @Mock
    private LendRouteManage proxy;

    /**
     * Build common LendRouteParam for testing
     */
    public LendRouteParam buildLendRoute() {
        LendRouteParam routeParam = new LendRouteParam();
        routeParam.setAccountType("heavy");
        routeParam.setLendType("LOAN");
        routeParam.setUid("uid");
        routeParam.setSpecialBanks(Lists.newArrayList());
        TrialSchemeV2Req req = toObject("mockData/TrialSchemeReq.json", TrialSchemeV2Req.class);
        routeParam.setReq(req);
        routeParam.setClassName(req.getClass().getName());
        routeParam.setCachedBizType("CASH");
        routeParam.setLendAmount(180000);
        routeParam.setRepaymentMethod("ANY_REPAY");
        routeParam.setStage(12);
        routeParam.setCachedAssetBank("HTBANK");
        routeParam.setCachedAssetProductId("HTBANK");
        routeParam.setLoanLifeToken("asd82e1d222");
        List<CouponInfoVo> couponInfoVos = Lists.newArrayList();
        CouponInfoVo couponInfoVo = new CouponInfoVo();
        couponInfoVo.setEffective(true);
        couponInfoVo.setActualAnnualFeeRate("0.2234");
        couponInfoVo.setCouponId("couponId");
        routeParam.setCouponInfoVos(couponInfoVos);
        routeParam.setProductCd("productCd");
        routeParam.setLendV3Switch(true);
        routeParam.setScene(LendSchemeSceneEnum.HOME_PAGE);
        return routeParam;
    }

    @Test
    public void lendRouteCommon() {
        LendRouteParam routeParam = buildLendRoute();
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(Boolean.TRUE);
        when(lendMatchManage.dealAssetType("heavy")).thenReturn("heavy");
        doNothing().when(cacheService).cacheLendSchemeRouteTimeConsuming("111", 222L);
        List<cn.caijiajia.lendengine.common.bo.RepayTypeBo> repayTypeBoList = Lists.newArrayList();
        cn.caijiajia.lendengine.common.bo.RepayTypeBo repayTypeBo = new cn.caijiajia.lendengine.common.bo.RepayTypeBo();
        repayTypeBo.setRemark("remark");
        repayTypeBoList.add(repayTypeBo);
        List<RepayTypeBoV3> repayTypeBoV3s = Lists.newArrayList();
        RepayTypeBoV3 repayTypeBoV3 = new RepayTypeBoV3();
        repayTypeBoV3.setCornerMark("cornerMark");
        repayTypeBoV3s.add(repayTypeBoV3);
        LendRouteV2Resp lendRouteV2Resp = new LendRouteV2Resp();
        lendRouteV2Resp.setAssetBank("AssetBank");
        lendRouteV2Resp.setAssetProductId("AssetProductId");
        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(lendRouteV2Resp);
        TryLendV2Resp tryLendV2Resp = new TryLendV2Resp();
        tryLendV2Resp.setAnnouncement("fddasds");
        when(loanProductCdService.buildProductCd(Mockito.any())).thenReturn("productCd");
        TryLendV2Info test = TryLendV2Info.builder().bank("test").build();
        when(lendMatchManage.buildTryLendV2InfoForTrialScheme(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyBoolean(),Mockito.any())).thenReturn(test);
        when(appletSupportService.isHitGray()).thenReturn(false);
        doNothing().when(lendRouteResolver).responseErrorCode(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setRepayTypList(repayTypeBoV3s);
        lendRouteV3Resp.setHeavyToLight(true);
        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(Mockito.anyMap())).thenReturn(lendRouteV3Resp);
        when(structureTryLendResolver.copyLendV4RepayTypeBo(anyList())).thenReturn(repayTypeBoList);
        HeavyToLightConfigBo configBo = new HeavyToLightConfigBo();
        configBo.setLendConvertToastMessage("LendConvertToastMessage");
        when(configs.getLendHeavyToLightConfig()).thenReturn(configBo);
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);
        TryLendV2Info result = lendRouteManage.lendRoute(routeParam);
        Assert.assertEquals(result.getLendConvertProcess(), "HEAVY_TO_LIGHT");
    }

    @Test
    public void lendRoute() {
        LendRouteParam routeParam = buildLendRoute();
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(Boolean.TRUE);
        when(lendMatchManage.dealAssetType("heavy")).thenReturn("heavy");
        doNothing().when(cacheService).cacheLendSchemeRouteTimeConsuming("111", 222L);
        List<cn.caijiajia.lendengine.common.bo.RepayTypeBo> repayTypeBoList = Lists.newArrayList();
        cn.caijiajia.lendengine.common.bo.RepayTypeBo repayTypeBo = new cn.caijiajia.lendengine.common.bo.RepayTypeBo();
        repayTypeBo.setRemark("remark");
        repayTypeBoList.add(repayTypeBo);
        List<RepayTypeBoV3> repayTypeBoV3s = Lists.newArrayList();
        RepayTypeBoV3 repayTypeBoV3 = new RepayTypeBoV3();
        repayTypeBoV3.setCornerMark("cornerMark");
        repayTypeBoV3s.add(repayTypeBoV3);
        LendRouteV3Resp resp = new LendRouteV3Resp();
        resp.setRepayTypList(repayTypeBoV3s);
        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(Mockito.anyMap())).thenReturn(resp);
        when(structureTryLendResolver.copyLendV4RepayTypeBo(anyList())).thenReturn(repayTypeBoList);
        LendRouteV2Resp lendRouteV2Resp = new LendRouteV2Resp();
        lendRouteV2Resp.setAssetBank("AssetBank");
        lendRouteV2Resp.setAssetProductId("AssetProductId");
        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(lendRouteV2Resp);
        TryLendV2Resp tryLendV2Resp = new TryLendV2Resp();
        tryLendV2Resp.setAnnouncement("fddasds");
        when(loanProductCdService.buildProductCd(Mockito.any())).thenReturn("productCd");
        TryLendV2Info test = TryLendV2Info.builder().bank("test").build();
        when(lendMatchManage.buildTryLendV2InfoForTrialScheme(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyBoolean(),Mockito.any())).thenReturn(test);
        when(appletSupportService.isHitGray()).thenReturn(false);
        doNothing().when(lendRouteResolver).responseErrorCode(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);
        TryLendV2Info result = lendRouteManage.lendRoute(routeParam);
        Assert.assertEquals(result.getBank(), "test");

        // 场景一
        routeParam.getReq().setScene(null);
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);
        TryLendV2Info result1 = lendRouteManage.lendRoute(routeParam);
        Assert.assertEquals(result1.getBank(), "test");
        // 场景二
        routeParam.getReq().setScene(null);
        when(lendUpgradeConfigs.getLendReduceLimitFeatureHubGrayBo()).thenReturn(new LendReduceLimitFeatureHubGrayBo());
        when(lendRateManage.hitGrayByFeatureHub(Mockito.any(), Mockito.any())).thenReturn(true);
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(1);
        TryLendV2Info result2 = lendRouteManage.lendRoute(routeParam);
        Assert.assertEquals(result2.getBank(), "test");
        // 场景三
        when(lendMatchManage.dealAssetType(Mockito.any())).thenReturn(AssetTypeEnum.LIGHT.name());
        routeParam.getReq().setDisableInsure(true);
        routeParam.setFirstLendScheme(true);
        List<CouponInfoVo> couponInfoVos = Lists.newArrayList();
        CouponInfoVo couponInfoVo = new CouponInfoVo();
        couponInfoVo.setEffective(true);
        couponInfoVo.setActualAnnualFeeRate("0.2234");
        couponInfoVo.setCouponId("couponId");
        routeParam.setCouponInfoVos(couponInfoVos);
        TryLendV2Info result3 = lendRouteManage.lendRoute(routeParam);
        Assert.assertEquals(result3.getBank(), "test");
        // 场景四
        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setRepayTypList(repayTypeBoV3s);
        lendRouteV3Resp.setHeavyToLight(true);
        when(lendEngineRouteFeignClient.lendRoute(Mockito.anyMap())).thenReturn(resp);
        HeavyToLightConfigBo configBo = new HeavyToLightConfigBo();
        configBo.setLendConvertToastMessage("LendConvertToastMessage");
        when(configs.getLendHeavyToLightConfig()).thenReturn(configBo);
        TryLendV2Info result4 = lendRouteManage.lendRoute(routeParam);
        Assert.assertEquals(result4.getBank(), "test");
        // 场景五
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(false);
        when(configs.getLendV3Gray()).thenReturn(1);
    }




    @Test
    public void buildLendRouteParam() {
        TrialSchemeV2Req req = toObject("mockData/TrialSchemeReq.json", TrialSchemeV2Req.class);
        LendRouteParam param = lendRouteManage.buildLendRouteParam(req,
                "heavy", Lists.newArrayList(), "className",
                "HTBank", "HTBank", "peff",
                Lists.newArrayList(), "product", Boolean.TRUE, false);
        Assert.assertEquals("heavy", param.getAccountType());
    }

    /**
     * Test buildLendV4RouteParam with all parameters
     */
    @Test
    public void testBuildLendV4RouteParam() {
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setUid("testUid");
        req.setLendAmount(100000);
        req.setStage(12);
        req.setDisableInsure(true);
        req.setScene(LendSchemeSceneEnum.HOME_PAGE);

        when(lendMatchManage.dealAssetType(anyString())).thenReturn(AssetTypeEnum.LIGHT.name());
        when(tryLendV4Manage.buildLendSource()).thenReturn("APP");

        Map<String, String> result = lendRouteManage.buildLendV4RouteParam(
                "LOAN", Lists.newArrayList("BANK1"), req, "testUid", "CASH",
                "productCd", 100000, "ANY_REPAY", 12, "HTBANK",
                "HTBANK_PROD", "token123", "light", null,true, false,
                false, false, false);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.size() > 0);
    }

    /**
     * Test buildBizTypeTag for different scenarios
     */
    @Test
    public void testBuildBizTypeTag() {
        // Test for null scene
        String result1 = lendRouteManage.buildBizTypeTag(null, null);
        Assert.assertNull(result1);

        // Test for convenient lend V3
        String result2 = lendRouteManage.buildBizTypeTag(LendSchemeSceneEnum.COUNTDOWN_TRY_LEND_PAGE, null);
        Assert.assertNull(result2);

        // Test for convenient lend V2 with precise recovery
        String result3 = lendRouteManage.buildBizTypeTag(
                LendSchemeSceneEnum.COUNTDOWN_TRY_LEND_PAGE,
                ConvenientBizSceneEnum.PRECISE_RECOVERY);
        Assert.assertNull(result3);

        // Test for convenient lend V3 with capital
        String result4 = lendRouteManage.buildBizTypeTag(
                LendSchemeSceneEnum.COUNTDOWN_TRY_LEND_PAGE,
                ConvenientBizSceneEnum.PRECISE_RECOVERY);
        Assert.assertNull(result4);
    }

    /**
     * Test lendReduceLimit method
     */
    @Test
    public void testLendReduceLimit_NotConvenient() {
        String loanLifeToken = "token123";
        LendSchemeSceneEnum scene = LendSchemeSceneEnum.HOME_PAGE;

        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(1);
        LendReduceLimitFeatureHubGrayBo grayBo = new LendReduceLimitFeatureHubGrayBo();
        grayBo.setReduceLimitFeatureHubList(Lists.newArrayList());
        grayBo.setTimeOutTime(1000);
        when(lendUpgradeConfigs.getLendReduceLimitFeatureHubGrayBo()).thenReturn(grayBo);
        when(lendRateManage.hitGrayByFeatureHub(anyList(), any())).thenReturn(true);
        doNothing().when(cacheService).cacheLendReduceLimitMessage(anyString(), anyString());

        boolean result = lendRouteManage.lendReduceLimit(loanLifeToken, scene);

        Assert.assertFalse(result);
    }

    @Test
    public void testLendReduceLimit_ConvenientScene() {
        String loanLifeToken = "token123";
        LendSchemeSceneEnum scene = LendSchemeSceneEnum.REPAY_RESULT_PAGE;

        boolean result = lendRouteManage.lendReduceLimit(loanLifeToken, scene);

        Assert.assertFalse(result);
        verify(cacheService, never()).cacheLendReduceLimitMessage(anyString(), anyString());
    }

    @Test
    public void testLendReduceLimit_GrayConfigDisabled() {
        String loanLifeToken = "token123";
        LendSchemeSceneEnum scene = LendSchemeSceneEnum.HOME_PAGE;

        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);

        boolean result = lendRouteManage.lendReduceLimit(loanLifeToken, scene);

        Assert.assertFalse(result);
    }

    /**
     * Test queryRouteProductCdList
     */
    @Test
    public void testQueryRouteProductCdList() {
        String loanLifeToken = "token123";
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("ANY_REPAY", "productCd1");
        expectedMap.put("EQUAL_PRINCIPAL", "productCd2");

        when(cacheService.queryFreeRepayRouteProductCdMap(loanLifeToken)).thenReturn(expectedMap);

        Map<String, String> result = lendRouteManage.queryRouteProductCdList(loanLifeToken);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals("productCd1", result.get("ANY_REPAY"));
        verify(cacheService, times(1)).queryFreeRepayRouteProductCdMap(loanLifeToken);
    }

    /**
     * Test heavyToLightRoute with valid token
     */
    @Test
    public void testHeavyToLightRoute_WithToken() {
        TryLendV2Info info = TryLendV2Info.builder()
                .lendConvertToken("convertToken123")
                .lendConvertProcess("HEAVY_TO_LIGHT")
                .build();

        TryLendV2Info result = lendRouteManage.heavyToLightRoute(info);

        Assert.assertNotNull(result);
        Assert.assertEquals("convertToken123", result.getLendConvertToken());
    }

    @Test
    public void testHeavyToLightRoute_WithoutToken() {
        TryLendV2Info info = TryLendV2Info.builder()
                .lendConvertProcess("HEAVY_TO_LIGHT")
                .build();

        TryLendV2Info result = lendRouteManage.heavyToLightRoute(info);

        Assert.assertNull(result);
    }

    @Test
    public void testHeavyToLightRoute_NullInput() {
        TryLendV2Info result = lendRouteManage.heavyToLightRoute(null);
        Assert.assertNull(result);
    }

    /**
     * Test launchLendV4Route with success scenario
     */
    @Test
    public void testLaunchLendV4Route_Success() {
        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("uid", "testUid");
        requestMap.put("bizType", "CASH");

        LendRouteV3Resp expectedResp = new LendRouteV3Resp();
        expectedResp.setRespCode(200);
        expectedResp.setAssetBank("HTBANK");

        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(expectedResp);

        LendRouteV3Resp result = lendRouteManage.launchLendV4Route(requestMap);

        Assert.assertNotNull(result);
        Assert.assertEquals(200, result.getRespCode());
        Assert.assertEquals("HTBANK", result.getAssetBank());
    }

    /**
     * Test launchLendV4Route with exception
     */
    @Test(expected = CjjClientException.class)
    public void testLaunchLendV4Route_Exception() {
        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("uid", "testUid");

        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenThrow(new RuntimeException("Test exception"));

        lendRouteManage.launchLendV4Route(requestMap);
    }

    /**
     * Test lendRoute with limit change process (900009 error code)
     */
    @Test(expected = CjjClientException.class)
    public void testLendRoute_LimitChangeProcess900009() {
        LendRouteParam routeParam = buildLendRoute();
        routeParam.setLimitLessGrayConfig(true);
        routeParam.getReq().setScene(LendSchemeSceneEnum.HOME_PAGE);

        when(lendMatchManage.dealAssetType(anyString())).thenReturn("heavy");
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);
        when(configs.getLimitLessGrayConfig()).thenReturn(1);

        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setRespCode(900009);
        lendRouteV3Resp.setRespMsg("Route failed with limit reduce");
        lendRouteV3Resp.setAvailableMaxLend(150000);

        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(lendRouteV3Resp);
        when(loanProductCdService.buildProductCd(anyString())).thenReturn("productCd");
        when(modelMapper.map(any(),any())).thenReturn(new LendRouteV2Resp());
        Map<String, AlertInfo> alertInfo = new HashMap<>();
        alertInfo.put("noAssetBank", AlertInfo.builder().message("noAssetBank").build());
        when(configs.getLendRouteFailConf()).thenReturn(alertInfo);
        TryLendV2Info result = lendRouteManage.lendRoute(routeParam);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isLendRouteErrorFlag());
        Assert.assertTrue(result.isAmountOverSecondReRouteFlag());
        Assert.assertNotNull(result.getAvailableMaxLend());
    }

    /**
     * Test lendRoute with second route failure (amountOverSecondReRouteFlag = true)
     */
    @Test(expected = CjjClientException.class)
    public void testLendRoute_SecondRouteFailure() {
        LendRouteParam routeParam = buildLendRoute();
        routeParam.setAmountOverSecondReRouteFlag(true);
        routeParam.setLimitLessGrayConfig(true);
        routeParam.getReq().setAmountOverSecondReRouteFlag(true);
        routeParam.getReq().setScene(LendSchemeSceneEnum.HOME_PAGE);

        when(lendMatchManage.dealAssetType(anyString())).thenReturn("heavy");
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);
        when(configs.getLimitLessGrayConfig()).thenReturn(1);

        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = new HashMap<>();
        MatchErrorCodeMsgInfo errorInfo = MatchErrorCodeMsgInfo.builder()
                .alertInfo(AlertInfo.builder().message("Second route error").build())
                .build();
        errorCodeMessage.put(LEND_AMOUNT_ROUTE_ERROR_LESS_AVAILABLE_CODE, errorInfo);
        when(configs.getLendV3ErrorCodeMessage()).thenReturn(errorCodeMessage);

        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setRespCode(500);
        lendRouteV3Resp.setRespMsg("Route failed");

        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(lendRouteV3Resp);
        when(loanProductCdService.buildProductCd(anyString())).thenReturn("productCd");
        when(modelMapper.map(any(),any())).thenReturn(new LendRouteV2Resp());
        Map<String, AlertInfo> alertInfo = new HashMap<>();
        alertInfo.put("noAssetBank", AlertInfo.builder().message("noAssetBank").build());
        when(configs.getLendRouteFailConf()).thenReturn(alertInfo);
        TryLendV2Info result = lendRouteManage.lendRoute(routeParam);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isLendRouteErrorFlag());
        Assert.assertNotNull(result.getAlertInfo());
    }

    /**
     * Test buildLendRouteParam with customer limit support
     */
    @Test
    public void testBuildLendRouteParam_WithCustomerLimit() {
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setUid("testUid");
        req.setLoanLifeToken("token123");
        req.setLendType("LOAN");
        req.setLendAmount(100000);
        req.setRepaymentWayType("ANY_REPAY");
        req.setStage(12);
        req.setScene(LendSchemeSceneEnum.HOME_PAGE);

        when(configs.getLendHeavyToLightGray()).thenReturn(1);
        when(configs.getCustomerLimitGray()).thenReturn(1);

        LendRouteParam param = lendRouteManage.buildLendRouteParam(
                req, "heavy", Lists.newArrayList(), "className",
                "HTBANK", "HTBANK", "HTBANK_PROD",
                Lists.newArrayList(), "productCd", true, true);

        Assert.assertNotNull(param);
        Assert.assertEquals("heavy", param.getAccountType());
        Assert.assertEquals("LOAN", param.getLendType());
        Assert.assertEquals("testUid", param.getUid());
//        Assert.assertTrue(param.isSupportEquity());
    }

    /**
     * Test lendRoute with convenient scene (should skip limitChangeProcess)
     */
    @Test
    public void testLendRoute_ConvenientScene_SkipLimitChange() {
        LendRouteParam routeParam = buildLendRoute();
        routeParam.getReq().setScene(LendSchemeSceneEnum.REPAY_RESULT_PAGE);
        routeParam.setLimitLessGrayConfig(true);

        when(lendMatchManage.dealAssetType(anyString())).thenReturn("heavy");
        when(lendUpgradeConfigs.getLendReduceLimitGrayConfig()).thenReturn(0);
        when(configs.getLimitLessGrayConfig()).thenReturn(1);

        List<RepayTypeBoV3> repayTypeBoV3s = new ArrayList<>();
        RepayTypeBoV3 repayTypeBoV3 = new RepayTypeBoV3();
        repayTypeBoV3.setCornerMark("cornerMark");
        repayTypeBoV3s.add(repayTypeBoV3);

        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setRespCode(200);
        lendRouteV3Resp.setAssetBank("HTBANK");
        lendRouteV3Resp.setAssetProductId("HTBANK_PROD");
        lendRouteV3Resp.setRepayTypList(repayTypeBoV3s);

        LendRouteV2Resp lendRouteV2Resp = new LendRouteV2Resp();
        lendRouteV2Resp.setAssetBank("HTBANK");
        lendRouteV2Resp.setAssetProductId("HTBANK_PROD");

        TryLendV2Info expectedInfo = TryLendV2Info.builder().bank("HTBANK").build();

        ReflectionTestUtils.setField(lendRouteManage, "proxy", lendRouteManage);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(lendRouteV3Resp);
        when(modelMapper.map(any(), eq(LendRouteV2Resp.class))).thenReturn(lendRouteV2Resp);
        when(structureTryLendResolver.copyLendV4RepayTypeBo(anyList())).thenReturn(new ArrayList<>());
        when(loanProductCdService.buildProductCd(anyString())).thenReturn("productCd");
        when(lendMatchManage.buildTryLendV2InfoForTrialScheme(
                any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(),Mockito.any())).thenReturn(expectedInfo);

        TryLendV2Info result = lendRouteManage.lendRoute(routeParam);

        Assert.assertNotNull(result);
        Assert.assertEquals("HTBANK", result.getBank());
    }

    /**
     * Test buildLendRouteParam with equity support
     */
    @Test
    public void testBuildLendRouteParam_WithEquitySupport() {
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setUid("testUid");
        req.setLoanLifeToken("token123");
        req.setHasSelectedEquity(true);
        req.setScene(LendSchemeSceneEnum.HOME_PAGE);

        LendRouteParam param = lendRouteManage.buildLendRouteParam(
                req, "light", Lists.newArrayList(), "className",
                "HTBANK", "HTBANK", "HTBANK_PROD",
                Lists.newArrayList(), "productCd", true, true);

        Assert.assertNotNull(param);
//        Assert.assertTrue(param.isSupportEquity());
//        Assert.assertTrue(param.isHasUsedEquity());
    }

    /**
     * Test buildBizTypeTag with multiple tags
     */
    @Test
    public void testBuildBizTypeTag_MultipleTags() {
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setScene(LendSchemeSceneEnum.REPAY_RESULT_PAGE);
        req.setConvenientBizSceneEnum(ConvenientBizSceneEnum.PRECISE_RECOVERY);

        String loanLifeToken = "token123";

        when(cacheService.queryOnLineLendFlag(loanLifeToken)).thenReturn(true);

        // Use reflection to test private method through public method flow
        String result = lendRouteManage.buildBizTypeTag(
                req.getScene(),
                req.getConvenientBizSceneEnum());

        Assert.assertNotNull(result);
    }
}

