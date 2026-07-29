package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.impl.UserApplyServiceImpl;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 15:36
 */
public class CreditApplyAsyncProcessTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private UserApplyServiceImpl userApplyService;

    @Mock
    private UserApplyLog userApplyLog;

    @Mock
    private DistributedPipelineServiceImpl distributedPipelineService;

    @Mock
    private Configs configs;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @InjectMocks
    private CreditApplyAsyncProcess creditApplyAsyncProcess;

    @Mock
    private UserApplyLogLocalService userApplyLogLocalService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void doProcessing() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        // Mocking facts
        Map<String, Object> facts = new HashMap<>();
        facts.put("channel", "testChannel");
        facts.put("lawId", "testLawId");
        facts.put("uid", "testUid");
        facts.put("diversionFlag", false);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setApplyNo("testApplyNo");
        applyRequest.setExtendData(new HashMap<>());
        applyRequest.setChannelParams(new JSONObject());

        BizContext bizContext = BizContext.builder().creditApplyRequest(applyRequest).build();

        // Mocking config
        List<String> whiteList = Arrays.asList("testChannel1", "testChannel2");
        Mockito.when(configs.getApiAssetLightWhiteList()).thenReturn(whiteList);

        UserInfo userInfo = new UserInfo();
        // Mocking uid and user
        Mockito.when(userInfoWrapMapper.queryByUidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(userInfo);

        // Mocking uaSerial
        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        // Mocking uaUid
        UserApply uaUid = new UserApply();
        uaUid.setUid("testUid");
        uaUid.setChannel("testChannel");
        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(uaUid);

        // Mocking uaLog
        UserApplyLog uaLog = new UserApplyLog();
        uaLog.setUid("testUid");
        uaLog.setChannel("testChannel");
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(), Mockito.anyString())).thenReturn(uaLog);

        // Mocking applyResp
        ApplyResp applyResp = new ApplyResp();
        Mockito.when(userApplyService.checkUserApplyAssetAccountExpired(uaUid)).thenReturn(false);
        Mockito.when(userApplyService.checkUserApplyDenied(uaUid)).thenReturn(true);

        // Mocking pipelineFacts
        JSONObject pipelineFacts = new JSONObject();
        pipelineFacts.put("channel", "testChannel");
        pipelineFacts.put("uid", "testUid");
        pipelineFacts.put("lawId", "testLawId");
        pipelineFacts.put("applyNo", "testApplyNo");

        // Mocking distributedPipelineService
        Mockito.doNothing().when(distributedPipelineService).pushPipeline(Mockito.anyString(), Mockito.anyString(),
                Mockito.any(), Mockito.any(), Mockito.any());

        // Mocking bus_user_apply_log
        UserApplyLog busUserApplyLog = new UserApplyLog();
        busUserApplyLog.setUid("testUid");
        busUserApplyLog.setChannel("testChannel");
        busUserApplyLog.setStatus(SubmitStatusEnum.SUBMIT_SUCCESS.name());
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(), Mockito.anyString())).thenReturn(busUserApplyLog);

        // Mocking insertApplyCreditLog
        Mockito.doNothing().when(userApplyLogLocalService).insertApplyCreditLog(Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any());

        creditApplyAsyncProcess.doProcessing(processContext, bizContext);



    }
}