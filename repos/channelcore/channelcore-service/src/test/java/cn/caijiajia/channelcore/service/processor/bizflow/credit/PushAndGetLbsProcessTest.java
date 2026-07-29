package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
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
 * @date 2023/12/6 15:57
 */
public class PushAndGetLbsProcessTest {

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CreditcoreFeignClient creditcoreFeignClient;

    @InjectMocks
    private PushAndGetLbsProcess pushAndGetLbsProcess;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void doProcessing() {
        Map<String, Object> facts = new HashMap<>();
        facts.put("uid", "123");
        facts.put("channel", "channel1");
        LBSInfoReq lbsInfoReq=new LBSInfoReq();
        lbsInfoReq.setDetailAddress("111111");

        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setApplyNo("testApplyNo");
        applyRequest.setLbsInfoBO(lbsInfoReq);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();
        BizContext request = BizContext.builder().creditApplyRequest(applyRequest).build();

        JSONObject channelParam = new JSONObject();
        channelParam.put("creditCoreTokenId","11111");

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString())).thenReturn(channelParam);


        CreditDataCollectResp infoResp = new CreditDataCollectResp();
        Mockito.when(creditcoreFeignClient.dataCollect(Mockito.any())).thenReturn(null);

        pushAndGetLbsProcess.doProcessing(processContext, request);

    }
}