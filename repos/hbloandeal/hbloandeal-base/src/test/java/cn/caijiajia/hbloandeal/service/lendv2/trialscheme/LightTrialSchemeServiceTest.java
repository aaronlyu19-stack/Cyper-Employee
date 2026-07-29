package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.bankgateway.common.req.GetLightAssetLimitReq;
import cn.caijiajia.bankgateway.common.req.GetLightAssetRateReq;
import cn.caijiajia.bankgateway.common.resp.GetLightAssetLimitResp;
import cn.caijiajia.bankgateway.common.resp.GetLightAssetRateResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.CouponLevelInfoConfig;
import cn.caijiajia.hbloandeal.bo.LightPersonalInformationBo;
import cn.caijiajia.hbloandeal.bo.LightRaiseRateTangent;
import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.lendv2.ObtainDataInfo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.ButtonBo;
import cn.caijiajia.hbloandeal.common.bo.RepaymentWayBo;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.TrailAnnualRateTipNewBo;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.constants.SwitchConstant;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.h5.H5StageInfo;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LendV5SupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.UserProfessionConfigService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendLocationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendPurposeService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.RepaymentWayNewService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.*;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.StageBo;
import cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants;
import cn.caijiajia.hbloandeal.service.lendv3.light.LightManageService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.util.LendAmountUtils;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * LightTrialSchemeService 单元测试类
 */
public class LightTrialSchemeServiceTest extends BaseMockTest {

    @InjectMocks
    private LightTrialSchemeService lightTrialSchemeService;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private LendV2ObtainDataProcessor lendV2ObtainDataProcessor;

    @Mock
    private LendV2RepaymentService lendV2RepaymentService;

    @Mock
    private TrialSchemeV2Service trialSchemeV2Service;

    @Mock
    private RepaymentWayNewService repaymentWayNewService;

    @Mock
    private LendPurposeService lendPurposeService;

    @Mock
    private FaceIdentifyService faceIdentifyService;

    @Mock
    private UserProfessionConfigService userProfessionConfigService;

    @Mock
    private LendV2InsureService insureService;

    @Mock
    private UnionLoanService unionLoanService;

    @Mock
    private LightTrialSchemeService lightTrialSchemeServiceMock;

    @Mock
    private LendRouteResolver lendRouteResolver;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private LightManageService lightManageService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PersonalInformationService personalInformationService;

    @Mock
    private SwitchContext switchContext;

    @Mock
    private LoanAmountService loanAmountService;

    @Mock
    private LendLocationService lendLocationService;

    @Mock
    private LendSchemeConfigs schemeConfigs;

    @Mock
    private LendV5SupportService lendV5SupportService;

    @Mock
    private SwitchConfigService switchConfigService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试 buildLendLowerInterestRate 方法
     * 该方法目前直接返回null，无需复杂的测试逻辑
     */
    @Test
    public void testBuildLendLowerInterestRate() {
        // Given
        String uid = "testUid";
        RaiseWithReductionBo raiseWithReductionBo = RaiseWithReductionBo.builder().build();
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        String assetBank = "testAssetBank";

        // When
        UsersDiscountInfo result = lightTrialSchemeService.buildLendLowerInterestRate(uid, raiseWithReductionBo, lendSchemeTrailResp, assetBank);

        // Then
        assertNull(result);
    }

    /**
     * 测试 buildLightLendMarket 方法 - 需要显示营销位且满足条件
     */
    @Test
    public void testBuildLightLendMarket_ShowMarketWithRaiseLimit() {
        // Given
        String uid = "testUid";
        Integer lendAmount = 10000;
        String assetBank = "testBank";
        
        // Mock TryLendV2Info
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        BankLightBorrowInfo bankBorrowInfo = new BankLightBorrowInfo();
        BankLightBorrowInfo.BankInfo bankInfo = new BankLightBorrowInfo.BankInfo();
        bankInfo.setBank("testBank");
        bankInfo.setMaxAmount(20000);
        bankInfo.setAvailableAmount(15000);
        
        StageInfo stageInfo = new StageInfo();
        StageInfo.StageDetail stageDetail = new StageInfo.StageDetail();
        stageDetail.setKey(3);
        stageDetail.setEnable(true);
        stageInfo.setStageList(Arrays.asList(stageDetail));
        bankInfo.setStageInfo(stageInfo);
        
        bankBorrowInfo.setBanksInfo(Arrays.asList(bankInfo));
        tryLendV2Info.setBankBorrowInfo(bankBorrowInfo);
        
        // Mock RaiseWithReductionBo
        RaiseWithReductionBo raiseWithReductionBo = RaiseWithReductionBo.builder()
                .raiseLimitDifference(5000)
                .rateDifference(0.1f)
                .build();
        
        // Mock LendSchemeTrailResp
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setTotalCutInterestAmount(1000);
        
        // Mock configs
        CouponLevelInfoConfig lightLendMarketingConfigs = new CouponLevelInfoConfig();
        List<CouponLevelInfoConfig.CouponLevelInfo> scene1 = new ArrayList<>();
        CouponLevelInfoConfig.CouponLevelInfo levelInfo = new CouponLevelInfoConfig.CouponLevelInfo();
        levelInfo.setLevel(1);
        levelInfo.setMessage("提额%d元");
        levelInfo.setButtonName("立即申请");
        scene1.add(levelInfo);
        lightLendMarketingConfigs.setScene1(scene1);
        lightLendMarketingConfigs.setScene2( scene1);
        
        when(configs.getLightLendMarketingConfigs()).thenReturn(lightLendMarketingConfigs);

        LightRaiseRateTangent tangentConfigs = new LightRaiseRateTangent();
        tangentConfigs.setAssetLimit(3000);
        tangentConfigs.setAssetRate(0.05f);
        when(configs.getLightRaiseRateTangentConfigs()).thenReturn(tangentConfigs);
        
        // Mock lightManageService
        when(lightManageService.needShowLightLendCouponMarket(uid)).thenReturn(false); // 允许显示
        
        // When
        CouponMarket result = lightTrialSchemeService.buildLightLendMarket(uid, lendAmount, assetBank, tryLendV2Info, raiseWithReductionBo, lendSchemeTrailResp);
        
        // Then
        assertNotNull(result);
        assertEquals("提额150元", result.getMessage());
        assertEquals(10000, result.getLendAmount());
        assertEquals(3, result.getStage());
        assertEquals("立即申请", result.getButtonText());
    }

    /**
     * 测试 buildLightLendMarket 方法 - 不显示营销位（灰度控制）
     */
    @Test
    public void testBuildLightLendMarket_NotShowByGray() {
        // Given
        String uid = "testUid";
        Integer lendAmount = 10000;
        String assetBank = "testBank";
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        RaiseWithReductionBo raiseWithReductionBo = RaiseWithReductionBo.builder().build();
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        
        // Mock lightManageService
        when(lightManageService.needShowLightLendCouponMarket(uid)).thenReturn(true); // 不允许显示
        
        // When
        CouponMarket result = lightTrialSchemeService.buildLightLendMarket(uid, lendAmount, assetBank, tryLendV2Info, raiseWithReductionBo, lendSchemeTrailResp);
        
        // Then
        assertNull(result);
    }

    /**
     * 测试 buildLightLendMarket 方法 - 借款金额等于最大可借金额
     */
    @Test
    public void testBuildLightLendMarket_LendAmountEqualsMaxAmount() {
        // Given
        String uid = "testUid";
        Integer lendAmount = 20000; // 等于maxAmount
        String assetBank = "testBank";
        
        // Mock TryLendV2Info
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        BankLightBorrowInfo bankBorrowInfo = new BankLightBorrowInfo();
        BankLightBorrowInfo.BankInfo bankInfo = new BankLightBorrowInfo.BankInfo();
        bankInfo.setBank("testBank");
        bankInfo.setMaxAmount(20000);
        bankBorrowInfo.setBanksInfo(Arrays.asList(bankInfo));
        tryLendV2Info.setBankBorrowInfo(bankBorrowInfo);
        
        RaiseWithReductionBo raiseWithReductionBo = RaiseWithReductionBo.builder().build();
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        
        // Mock lightManageService
        when(lightManageService.needShowLightLendCouponMarket(uid)).thenReturn(false);
        
        // When
        CouponMarket result = lightTrialSchemeService.buildLightLendMarket(uid, lendAmount, assetBank, tryLendV2Info, raiseWithReductionBo, lendSchemeTrailResp);
        
        // Then
        assertNull(result);
    }

    /**
     * 测试 raiseWithReduction 方法 - 正常情况
     */
    @Test
    public void testRaiseWithReduction_NormalCase() throws Exception {
        // Given
        String uid = "testUid";
        String assetBank = "testBank";
        
        // Mock responses
        GetLightAssetRateResp rateResp = new GetLightAssetRateResp();
        rateResp.setCurrentRate("0.1");
        rateResp.setPreviousRate("0.15");
        
        GetLightAssetLimitResp limitResp = new GetLightAssetLimitResp();
        limitResp.setChangeLimit("5000");
        
        when(bankGatewayProxyService.getLightAssetRate(eq(assetBank), any(GetLightAssetRateReq.class)))
                .thenReturn(rateResp);
        when(bankGatewayProxyService.getLightAssetLimit(eq(assetBank), any(GetLightAssetLimitReq.class)))
                .thenReturn(limitResp);
        
        // When
        RaiseWithReductionBo result = lightTrialSchemeService.raiseWithReduction(uid, assetBank);
        
        // Then
        assertNotNull(result);
        assertEquals(0.15f, result.getPreviousRate());
        assertEquals(0.05f, result.getRateDifference());
        assertEquals(5000, result.getRaiseLimitDifference());
    }

    /**
     * 测试 raiseWithReduction 方法 - 调用异常情况
     */
    @Test
    public void testRaiseWithReduction_ExceptionCase() throws Exception {
        // Given
        String uid = "testUid";
        String assetBank = "testBank";
        
        // Mock exception
        when(bankGatewayProxyService.getLightAssetRate(eq(assetBank), any(GetLightAssetRateReq.class)))
                .thenThrow(new RuntimeException("网络错误"));
        when(bankGatewayProxyService.getLightAssetLimit(eq(assetBank), any(GetLightAssetLimitReq.class)))
                .thenThrow(new RuntimeException("网络错误"));
        
        // When
        RaiseWithReductionBo result = lightTrialSchemeService.raiseWithReduction(uid, assetBank);
        
        // Then
        assertNotNull(result);
        assertEquals(0.0f, result.getPreviousRate());
        assertEquals(0.0f, result.getRateDifference());
        assertEquals(0, result.getRaiseLimitDifference());
    }

    /**
     * 测试 buildRepayPlanLightInfo 方法
     */
    @Test
    public void testBuildRepayPlanLightInfo() {
        // Given
        LendSchemeTrailResp lendSchemeTrailResp = mock(LendSchemeTrailResp.class);
        TrialSchemeV2Req req = mock(TrialSchemeV2Req.class);
        TryLendV2Info tryLendV2Info = mock(TryLendV2Info.class);
        RaiseWithReductionBo raiseWithReductionBo = mock(RaiseWithReductionBo.class);
        
        // Mock数据准备
        when(req.getLightOfBankAndAssetId()).thenReturn("bank#assetId");
        when(req.getLoanLifeToken()).thenReturn("loanLifeToken");
        when(req.getUid()).thenReturn("uid");
        when(req.getStage()).thenReturn(3);
        
        when(cacheService.getBizType(anyString())).thenReturn("bizType");

        List<RepayPlanBo> repayPlans = new ArrayList<>();
        RepayPlanBo repayPlan = new RepayPlanBo();
        repayPlan.setRepayAmount(10000);
        repayPlan.setRepayDate(new Date());
        repayPlans.add(repayPlan);
        when(lendSchemeTrailResp.getRepayPlans()).thenReturn(repayPlans);
        when(lendSchemeTrailResp.getRealAnnualFeeRate()).thenReturn(BigDecimal.ONE);
        when(lendSchemeTrailResp.getNameAnnualFeeRate()).thenReturn(BigDecimal.ONE);
        when(lendSchemeTrailResp.getCustomerIRRPreposition()).thenReturn(BigDecimal.ONE);
        when(lendSchemeTrailResp.getFeeRate()).thenReturn("0.1");
        when(lendSchemeTrailResp.getLendRateIRRPreposition()).thenReturn(BigDecimal.ONE);
        
        // Mock TryLendV2Info
        BankLightBorrowInfo bankBorrowInfo = mock(BankLightBorrowInfo.class);
        when(tryLendV2Info.getBankBorrowInfo()).thenReturn(bankBorrowInfo);
        
        List<BankLightBorrowInfo.BankInfo> banksInfo = new ArrayList<>();
        BankLightBorrowInfo.BankInfo bankInfo = mock(BankLightBorrowInfo.BankInfo.class);
        when(bankInfo.getLightOfBankAndAssetId()).thenReturn("bank#assetId");
        RepayPlanLightInfo repayPlanLightInfo = mock(RepayPlanLightInfo.class);
        when(bankInfo.getRepayPlanLightInfo()).thenReturn(repayPlanLightInfo);
        banksInfo.add(bankInfo);
        when(bankBorrowInfo.getBanksInfo()).thenReturn(banksInfo);
        
        List<RepayPlanLightInfo.RepaymentMethodLightInfo> repaymentMethodLightList = new ArrayList<>();
        RepayPlanLightInfo.RepaymentMethodLightInfo repaymentMethodLightInfo = mock(RepayPlanLightInfo.RepaymentMethodLightInfo.class);
        when(repaymentMethodLightInfo.getRepaymentWayType()).thenReturn("repaymentWayType");
        repaymentMethodLightList.add(repaymentMethodLightInfo);
        when(repayPlanLightInfo.getRepaymentMethodLightList()).thenReturn(repaymentMethodLightList);
        
        // Mock configs
        TrailAnnualRateTipNewBo annualRateTipBo = mock(TrailAnnualRateTipNewBo.class);
        when(configs.getTrailAnnualRateTipNewBo()).thenReturn(annualRateTipBo);
        
        Map<String, String> lightLendPageConfig = new HashMap<>();
        lightLendPageConfig.put("firstMonthContent", "首期还款%s元");
        when(configs.getLightLendPageConfig()).thenReturn(lightLendPageConfig);
        
        // Mock services
        when(trialSchemeV2Service.getRepaymentWayTip(any(),any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn("还款方式提示");
        
        RepaymentWayBo repaymentWayBo = new RepaymentWayBo();
        repaymentWayBo.setTips("提示1");
        when(repaymentWayNewService.buildRepaymentWayInfo(anyString())).thenReturn(repaymentWayBo);
        
        RepaymentInfoDto repaymentInfoDto = new RepaymentInfoDto();
        when(lendV2RepaymentService.obtainRepayDetailInfo(any(), any(), any(), any(), any()))
                .thenReturn(repaymentInfoDto);
        
        // When
        RepayPlanLightInfo result = lightTrialSchemeService.buildRepayPlanLightInfo(lendSchemeTrailResp, req, tryLendV2Info, raiseWithReductionBo);
        
        // Then
        assertNotNull(result);
        verify(repaymentMethodLightInfo).setTips(any());
        verify(repayPlanLightInfo).setRepayDetailBo(any());
    }

    /**
     * 测试 getAssetBank 方法
     */
    @Test
    public void testGetAssetBank() {
        // When & Then
        assertEquals("bank", lightTrialSchemeService.getAssetBank("bank#assetId"));
        assertNull(lightTrialSchemeService.getAssetBank(null));
        assertNull(lightTrialSchemeService.getAssetBank(""));
        assertNull(lightTrialSchemeService.getAssetBank(null));
    }

    /**
     * 测试 getAssetId 方法
     */
    @Test
    public void testGetAssetId() {
        // When & Then
        assertEquals("assetId", lightTrialSchemeService.getAssetId("bank#assetId"));
        assertNull(lightTrialSchemeService.getAssetId(null));
        assertNull(lightTrialSchemeService.getAssetId(""));
    }

    /**
     * 测试 washAgainDefaultBank 方法
     */
    @Test
    public void testWashAgainDefaultBank() {
        // Given
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        tryLendV2Info.setLendType(LendTypeEnum.LOAN.name());
        
        BankLightBorrowInfo bankBorrowInfo = new BankLightBorrowInfo();
        List<BankLightBorrowInfo.BankInfo> banksInfo = new ArrayList<>();
        
        BankLightBorrowInfo.BankInfo bankInfo1 = new BankLightBorrowInfo.BankInfo();
        bankInfo1.setBank("bank1");
        bankInfo1.setDefaultBank(false);
        banksInfo.add(bankInfo1);
        
        BankLightBorrowInfo.BankInfo bankInfo2 = new BankLightBorrowInfo.BankInfo();
        bankInfo2.setBank("bank2");
        bankInfo2.setDefaultBank(false);
        banksInfo.add(bankInfo2);
        
        bankBorrowInfo.setBanksInfo(banksInfo);
        tryLendV2Info.setBankBorrowInfo(bankBorrowInfo);
        
        String lightOfBankAndAssetId = "bank2#assetId";
        
        // When
        lightTrialSchemeService.washAgainDefaultBank(tryLendV2Info, lightOfBankAndAssetId);
        
        // Then
        assertFalse(bankInfo1.isDefaultBank());
        assertFalse(bankInfo2.isDefaultBank());
    }

    /**
     * 测试 washAgainDefaultStage 方法
     */
    @Test
    public void testWashAgainDefaultStage() {
        // Given
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        tryLendV2Info.setLendType(LendTypeEnum.LOAN.name());
        
        BankLightBorrowInfo bankBorrowInfo = new BankLightBorrowInfo();
        List<BankLightBorrowInfo.BankInfo> banksInfo = new ArrayList<>();
        
        BankLightBorrowInfo.BankInfo bankInfo = new BankLightBorrowInfo.BankInfo();
        bankInfo.setBank("bank");
        
        StageInfo stageInfo = new StageInfo();
        List<StageInfo.StageDetail> stageList = new ArrayList<>();
        
        StageInfo.StageDetail stageDetail1 = new StageInfo.StageDetail();
        stageDetail1.setKey(1);
        stageDetail1.setDefaultFlag(false);
        stageList.add(stageDetail1);
        
        StageInfo.StageDetail stageDetail2 = new StageInfo.StageDetail();
        stageDetail2.setKey(2);
        stageDetail2.setDefaultFlag(false);
        stageList.add(stageDetail2);
        
        stageInfo.setStageList(stageList);
        bankInfo.setStageInfo(stageInfo);
        banksInfo.add(bankInfo);
        
        bankBorrowInfo.setBanksInfo(banksInfo);
        tryLendV2Info.setBankBorrowInfo(bankBorrowInfo);
        
        String lightOfBankAndAssetId = "bank#assetId";
        Integer stage = 2;
        
        // When
        lightTrialSchemeService.washAgainDefaultStage(tryLendV2Info, lightOfBankAndAssetId, stage);
        
        // Then
        assertFalse(stageDetail1.isDefaultFlag());
        assertFalse(stageDetail2.isDefaultFlag());
    }

    /**
     * 测试 washAgainVipBank 方法
     */
    @Test
    public void testWashAgainVipBank() {
        // Given
        TryLendV2Info tryLendV2Info = new TryLendV2Info();
        String bank = "newBank";
        String assetId = "newAssetId";
        
        // When
        lightTrialSchemeService.washAgainVipBank(tryLendV2Info, bank, assetId);
        
        // Then
        assertEquals(bank, tryLendV2Info.getBank());
        assertEquals(assetId, tryLendV2Info.getAssetId());
    }

    /**
     * 测试 buildLightH5StageInfo 方法
     */
    @Test
    public void testBuildLightH5StageInfo() {
        // Given
        BankLightBorrowInfo bankBorrowInfo = new BankLightBorrowInfo();
        List<BankLightBorrowInfo.BankInfo> banksInfo = new ArrayList<>();
        
        BankLightBorrowInfo.BankInfo bankInfo = new BankLightBorrowInfo.BankInfo();
        StageInfo stageInfo = new StageInfo();
        List<StageInfo.StageDetail> stageList = new ArrayList<>();
        StageInfo.StageDetail stageDetail = new StageInfo.StageDetail();
        stageDetail.setKey(1);
        stageDetail.setText("1期");
        stageDetail.setTagText("推荐");
        stageDetail.setStageDesc("分期描述");
        stageDetail.setDefaultFlag(true);
        stageDetail.setEnable(true);
        stageList.add(stageDetail);
        stageInfo.setStageList(stageList);
        bankInfo.setStageInfo(stageInfo);
        banksInfo.add(bankInfo);
        
        bankBorrowInfo.setBanksInfo(banksInfo);
        
        // Mock configs
        when(configs.getH5LendGraySwitchConfig()).thenReturn(1);
        
        H5LendPageConfig h5LendConfig = new H5LendPageConfig();
        H5LendPageConfig.H5Stage h5Stage = new H5LendPageConfig.H5Stage();
        h5Stage.setKey("stageKey");
        h5Stage.setSubtitle("分期副标题");
        h5Stage.setDisclaimers("免责声明");
        h5LendConfig.setH5Stage(h5Stage);
        when(configs.getH5LendConfig()).thenReturn(h5LendConfig);
        
        H5StageInfo.StageDetail mappedStageDetail = new H5StageInfo.StageDetail();
        when(modelMapper.map(any(), eq(H5StageInfo.StageDetail.class))).thenReturn(mappedStageDetail);
        
        LendSchemeConfigs lendSchemeConfigs = new LendSchemeConfigs();
        when(schemeConfigs.getLendAlignmentCompetingStageGray()).thenReturn(1);
        
        // When
        lightTrialSchemeService.buildLightH5StageInfo(bankBorrowInfo);
        
        // Then
        H5StageInfo h5LightStageInfo = bankInfo.getH5LightStageInfo();
        assertNotNull(h5LightStageInfo);
        assertEquals("stageKey", h5LightStageInfo.getStageKey());
        assertEquals("分期副标题", h5LightStageInfo.getRateDesc());
        assertEquals("免责声明", h5LightStageInfo.getDisclaimers());
        assertNotNull(h5LightStageInfo.getStageList());
        assertEquals(1, h5LightStageInfo.getStageList().size());
    }

    /**
     * 测试 buildLightH5RepaymentMethodInfo 方法
     */
    @Test
    public void testBuildLightH5RepaymentMethodInfo() {
        // Given
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLendV5Flag(true);
        
        BankLightBorrowInfo bankBorrowInfo = new BankLightBorrowInfo();
        List<BankLightBorrowInfo.BankInfo> banksInfo = new ArrayList<>();
        
        BankLightBorrowInfo.BankInfo bankInfo = new BankLightBorrowInfo.BankInfo();
        RepayPlanLightInfo repayPlanLightInfo = new RepayPlanLightInfo();
        
        List<RepayPlanLightInfo.RepaymentMethodLightInfo> repaymentMethodLightList = new ArrayList<>();
        RepayPlanLightInfo.RepaymentMethodLightInfo repaymentMethodLightInfo = new RepayPlanLightInfo.RepaymentMethodLightInfo();
        repaymentMethodLightInfo.setTitle("还款方式标题");
        repaymentMethodLightInfo.setRepaymentWayType("repaymentWayType");
        repaymentMethodLightInfo.setDefaultSelected(true);
        repaymentMethodLightList.add(repaymentMethodLightInfo);
        
        repayPlanLightInfo.setRepaymentMethodLightList(repaymentMethodLightList);
        bankInfo.setRepayPlanLightInfo(repayPlanLightInfo);
        banksInfo.add(bankInfo);
        
        bankBorrowInfo.setBanksInfo(banksInfo);
        
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        List<RepayPlanBo> repayPlans = new ArrayList<>();
        RepayPlanBo repayPlan = new RepayPlanBo();
        repayPlan.setRepayAmount(10000);
        repayPlan.setRepayDate(new Date());
        repayPlans.add(repayPlan);
        lendSchemeTrailResp.setRepayPlans(repayPlans);
        
        // Mock configs
        when(configs.getH5LendGraySwitchConfig()).thenReturn(1);
        when(configs.getAnyRepayH5LendGraySwitch()).thenReturn(1);
        
        H5LendPageConfig h5LendConfig = new H5LendPageConfig();
        H5LendPageConfig.H5Repayment h5Repayment = new H5LendPageConfig.H5Repayment();
        h5Repayment.setTitleKey("还款方式");
        h5Repayment.setTitleValue("请选择");
        h5Repayment.setRepayPlanRichText("%s还款%s元");
        h5Repayment.setTag("随借随还");
        h5LendConfig.setH5Repayment(h5Repayment);
        when(configs.getH5LendConfig()).thenReturn(h5LendConfig);
        
        doNothing().when(lendV5SupportService).setShowDescForLendV5(any(), anyBoolean());
        
        // When
        lightTrialSchemeService.buildLightH5RepaymentMethodInfo(req, bankBorrowInfo, lendSchemeTrailResp);
        
        // Then
        H5RepaymentMethodInfo h5LightRepaymentMethodInfo = bankInfo.getH5LightRepaymentMethodInfo();
        assertNotNull(h5LightRepaymentMethodInfo);
        assertEquals("还款方式", h5LightRepaymentMethodInfo.getShowKey());
        assertEquals("请选择", h5LightRepaymentMethodInfo.getShowValue());
        assertNotNull(h5LightRepaymentMethodInfo.getRepayWayInfoList());

        H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = h5LightRepaymentMethodInfo.getRepayWayInfoList().get(0);
        assertEquals("还款方式标题", repayWayInfo.getRePayWayTitle());
        assertEquals("repaymentWayType", repayWayInfo.getRePayWayCode());
        assertTrue(repayWayInfo.isSelected());
    }

    /**
     * 测试 lightPersonalInformation 方法 - 开关关闭
     */
    @Test
    public void testLightPersonalInformation_SwitchOff() {
        // Given
        String uid = "testUid";
        String assetBank = "testBank";
        String loanLifeToken = "loanLifeToken";
        
        when(switchContext.getSwitch(SwitchConstant.LIGHT_PERSONAL_INFORMATION, Integer.class, SwitchConstant.OFF))
                .thenReturn(0); // 关闭开关
        
        // When
        LightPersonalInformationBo result = lightTrialSchemeService.lightPersonalInformation(uid, assetBank, loanLifeToken);
        
        // Then
        assertNotNull(result);
        assertNull(result.getIncomeInfo());
        assertNull(result.getMarriageInfo());
        assertNull(result.getCompanyInfo());
        assertNull(result.getAcademicInfo());
    }

    /**
     * 测试 lightPersonalInformation 方法 - 正常情况
     */
    @Test
    public void testLightPersonalInformation_NormalCase() {
        // Given
        String uid = "testUid";
        String assetBank = "testBank";
        String loanLifeToken = "loanLifeToken";
        
        when(switchContext.getSwitch(SwitchConstant.LIGHT_PERSONAL_INFORMATION, Integer.class, SwitchConstant.OFF))
                .thenReturn(1); // 打开开关
                
        Map<String, Object> personalInfo = new HashMap<>();
        IncomeInfo incomeInfo = new IncomeInfo();
        MarriageInfo marriageInfo = new MarriageInfo();
        CompanyInfo companyInfo = new CompanyInfo();
        AcademicInfo academicInfo = new AcademicInfo();
        
        personalInfo.put(LendV3Constants.INCOME, incomeInfo);
        personalInfo.put(LendV3Constants.MARRIAGE, marriageInfo);
        personalInfo.put(LendV3Constants.COMPANY, companyInfo);
        personalInfo.put(LendV3Constants.ACADEMIC, academicInfo);
        
        when(personalInformationService.implementPersonalSupplementaryInformation(uid, assetBank, loanLifeToken))
                .thenReturn(personalInfo);
        
        // When
        LightPersonalInformationBo result = lightTrialSchemeService.lightPersonalInformation(uid, assetBank, loanLifeToken);
        
        // Then
        assertNotNull(result);
        assertEquals(incomeInfo, result.getIncomeInfo());
        assertEquals(marriageInfo, result.getMarriageInfo());
        assertEquals(companyInfo, result.getCompanyInfo());
        assertEquals(academicInfo, result.getAcademicInfo());
    }

    /**
     * 测试 lightPersonalInformation 方法 - 异常情况
     */
    @Test
    public void testLightPersonalInformation_ExceptionCase() {
        // Given
        String uid = "testUid";
        String assetBank = "testBank";
        String loanLifeToken = "loanLifeToken";
        
        when(switchContext.getSwitch(SwitchConstant.LIGHT_PERSONAL_INFORMATION, Integer.class, SwitchConstant.OFF))
                .thenReturn(1); // 打开开关
                
        when(personalInformationService.implementPersonalSupplementaryInformation(uid, assetBank, loanLifeToken))
                .thenThrow(new RuntimeException("获取个人信息异常"));
        
        // When
        LightPersonalInformationBo result = lightTrialSchemeService.lightPersonalInformation(uid, assetBank, loanLifeToken);
        
        // Then
        assertNotNull(result);
        assertNull(result.getIncomeInfo());
        assertNull(result.getMarriageInfo());
        assertNull(result.getCompanyInfo());
        assertNull(result.getAcademicInfo());
    }
}
