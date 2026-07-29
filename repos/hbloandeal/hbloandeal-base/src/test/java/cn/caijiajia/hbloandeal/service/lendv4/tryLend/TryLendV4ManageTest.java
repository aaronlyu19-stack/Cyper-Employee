package cn.caijiajia.hbloandeal.service.lendv4.tryLend;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.PreciseRecoveryBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.OnlineLendService;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRouteManage;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class TryLendV4ManageTest extends BaseMockTest {

    @InjectMocks
    private TryLendV4Manage tryLendV4Manage;

    @Mock
    private Configs configs;

    @Mock
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Mock
    private LendMatchManage lendMatchManage;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private AppletSupportService appletSupportService;

    @Mock
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Mock
    private LendRouteManage lendRouteManage;

    @Mock
    private OnlineLendService onlineLendService;

    @Mock
    private TryLendV4Manage proxy;

    @Test
    public void dealLendMatchV2() {
        when(lendMatchManage.dealAssetType("accountType")).thenReturn(AssetTypeEnum.HEAVY.name());
        LendMatchV2Resp matchV2Resp = new LendMatchV2Resp();
        matchV2Resp.setMaxLend(1000);
        matchV2Resp.setRespMsg("resp");
        when(lendEngineRouteFeignClient.lendMatchV2(Mockito.any())).thenReturn(matchV2Resp);
        doNothing().when(cacheService).cacheLendMatchTimeConsuming("111", 2233);
        doNothing().when(cacheService).cacheLendMatchV2("loanLifeToken", matchV2Resp);
        when(cacheService.queryOnLineLendFlag(Mockito.any())).thenReturn(true);
        when(lendRouteManage.buildBizTypeTag(Mockito.any(),Mockito.any())).thenReturn("convenientTag");
        when(appletSupportService.isHitGray()).thenReturn(false);
        TryLendV2Req tryLendV2Req = new TryLendV2Req();
        tryLendV2Req.setProduct("productCd");
        tryLendV2Req.setBizType("CASH");
        tryLendV2Req.setAccountType(AccountType.ACCOUNT_TYPE_LIGHT);
        ParameterThreadLocal.setBorrowVersion(10444);
        tryLendV4Manage.dealLendMatchV2("LOAN", tryLendV2Req, "uid", false, "loanLifeToken","heavy");
        Assert.assertEquals(matchV2Resp.getRespMsg(), "resp");

        LendMatchV2Resp lendMatchV2Resp = toObject("mockData/LendMatchV2CommonResp.json", LendMatchV2Resp.class);
        when(lendEngineRouteFeignClient.lendMatchV2(Mockito.any())).thenReturn(lendMatchV2Resp);
        tryLendV4Manage.dealLendMatchV2("LOAN", tryLendV2Req, "uid", false, "loanLifeToken","heavy");



    }


    @Test
    public void hitLendV4Gray() {
        when(lendSupplementGrayUtils.getSupportConvenientCountDown()).thenReturn(0);
        tryLendV4Manage.hitLendV4Gray("loanLifeToken","light",LendSchemeSceneEnum.HOME_PAGE);

        tryLendV4Manage.hitLendV4Gray("loanLifeToken","light",LendSchemeSceneEnum.COUNTDOWN_TRY_LEND_PAGE);

        when(cacheService.getAccountType(Mockito.any())).thenReturn("heavy");
        when(appletSupportService.isHitGray()).thenReturn(true);
        tryLendV4Manage.hitLendV4Gray("loanLifeToken",null,null);

        when(appletSupportService.isHitGray()).thenReturn(false);
        when(configs.getLendV4FirstStepRiskGray()).thenReturn(1);
        tryLendV4Manage.hitLendV4Gray("loanLifeToken",null,null);

        when(configs.getLendV4FirstStepRiskGray()).thenReturn(0);
        when(configs.getLightLendV4FirstStepRiskGray()).thenReturn(1);
        when(cacheService.getAccountType(Mockito.any())).thenReturn("light");
        tryLendV4Manage.hitLendV4Gray("loanLifeToken",null,null);

        when(configs.getLightLendV4FirstStepRiskGray()).thenReturn(0);
        tryLendV4Manage.hitLendV4Gray("loanLifeToken",null,null);
    }
    @Test
    public void hitLendV4Gray_1() {
        when(lendSupplementGrayUtils.getSupportConvenientCountDown()).thenReturn(1);
        String accountType = "heavy";
        when(cacheService.getAccountType("loanLifeToken")).thenReturn(accountType);
        when(configs.getLendV4FirstStepRiskGray()).thenReturn(1);
        tryLendV4Manage.hitLendV4Gray("loanLifeToken",AccountType.ACCOUNT_TYPE_HEAVY,LendSchemeSceneEnum.HOME_PAGE);
    }

    @Test
    public void dealRecoveryStageListForRouteTest(){
        // 场景一
        tryLendV4Manage.dealRecoveryStageListForRoute(null,null,null,null);
        // 场景二
        when(configs.getConvenientV2StageGrayConfig()).thenReturn(0);
        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRouteV3Resp,null,null,null);
        // 场景三
        when(configs.getConvenientV2StageGrayConfig()).thenReturn(1);
        lendRouteV3Resp.setRepayTypList(null);
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRouteV3Resp,null,null,null);
        // 场景四
        LendRouteV3Resp lendRoute = toObject("mockData/LendRouteV2CommonResp.json", LendRouteV3Resp.class);
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRoute,null,null,null);
        // 场景五
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRoute,LendSchemeSceneEnum.HOME_PAGE,null,null);
        // 场景六
        when(cacheService.queryPreciseRecoveryResult(Mockito.any())).thenReturn(null);
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRoute,LendSchemeSceneEnum.HOME_PAGE,null, ConvenientBizSceneEnum.PRECISE_RECOVERY);
        // 场景七
        when(cacheService.queryPreciseRecoveryResult(Mockito.any())).thenReturn(PreciseRecoveryBo.builder().recommendStageList(null).build());
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRoute,LendSchemeSceneEnum.HOME_PAGE,null, ConvenientBizSceneEnum.PRECISE_RECOVERY);
        // 场景八
        when(cacheService.queryPreciseRecoveryResult(Mockito.any())).thenReturn(PreciseRecoveryBo.builder().recommendStageList(Lists.newArrayList("6","12")).build());
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRoute,LendSchemeSceneEnum.HOME_PAGE,null, ConvenientBizSceneEnum.PRECISE_RECOVERY);
    }

    @Test
    public void eliminateFreeRepayForLendV3RouteTest(){
        when(configs.getLendFreeRepayGray()).thenReturn(1);
        tryLendV4Manage.eliminateFreeRepayForLendV3Route(new LendRouteResponse());

        when(configs.getLendFreeRepayGray()).thenReturn(0);
        tryLendV4Manage.eliminateFreeRepayForLendV3Route(null);

        tryLendV4Manage.eliminateFreeRepayForLendV3Route(new LendRouteResponse());

        LendRouteResponse lendRoute = toObject("mockData/LendMatchV2CommonResp.json", LendRouteResponse.class);
        tryLendV4Manage.eliminateFreeRepayForLendV3Route(lendRoute);
    }

    @Test
    public void eliminateFreeRepayForLendV4RouteTest(){
        when(configs.getLendFreeRepayGray()).thenReturn(1);
        tryLendV4Manage.eliminateFreeRepayForLendV4Route(new LendRouteV3Resp());

        when(configs.getLendFreeRepayGray()).thenReturn(0);
        tryLendV4Manage.eliminateFreeRepayForLendV4Route(null);

        tryLendV4Manage.eliminateFreeRepayForLendV4Route(new LendRouteV3Resp());

        LendRouteV3Resp lendRoute = toObject("mockData/LendRouteV2CommonResp.json", LendRouteV3Resp.class);

        tryLendV4Manage.eliminateFreeRepayForLendV4Route(lendRoute);

    }
}
