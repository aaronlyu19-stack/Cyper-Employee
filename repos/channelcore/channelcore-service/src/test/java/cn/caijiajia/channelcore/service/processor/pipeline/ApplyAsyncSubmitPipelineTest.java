package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.impl.UserApplyServiceImpl;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 16:09
 */
public class ApplyAsyncSubmitPipelineTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private UserApplyServiceImpl userApplyService;

    @Mock
    private TerminalProcessService terminalProcessService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private HttpReqContextLocal httpReqContextLocal;

    @Mock
    private UserApplyLogMapper userApplyLogMapper;

    @InjectMocks
    private ApplyAsyncSubmitPipeline applyAsyncSubmitPipeline;

    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void pipelineProcess() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        // Mock data
        String channel = "channel";
        String lawId = "lawId";
        String uid = "uid";
        String applyNo = "applyNo";
        PipelineProcessRequest request = PipelineProcessRequest.builder().build();
        request.setFacts("{\"channel\":\"channel\",\"lawId\":\"lawId\",\"uid\":\"uid\",\"applyNo\":\"applyNo\"}");
        request.setContextParam("contextParam");
        request.setMaxTimes(2);
        // Mock userApplyWrapMapper
        UserApply ua = new UserApply();
        ua.setUid("uid");
        ua.setChannel("channel");
        Mockito.when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(ua);
        // Mock userApplyService
        Mockito.when(userApplyService.checkUserApplyAssetAccountExpired(ua)).thenReturn(true);
        Mockito.when(userApplyService.checkUserApplyDenied(ua)).thenReturn(false);
        // Mock creditApplyRequestService
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        // Mock configsUtil
        JSONObject channelParam = new JSONObject();
        channelParam.put("asyncSumbitApplyMaxIsDone", "true");
        Mockito.when(configsUtil.getChannelParam(channel)).thenReturn(channelParam);

        Mockito.when(userApplyLogMapper.upualogStatusAndMsgAndApplyInfoByChannelAndUidAndLawid(uid, channel,
                SubmitStatusEnum.SUBMIT_FAIL.name(), "超过最大重试次数", lawId, JSONObject.toJSONString(creditApplyRequest))).thenReturn(1);
        Mockito.doNothing().when(channelcoreProductImpl).sendRouterEventExceedMsg(Mockito.anyString(), Mockito.anyString(),Mockito.any());

        // Execute the method to be tested
        PipelineProcessResponse result = applyAsyncSubmitPipeline.pipelineProcess(request);

    }
}