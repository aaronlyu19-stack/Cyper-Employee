package cn.caijiajia.hbloandeal.service.lendv3.light;

import cn.caijiajia.hbloandeal.bo.CouponLevelInfoConfig;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.lendv2.NoticeInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.magicquery.MagicQueryInvokeService;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

/**
 * 功能描述：轻资产优化新流程管理类单测
 *
 * @author sjh
 * @date 2022/4/19 9:47 AM
 */
public class LightManageServiceTest extends BaseMockTest {
    @InjectMocks
    private LightManageService lightManageService;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CardService lendV2CardService;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private LendRouteResolver lendRouteResolver;

    @Mock
    private MagicQueryInvokeService magicQueryInvokeService;


    private LendMatchResponse buildLendMatchResponse() {
        return toObject("mockData/LendMatchResp.json", LendMatchResponse.class);
    }

    private LendMatchBo buildLendMatchBo() {
        return toObject("mockData/LendMatchResp.json", LendMatchBo.class);
    }

    private TryLendV2Req buildTryLendV2Req() {
        return toObject("mockData/TryLendV2Req.json", TryLendV2Req.class);
    }

    private Map<String, LendV2PageBo> buildLendV2PageConfig() {
        return toObject("mockData/LendV2PageConfig.json", Map.class);
    }


    @Test
    public void buildLendInfoTest() {
        Map<String, LendV2PageBo> stringLendV2PageBoMap = buildLendV2PageConfig();

        LendV2PageBo balance_transfer = JSONObject.parseObject(JSON.toJSONString(stringLendV2PageBoMap.get("CASH")), LendV2PageBo.class);
        stringLendV2PageBoMap.put("CASH", balance_transfer);

        when(configs.getLendV2PageConfig()).thenReturn(stringLendV2PageBoMap);

        Map<String, Map<String, Integer>> resultMap = Maps.newHashMap();

        Map<String, Integer> minAmountUnitConfig = new HashMap<>();
        minAmountUnitConfig.put("BALANCE_TRANSFER", 10000);
        minAmountUnitConfig.put("CASH", 10000);
        minAmountUnitConfig.put("HUGE_LOAN", 10000);
        minAmountUnitConfig.put("HB_IMPREST", 100);
        minAmountUnitConfig.put("default", 10000);

        resultMap.put("default", minAmountUnitConfig);
        when(configs.getLendAmountUnitConfig()).thenReturn(resultMap);

        Map<String, String> lightLendPageConfig = new HashMap<>();
        lightLendPageConfig.put("lightBankTitle", "最高可借");
        lightLendPageConfig.put("comment", "总可用额度<font color='#FF7859' size=14>¥%s</font>，可选择以下产品逐一借出");
        lightLendPageConfig.put("title", "还款计划");
        lightLendPageConfig.put("repayPlanKey", "借款期限");
        lightLendPageConfig.put("firstMonthContent", "首月应还%s");
        when(configs.getLightLendPageConfig()).thenReturn(lightLendPageConfig);

        when(lendV2CardService.useDebitOnly(Mockito.any(), Mockito.any())).thenReturn(false);

        Map<String, NoticeInfo> noticeInfoConfig = new HashMap<>();
        noticeInfoConfig.put("CASH", NoticeInfo.builder().lendNotice("警惕“购物退款”等诈骗信息，切勿向陌生账户转账").lendNoticeUrl("").repaymentMethodNotice("").stageNotice("").build());
        when(configs.getNoticeInfoConfig()).thenReturn(noticeInfoConfig);

        when(configs.getLightLendCouponMarketSwitchConfig()).thenReturn(0);

        Map<String, String> trackNameBizTypeMap = new HashMap<>();
        trackNameBizTypeMap.put("CASH", "代还信用卡");
        when(configs.getTrackNameBizType()).thenReturn(trackNameBizTypeMap);

        doNothing().when(cacheService).cacheLightAssetBankLend(Mockito.any(), Mockito.anyBoolean());
        doNothing().when(cacheService).cacheAccountType(Mockito.any(), Mockito.any());
        doNothing().when(cacheService).cacheBizType(Mockito.any(), Mockito.any());

        when(lendRouteResolver.obtainMaxMinAmount(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(new LendRouteResolver.MaxMinAmount());
        when(lendRouteResolver.buildLendTipInfo(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(new HashMap<>());
        when(lendRouteResolver.buildRecommendAmountInfo(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);

        lightManageService.buildLendInfo(buildLendMatchBo(), buildTryLendV2Req());
    }

    @Test
    public void buildLendCouponMarketTest() {
        when(configs.getLendCouponMarketMockConfig()).thenReturn(1);
        when(configs.getLightLendMarketingConfigs()).thenReturn(CouponLevelInfoConfig.builder().tryLend(CouponLevelInfoConfig.CouponLevelInfo.builder().buttonName("拿优惠").message("全额借出，可获得提额降息机会哦").level(1).build()).build());
        lightManageService.buildLendCouponMarket(buildTryLendV2Req(), buildLendMatchBo());
    }

    @Test
    public void needShowLightLendCouponMarketTest() {
        when(configs.getLendCouponMarketMockConfig()).thenReturn(0);
        when(configs.getLightLendCouponMarketConfig()).thenReturn(Lists.newArrayList("test"));
        when(magicQueryInvokeService.lendCouponUserTagsByMagic(Mockito.any(), Mockito.any())).thenReturn(true);
        boolean b = lightManageService.needShowLightLendCouponMarket("123");
        Assert.assertFalse(b);
    }
    @Test
    public void getAllLightBanksTest() {
        lightManageService.getAllLightBanks(buildLendMatchResponse());
    }

    @Test
    public void getBankInfoByBankTest() {
        lightManageService.getBankInfoByBank(buildLendMatchResponse(), "PSXK");
    }
}