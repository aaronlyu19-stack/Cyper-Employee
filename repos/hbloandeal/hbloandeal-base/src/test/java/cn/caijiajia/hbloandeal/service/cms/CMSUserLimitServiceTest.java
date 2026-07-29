package cn.caijiajia.hbloandeal.service.cms;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoan4CmsFeignClient;
import cn.caijiajia.hbloandeal.cms.UserLimitStatsInfo;
import cn.caijiajia.hbloandeal.contants.AssetTypeEnum;
import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.limit.LightLimitSyncService;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class CMSUserLimitServiceTest extends BaseMockTest {

    @InjectMocks
    private CMSUserLimitService cmsUserLimitService;

    @Mock
    private LightLimitSyncService lightLimitSyncService;

    @Mock
    private RiskaccountengineFeignClient riskaccountengineFeignClient;


    @Mock
    private CampaignLoan4CmsFeignClient campaignLoanFeignClient;

    @Test
    public void getUserLimitStatsInfo() {
        doNothing().when(lightLimitSyncService).notifySyncLightAssetsLimits(Mockito.any());
        List<GetLimitResp> limitRespList = Lists.newArrayList();
        GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setRiskAvailableAcl(60000);
        limitRespList.add(getLimitResp);
        when(riskaccountengineFeignClient.listLimits(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(limitRespList);
        UserLimitStatsInfo userLimitStatsInfo = cmsUserLimitService.getUserLimitStatsInfo("uid",AssetTypeEnum.HEAVY_ASSET);
        Assert.assertEquals(userLimitStatsInfo.getTotalAvailableLimit(), "600.00");
    }




    @Test
    public void getUserLimitStatsInfo_new() {
        String uid = "test_uid";
        AssetTypeEnum accountType = AssetTypeEnum.HEAVY_ASSET;
        doNothing().when(lightLimitSyncService).notifySyncLightAssetsLimits(Mockito.any());
        String jsonStr = toJsonString("mockData/GetLimitRespList.json");
        List<GetLimitResp> limitRespList =JSON.parseArray(jsonStr,GetLimitResp.class);
        when(riskaccountengineFeignClient.listLimits(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(limitRespList);
        UserLimitStatsInfo result = cmsUserLimitService.getUserLimitStatsInfo(uid,accountType);
        Assert.assertEquals(result.getTotalAvailableLimit(), "100.00");
    }

    @Test
    public void getUserLimitStatsInfo_01() {
        String uid = "test_uid";
        AssetTypeEnum accountType = AssetTypeEnum.LIGHT_ASSET;
        doNothing().when(lightLimitSyncService).notifySyncLightAssetsLimits(Mockito.any());
        CommonResp lightAssetLimitByUid  = new CommonResp();
        lightAssetLimitByUid.setData("data");
        when(campaignLoanFeignClient.getLightAssetLimitByUid(uid)).thenReturn(lightAssetLimitByUid);
        UserLimitStatsInfo result = cmsUserLimitService.getUserLimitStatsInfo(uid,accountType);
        Assert.assertEquals(result.getLightTotalAvailableLimit(), "data");
    }

    @Test
    public void getUserLimitStatsInfo_02() {
        String uid = "test_uid";
        AssetTypeEnum accountType = AssetTypeEnum.TOTAL_ASSET;
        doNothing().when(lightLimitSyncService).notifySyncLightAssetsLimits(Mockito.any());
        CommonResp lightAssetLimitByUid  = new CommonResp();
        lightAssetLimitByUid.setData("data_02");
        when(campaignLoanFeignClient.getAllAssetLimitByUid(uid)).thenReturn(lightAssetLimitByUid);
        UserLimitStatsInfo result = cmsUserLimitService.getUserLimitStatsInfo(uid,accountType);
        Assert.assertEquals(result.getLightAndHeavyAvailableLimit(), "data_02");
    }
}