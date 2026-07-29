package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.bo.configs.MoreThanRateConfig;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.lendv2.ObtainDataInfo;
import cn.caijiajia.hbloandeal.common.bo.RepaymentWayBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.TrailAnnualRateTipBo;
import cn.caijiajia.hbloandeal.configuration.TrailAnnualRateTipNewBo;
import cn.caijiajia.hbloandeal.lend.h5.H5StageInfo;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationDto;
import cn.caijiajia.hbloandeal.lend.v2.common.LendPurposeDto;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.CompanyInfo;
import cn.caijiajia.hbloandeal.lend.v3.IncomeInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponMarketStrategy;
import cn.caijiajia.hbloandeal.lend.v3.MarriageInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.UserProfessionConfigService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendLocationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendPurposeService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.RepaymentWayNewService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.StructureTryLendResolver;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LendRateDiscountService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRouteManage;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;

import java.util.Map;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class TrialSchemeV2ServiceTest extends BaseMockTest {

    @InjectMocks
    private TrialSchemeV2Service trialSchemeV2Service;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private Configs configs;

    @Mock
    private LightTrialSchemeService lightTrialSchemeService;

    @Mock
    private LendV2CouponService couponService;

    @Mock
    private LendMatchManage lendMatchManage;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private StructureTryLendResolver structureTryLendResolver;

    @Mock
    private LendRouteResolver lendRouteResolver;

    @Mock
    private LendH5Manage lendH5Manage;

    @Mock
    private LendV2ObtainDataProcessor lendV2ObtainDataProcessor;

    @Mock
    private RepaymentWayNewService repaymentWayNewService;

    @Mock
    private LendV2RepaymentService repaymentService;

    @Mock
    private LendPurposeService lendPurposeService;

    @Mock
    private LendLocationService lendLocationService;

    @Mock
    private LendV2InsureService insureService;

    @Mock
    private FaceIdentifyService faceIdentifyService;

    @Mock
    private UserProfessionConfigService userProfessionConfigService;

    @Mock
    private LendRateDiscountService lendRateDiscountService;

    @Mock
    private PersonalInformationService personalInformationService;

    @Mock
    private LendCouponMarketManage lendCouponMarketManage;

    @Mock
    private UnionLoanService unionLoanService;

    @Mock
    private AssetBankConfigService assetBankConfigService;

    @Mock
    private LendRouteManage lendRouteManage;

    private TryLendV2Req buildMockTryLendReq() {
        return toObject("mockData/TryLendV2Req.json", TryLendV2Req.class);
    }

    private TrialSchemeV2Req buildMockTrialSchemeV2Req() {
        return toObject("mockData/TrialSchemeReq.json", TrialSchemeV2Req.class);
    }

    private TrialSchemeV2RespForClient buildMockTrialSchemeV2RespForClient() {
        return toObject("mockData/TrialSchemeResp.json", TrialSchemeV2RespForClient.class);
    }

    private LendMatchRequest buildMockLendRouteRequest() {
        return toObject("mockData/LendRouteReq.json", LendMatchRequest.class);
    }

    private LendRouteResponse buildMockLendRouteResponse() {
        return toObject("mockData/LendRouteResp.json", LendRouteResponse.class);
    }

    private TryLendV2Info buildMockTryLendV2Info() {
        return toObject("mockData/TryLendV2Info.json", TryLendV2Info.class);
    }

    private ObtainDataInfo buildMockObtainDataInfo() {
        return toObject("mockData/SchemeObtainDataInfo.json", ObtainDataInfo.class);
    }

    private TrailAnnualRateTipNewBo buildMockTrailAnnualRateTipBo() {
        return toObject("mockData/TrailAnnualRateTipBo.json", TrailAnnualRateTipNewBo.class);
    }

    private RepaymentInfoDto buildMockRepaymentInfoDto() {
        return toObject("mockData/RepayPlan.json", RepaymentInfoDto.class);
    }

    private LendPurposeDto buildMockLendPurposeDto() {
        return toObject("mockData/LendPurposeDto.json", LendPurposeDto.class);
    }

    private LendLocationDto buildMockLendLocationDto() {
        return toObject("mockData/LendLocationDto.json", LendLocationDto.class);
    }

    private AssetLoanAgreementResp buildMockAssetLoanAgreementResp() {
        return toObject("mockData/AssetLoanAgreementResp.json", AssetLoanAgreementResp.class);
    }

    private IncomeInfo buildMockIncomeInfo() {
        return toObject("mockData/IncomeInfo.json", IncomeInfo.class);
    }

    private MarriageInfo buildMockMarriageInfo() {
        return toObject("mockData/Marriage.json", MarriageInfo.class);
    }

    private UnionLoanBo buildMockUnionLoanBo() {
        return toObject("mockData/UnionConfig.json", UnionLoanBo.class);
    }

    private RateInfo buildMockRateInfo() {
        return toObject("mockData/RateInfo.json", RateInfo.class);
    }

    private MoreThanRateConfig buildMockMoreThanRateConfig() {
        return toObject("mockData/MoreThanRateConfig.json", MoreThanRateConfig.class);
    }

    @Test
    public void trialScheme() {

        TrialSchemeV2Req trialSchemeV2Req = buildMockTrialSchemeV2Req();
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();

        doNothing().when(recordService).storageSchemeRecord(loanLifeToken);
        doNothing().when(recordService).storageAmountRecord(trialSchemeV2Req);
        //轻资产
        when(cacheService.isLightAssetBankLend(Mockito.any())).thenReturn(false);
        when(configs.getLendV3Gray()).thenReturn(1);
        when(configs.getLightLendGray()).thenReturn(1);
        when(lightTrialSchemeService.trialScheme(trialSchemeV2Req)).thenReturn(null);
        //重资产
        when(cacheService.getBizType(loanLifeToken)).thenReturn("CASH");
        when(cacheService.getAssetBank(loanLifeToken)).thenReturn("HTBANK");
        when(cacheService.getAssetProductId(loanLifeToken)).thenReturn("HTBANK");
        when(cacheService.getAccountType(loanLifeToken)).thenReturn("heavy");
        when(cacheService.getTryLendV2Req(loanLifeToken)).thenReturn(buildMockTryLendReq());
        when(configs.getSpecialBanksForLandInsure()).thenReturn(Lists.newArrayList("CCICBANK"));
        when(couponService.requestCouponFrontList(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),false))
                .thenReturn(Lists.newArrayList());
        doNothing().when(cacheService).cacheLendSchemeCouponTimeConsuming("reqId",10000);
        when(cacheService.getLendAmount(loanLifeToken)).thenReturn(90000);
        when(cacheService.getStage(loanLifeToken)).thenReturn(12);
        when(cacheService.getRepaymentMethod(loanLifeToken)).thenReturn("PLAN_REPAY");
        when(cacheService.getCouponId(loanLifeToken)).thenReturn("123456");

        when(lendMatchManage.buildLendMatchParam(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenReturn(buildMockLendRouteRequest());
        doNothing().when(cacheService).cacheLendSchemeRouteTimeConsuming("reqId",457990);

        LendRouteV2Resp lendRouteV2Resp = LendRouteV2Resp.builder().assetBank("HTBANK").assetProductId("HTBANK").build();
        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(lendRouteV2Resp);

        when(structureTryLendResolver.copyRepayTypeBo(Mockito.any())).thenReturn(Lists.newArrayList());
        doNothing().when(lendRouteResolver).responseErrorCode(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());

        when(configs.getCacheAssetIdBankSwitch()).thenReturn(1);
        doNothing().when(cacheService).cacheAssetIdAndBank(Mockito.any(), Mockito.any(),Mockito.any());

        when(lendMatchManage.buildTryLendV2InfoForTrialScheme(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenReturn(buildMockTryLendV2Info());
        when(configs.getH5LendGraySwitchConfig()).thenReturn(0);
        when(lendH5Manage.buildH5StageInfo(Mockito.any())).thenReturn(H5StageInfo.builder().stageKey("stageKey").build());
        when(cacheService.getTryLendV2Info(loanLifeToken)).thenReturn(buildMockTryLendV2Info());

        //试算
        when(lendV2ObtainDataProcessor.obtainDataProcess(trialSchemeV2Req)).thenReturn(buildMockObtainDataInfo());
        when(configs.getTrailAnnualRateTipNewBo()).thenReturn(buildMockTrailAnnualRateTipBo());
        RepaymentWayBo repaymentWayBo = RepaymentWayBo.builder().tips("testTips").interestRateDesc("testInterestRateDesc").interestRateTitle("testInterestRateTitle").build();
        when(repaymentWayNewService.buildRepaymentWayInfo(Mockito.any())).thenReturn(repaymentWayBo);
        when(repaymentService.obtainRepayDetailInfo(Mockito.any(),Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any())).thenReturn(buildMockRepaymentInfoDto());
        when(lendPurposeService.obtainLendPurposeDto(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildMockLendPurposeDto());
        when(lendLocationService.obtainLendLocation(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(buildMockLendLocationDto());
        when(insureService.obtainInsureInfo(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
        when(insureService.obtainTyingInfo(Mockito.any())).thenReturn(null);
        when(faceIdentifyService.obtainAssetLoanAgreement(Mockito.any(),Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any())).thenReturn(buildMockAssetLoanAgreementResp());
        when(faceIdentifyService.obtainAssetOpenAccountAgreement(Mockito.any())).thenReturn(null);
        when(userProfessionConfigService.obtainUserOccupationBo(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
        when(lendRateDiscountService.showLendLowerInterestRate(Mockito.any(), Mockito.any(),"")).thenReturn(null);
        when(configs.getLendPersonalInfoGrayConfig()).thenReturn(1);
        Map<String,Object> map = Maps.newHashMap();
        map.put("income",buildMockIncomeInfo());
        map.put("marriage",buildMockMarriageInfo());
        map.put("company",CompanyInfo.builder().companyKey("公司名称").defaultDesc("若无可填“个人”").build());
        when(personalInformationService.implementPersonalSupplementaryInformation(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(map);

        when(lendCouponMarketManage.buildCouponMarketParam(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),
                Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),"")).thenReturn(LendCouponMarketStrategy.builder().businessType("businessType").build());
        when(lendCouponMarketManage.resolveTrialSchemeProcess(Mockito.any())).thenReturn(null);
        when(configs.getUnionLendV2Switch()).thenReturn(1);
        when(unionLoanService.checkUnion(Mockito.any())).thenReturn(true);

        Map<String, UnionLoanBo> unionLoanAssetMap = Maps.newHashMap();
        unionLoanAssetMap.put("HTBANK",buildMockUnionLoanBo());
        when(configs.getUnionLoanConfig()).thenReturn(unionLoanAssetMap);
        when(lendH5Manage.buildH5RepaymentInfo(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(null);
        when(assetBankConfigService.isLightAssetBank(Mockito.any())).thenReturn(false);

        Map<String, RateInfo> rateInfoMap = Maps.newHashMap();
        rateInfoMap.put("HTBANK",buildMockRateInfo());
        when(configs.getSignRateInfoConfig()).thenReturn(rateInfoMap);
        when(configs.getMoreThanRateConfig()).thenReturn(buildMockMoreThanRateConfig());
        when(lendRouteManage.lendRoute(Mockito.any())).thenReturn(buildMockTryLendV2Info());



        trialSchemeV2Service.trialScheme(trialSchemeV2Req);
    }
}
