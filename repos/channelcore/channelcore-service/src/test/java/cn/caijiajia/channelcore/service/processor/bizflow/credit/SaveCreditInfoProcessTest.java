package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditCoreInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditCoreInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.req.PushDataReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.common.resp.PushDataResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 16:05
 */
public class SaveCreditInfoProcessTest {

    @InjectMocks
    private SaveCreditInfoProcess saveCreditInfoProcess;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CreditcoreFeignClient creditcoreFeignClient;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

        @Test
    public void doProcessing() {
            // Mocking the required objects
            ProcessContext<BizContext> processContext = Mockito.mock(ProcessContext.class);
            BizContext bizContext = Mockito.mock(BizContext.class);
            Map<String, Object> facts = new HashMap<>();
            CreditApplyRequest applyRequest = Mockito.mock(CreditApplyRequest.class);
            LBSInfoReq lbsInfoReq = Mockito.mock(LBSInfoReq.class);
            JSONObject channelParam = Mockito.mock(JSONObject.class);
            CreditDataCollectReq infoReq = Mockito.mock(CreditDataCollectReq.class);
            CreditDataCollectResp infoResp = Mockito.mock(CreditDataCollectResp.class);
            PushDataReq infoReq1 = Mockito.mock(PushDataReq.class);
            PushDataResp infoResp1 = Mockito.mock(PushDataResp.class);

            Mockito.when(processContext.getFacts()).thenReturn(facts);
            Mockito.when(bizContext.getCreditApplyRequest()).thenReturn(applyRequest);
            Mockito.when(applyRequest.getLbsInfoBO()).thenReturn(lbsInfoReq);
            Mockito.when(configsUtil.getChannelParam(Mockito.anyString())).thenReturn(channelParam);
            Mockito.when(channelParam.getString("creditCoreTokenId")).thenReturn("tokenId");

            facts.put("uid", "uid");
            facts.put("channel", "channel");
            facts.put(ChannelParamConstants.CREDITCORE_INFO_KEY, new Object());

            Mockito.when(lbsInfoReq.getMeridian()).thenReturn("meridian");
            Mockito.when(lbsInfoReq.getParallel()).thenReturn("parallel");

            Mockito.when(infoResp.getCollectStatus()).thenReturn(CreditCollectStatusEnum.SUCCESS);
            JSONObject lbsGetReGeoV2 = Mockito.mock(JSONObject.class);
            Mockito.when(lbsGetReGeoV2.getString("province")).thenReturn("province");
            Mockito.when(lbsGetReGeoV2.getString("city")).thenReturn("city");
            Mockito.when(lbsGetReGeoV2.getString("district")).thenReturn("district");
            Mockito.when(infoResp.getData().get("LbsGetReGeoV2")).thenReturn(lbsGetReGeoV2);

            Mockito.when(creditcoreFeignClient.dataCollect(infoReq)).thenReturn(infoResp);
            Mockito.when(infoResp.getCollectStatus()).thenReturn(CreditCollectStatusEnum.SUCCESS);
            Mockito.when(infoResp.getData()).thenReturn(JSONObject.parseObject("{}"));

            Mockito.when(creditcoreFeignClient.pushData(infoReq1)).thenReturn(infoResp1);
            Mockito.when(infoResp1.getCode()).thenReturn("0000");

            // Invoke the method to be tested
            boolean result = saveCreditInfoProcess.doProcessing(processContext, bizContext);

    }
}