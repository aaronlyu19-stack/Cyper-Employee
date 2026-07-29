package cn.caijiajia.hbloandeal.service.lendv3.light;

import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.cms.CMSLightLendService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

/**
 * 根据LendMatch返回，校验可用额度、可借金额、且通过路由后的返回结果
 * 单测
 *
 * @author sjh
 * @date 2022/4/19 8:26 PM
 */
public class LendMatchCheckResolverTest extends BaseMockTest {
    @InjectMocks
    private LendMatchCheckResolver lendMatchCheckResolver;

    @Mock
    private TryLendV4Manage tryLendV4Manage;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private CMSLightLendService cmsLightLendService;

    @Mock
    private Configs configs;

    @Mock
    private UserBehaviorService userBehaviorService;

    @Mock
    private AppletSupportService appletSupportService;

    private TryLendV2Req buildTryLendV2Req() {
        return toObject("mockData/TryLendV2Req.json", TryLendV2Req.class);
    }

    private Map<String, MatchErrorCodeMsgInfo> matchErrorCodeMsgInfo() {
        return toObject("mockData/MatchErrorCodeMsgInfo.json", Map.class);
    }

    private LendMatchResponse buildLendMatchResponse() {
        return toObject("mockData/LendMatchResp.json", LendMatchResponse.class);
    }


    @Test
    public void hitLendV4GrayTrue() {
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        LendMatchV2Resp lendMatchV2Resp = new LendMatchV2Resp();
        lendMatchV2Resp.setRespCode(200);
        lendMatchV2Resp.setMinLend(0);
        when(lendV2CacheService.queryLendMatchV2(Mockito.any())).thenReturn(lendMatchV2Resp);
        when(recordService.queryRecord()).thenReturn(new LendPrepositionRecord());
        lendMatchCheckResolver.resolveLendProcess(buildTryLendV2Req());
    }

    @Test
    public void hitLendV4GrayFalse() {
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        LendMatchResponse lendMatchV2Resp = new LendMatchResponse();
        lendMatchV2Resp.setRespCode(200);
        lendMatchV2Resp.setMinLend(0);
        when(lendV2CacheService.queryLendMatch(Mockito.any())).thenReturn(lendMatchV2Resp);
        when(recordService.queryRecord()).thenReturn(new LendPrepositionRecord());
        lendMatchCheckResolver.resolveLendProcess(buildTryLendV2Req());
    }

    @Test
    public void hitLendV3GrayFalse(){
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);

        LendMatchResponse lendMatchV2Resp = new LendMatchResponse();
        lendMatchV2Resp.setRespCode(2000);
        lendMatchV2Resp.setMinLend(0);
        when(lendV2CacheService.queryLendMatch(Mockito.any())).thenReturn(lendMatchV2Resp);

        Map<String, MatchErrorCodeMsgInfo> stringMatchErrorCodeMsgInfoMap = matchErrorCodeMsgInfo();
        Map<String, MatchErrorCodeMsgInfo> map2 = new HashMap<>();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfoV2 = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("default")), MatchErrorCodeMsgInfo.class);
        map2.put("default",matchErrorCodeMsgInfoV2);
        when(configs.getLendV3ErrorCodeMessage()).thenReturn(map2);
        when(recordService.queryRecord()).thenReturn(new LendPrepositionRecord());
        lendMatchCheckResolver.resolveLendProcess(buildTryLendV2Req());
    }


    @Test
    public void dealAlertInfo() {
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = new MatchErrorCodeMsgInfo();
        matchErrorCodeMsgInfo.setAlertInfo(new AlertInfo());
        TryLendV2Req tryLendV2Req = buildTryLendV2Req();
        tryLendV2Req.setBizType(BizTypeCode.HB_IMPREST.name());
        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        lendMatchCheckResolver.dealAlertInfo(new LendPrepositionRecord(),matchErrorCodeMsgInfo,tryLendV2Req,21000);
    }

    @Test
    public void dealConfirmInfo(){
        Map<String, MatchErrorCodeMsgInfo> stringMatchErrorCodeMsgInfoMap = matchErrorCodeMsgInfo();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("900003")), MatchErrorCodeMsgInfo.class);
        stringMatchErrorCodeMsgInfoMap.put("900003",matchErrorCodeMsgInfo);
        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        Map<String, String> map = new HashMap<>();
        map.put("BALANCE_TRANSFER","借到信用卡产品");
        map.put("HUGE_LOAN","大额贷");
        map.put("CASH","借现金");
        map.put("BUSINESS_LOAN","小微贷");
        map.put("default","该借款产品");
        when(configs.getLendV3InterceptBizTypeText()).thenReturn(map);

        lendMatchCheckResolver.dealConfirmInfo(900003,matchErrorCodeMsgInfo,buildTryLendV2Req(),new LendPrepositionRecord(),"");
    }

    @Test
    public void dealConfirmInfoV2() {
        Map<String, MatchErrorCodeMsgInfo> stringMatchErrorCodeMsgInfoMap = matchErrorCodeMsgInfo();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("900004")), MatchErrorCodeMsgInfo.class);
        stringMatchErrorCodeMsgInfoMap.put("900004", matchErrorCodeMsgInfo);

        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        Map<String, String> map = new HashMap<>();
        map.put("BALANCE_TRANSFER", "借到信用卡产品");
        map.put("HUGE_LOAN", "大额贷");
        map.put("CASH", "借现金");
        map.put("BUSINESS_LOAN", "小微贷");
        map.put("default", "该借款产品");
        when(configs.getLendV3InterceptBizTypeText()).thenReturn(map);
        TryLendV2Req tryLendV2Req = buildTryLendV2Req();
        tryLendV2Req.setAccountType("light");
        lendMatchCheckResolver.dealConfirmInfo(900004, matchErrorCodeMsgInfo, tryLendV2Req, new LendPrepositionRecord(), "");
    }

    @Test
    public void dealConfirmInfoV3() {
        Map<String, MatchErrorCodeMsgInfo> stringMatchErrorCodeMsgInfoMap = matchErrorCodeMsgInfo();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("900005")), MatchErrorCodeMsgInfo.class);
        stringMatchErrorCodeMsgInfoMap.put("900005", matchErrorCodeMsgInfo);

        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        Map<String, String> map = new HashMap<>();
        map.put("BALANCE_TRANSFER", "借到信用卡产品");
        map.put("HUGE_LOAN", "大额贷");
        map.put("CASH", "借现金");
        map.put("BUSINESS_LOAN", "小微贷");
        map.put("default", "该借款产品");
        when(configs.getLendV3InterceptBizTypeText()).thenReturn(map);
        TryLendV2Req tryLendV2Req = buildTryLendV2Req();
        tryLendV2Req.setAccountType("light");

        Map<String, MatchErrorCodeMsgInfo> map2 = new HashMap<>();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfoV2 = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("default")), MatchErrorCodeMsgInfo.class);
        map2.put("default",matchErrorCodeMsgInfoV2);
        when(configs.getLendV3ErrorCodeMessage()).thenReturn(map2);

        lendMatchCheckResolver.dealConfirmInfo(900005, matchErrorCodeMsgInfo, tryLendV2Req, new LendPrepositionRecord(), "");
    }

    @Test
    public void dealConfirmInfoV4() {
        Map<String, MatchErrorCodeMsgInfo> stringMatchErrorCodeMsgInfoMap = matchErrorCodeMsgInfo();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("900005")), MatchErrorCodeMsgInfo.class);
        stringMatchErrorCodeMsgInfoMap.put("900005", matchErrorCodeMsgInfo);

        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        Map<String, String> map = new HashMap<>();
        map.put("BALANCE_TRANSFER", "借到信用卡产品");
        map.put("HUGE_LOAN", "大额贷");
        map.put("CASH", "借现金");
        map.put("BUSINESS_LOAN", "小微贷");
        map.put("default", "该借款产品");
        when(configs.getLendV3InterceptBizTypeText()).thenReturn(map);
        TryLendV2Req tryLendV2Req = buildTryLendV2Req();
        lendMatchCheckResolver.dealConfirmInfo(900005, matchErrorCodeMsgInfo, tryLendV2Req, new LendPrepositionRecord(), "");
    }


    @Test
    public void dealConfirmInfoV5() {
        Map<String, MatchErrorCodeMsgInfo> stringMatchErrorCodeMsgInfoMap = matchErrorCodeMsgInfo();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = JSONObject.parseObject(JSON.toJSONString(stringMatchErrorCodeMsgInfoMap.get("50001")), MatchErrorCodeMsgInfo.class);
        stringMatchErrorCodeMsgInfoMap.put("50001", matchErrorCodeMsgInfo);
        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        TryLendV2Req tryLendV2Req = buildTryLendV2Req();
        when((cmsLightLendService.buildUrl(false,null,null,null))).thenReturn("123");
        lendMatchCheckResolver.dealConfirmInfo(50001, matchErrorCodeMsgInfo, tryLendV2Req, new LendPrepositionRecord(), "");
    }

    @Test
    public void sendLightInterceptUserBehavior(){
        doNothing().when(userBehaviorService).saveBehavior(Mockito.any());
        lendMatchCheckResolver.sendLightInterceptUserBehavior(buildLendMatchResponse());
    }

    @Test
    public void buildLightInterceptResp() {
        Map<String, String> map = new HashMap<>();
        map.put("lendCheckButtonRightName", "立即申请");
        map.put("lendCheckButtonLeftName", "取消");
        map.put("title", "提示");
        when(configs.getCmsLightBankJumpUrl()).thenReturn(map);
        when(recordService.queryRecord()).thenReturn(new LendPrepositionRecord());
        doNothing().when(recordService).sendMetricsLogger(Mockito.any());
        when((cmsLightLendService.buildUrl(false,null,null,null))).thenReturn("123");
        lendMatchCheckResolver.buildLightInterceptResp(buildLendMatchResponse());
    }
}
