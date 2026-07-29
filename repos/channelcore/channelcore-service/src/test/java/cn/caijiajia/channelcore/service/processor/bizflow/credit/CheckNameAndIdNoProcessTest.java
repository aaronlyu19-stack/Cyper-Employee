package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 15:25
 */
public class CheckNameAndIdNoProcessTest {
    @Mock
    private CustomerCenterGrayService customerCenterGrayService;

    @Mock
    private CreditcoreFeignClient creditcoreFeignClient;

    @Mock
    private ConfigsUtil configsUtil;

    @InjectMocks
    private CheckNameAndIdNoProcess checkNameAndIdNoProcess;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void doProcessing() {
        // Mock ProcessContext and BizContext
        // Mock facts and channel
        Map<String, Object> facts = new HashMap<>();
        facts.put("channel", "Test Channel");
        facts.put("uid", "Test Uid");

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        CreditApplyRequest applyRequest = new CreditApplyRequest();
        UserBaseInfoReq userBaseInfoBO = new UserBaseInfoReq();
        userBaseInfoBO.setName("Test Name");
        userBaseInfoBO.setIdentificationNo("Test IdNo");
        applyRequest.setUserBaseInfoBO(userBaseInfoBO);


        // Mock getUserInfoByCertInfo method
        UserRealInfo userRealInfo = new UserRealInfo();
        userRealInfo.setUname("Test Name");
        Mockito.when(customerCenterGrayService.getUserInfoByCertInfo(null,userBaseInfoBO.getIdentificationNo(), 1)).thenReturn(null);

        // Mock getChannelParam method
        JSONObject channelParam = new JSONObject();
        channelParam.put("creditCoreTokenId", "Test TokenId");
        Mockito.when(configsUtil.getChannelParam("Test Channel")).thenReturn(channelParam);

        // Mock dataCollect method
        CreditDataCollectReq infoReq = new CreditDataCollectReq();
        infoReq.setUid("Test Uid");
        infoReq.setCreditName("YUAN_JIN_ANTI_FRAUD");
        infoReq.setTokenId(channelParam.getString("creditCoreTokenId"));
        JSONObject param = new JSONObject();
        param.put("name", "Test Name");
        param.put("idNo", "Test IdNo");
        infoReq.setParam(param);

        CreditDataCollectResp infoResp = new CreditDataCollectResp();
        infoResp.setCollectStatus(CreditCollectStatusEnum.SUCCESS);
        JSONObject yuanJinAntiFraudResult = new JSONObject();
        yuanJinAntiFraudResult.put("Result", "一致");
        infoResp.setData(Collections.singletonMap("YuanJinAntiFraud", yuanJinAntiFraudResult));

        Mockito.when(creditcoreFeignClient.dataCollect(infoReq)).thenReturn(infoResp);


        BizContext bizContext = BizContext.builder().creditApplyRequest(applyRequest).build();

        // Call doProcessing method
        checkNameAndIdNoProcess.doProcessing(processContext, bizContext);


    }
}