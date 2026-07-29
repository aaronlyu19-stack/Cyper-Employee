package cn.caijiajia.hbloandeal.service.cms;


import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.cms.LightBanksInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.req.LendMatchV2Req;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Map;

import static org.mockito.Mockito.when;


public class CMSLightLendServiceTest extends BaseMockTest {

    @InjectMocks
    private CMSLightLendService cmsLightLendService;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private Configs configs;

    @Test
    public void queryLightListInfo() {
        LendMatchV2Resp lendMatchResponse = toObject("mockData/LightLendMatchV2.json", LendMatchV2Resp.class);
        when(cacheService.queryLightLendMatch(Mockito.any())).thenReturn(lendMatchResponse);
        Map<String,String> jumpUrlMap = Maps.newHashMap();
        jumpUrlMap.put("TRAFFIC_TRANSFER","huanbei://lc/borrow?bizType=BALANCE_TRANSFER&AccountType=light&assetBank=%s&assetProductId=%s");
        jumpUrlMap.put("TT_CASH","https://c.lattebank.com/apphq/hb/x1/lc/borrow?bizType=CASH&accountType=light&assetBank=%s&assetProductId=%s");
        when(configs.getCmsLightBankJumpUrl()).thenReturn(jumpUrlMap);
        LightBanksInfo lightBanksInfo = cmsLightLendService.queryLightListInfo("uid");
        Assert.assertEquals(lightBanksInfo.getLightBanksInfo().get(0).getBankName(), "360借条（新）");
    }

    @Test
    public void buildLendMatchParamForCmsV2(){
        LendMatchV2Req lendMatchRequest = cmsLightLendService.buildLendMatchParamForCmsV2("uid","CMS");
        Assert.assertEquals(lendMatchRequest.getAssetType(), AssetTypeEnum.LIGHT.name());
    }

    @Test
    public void buildLendMatchParamForCmsTest() {
        String uid = "testUid";
        LendMatchV2Req request = cmsLightLendService.buildLendMatchParamForCmsV2(uid,"CMS");
        Assert.assertEquals(request.getBizType(), "CASH");

    }


    @Test
    public void queryLightListInfo_new() {
        LendMatchV2Resp response = toObject("mockData/LightLendMatchV2.json", LendMatchV2Resp.class);
        when(cacheService.queryLightLendMatch(Mockito.any())).thenReturn(response);
        String jsonStr = toJsonString("mockData/CmsLightBankJumpConfig.json");
        Map configResult =  (Map)JSON.parse(jsonStr);
        when(configs.getCmsLightBankJumpUrl()).thenReturn(configResult);
        ParameterThreadLocal.setIv(1050801);
        LightBanksInfo result = cmsLightLendService.queryLightListInfo(Mockito.any());
        LightBanksInfo.LightBankInfo lightBankInfo = result.getLightBanksInfo().get(0);
        Assert.assertEquals(lightBankInfo.getBankName(), "360借条（新）");

    }
}
