package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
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
 * @date 2023/12/6 15:49
 */
public class CreditApplyPipelineProcessTest {

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private UserApplyLogLocalService userApplyLogLocalService;

    @Mock
    private DistributedPipelineServiceImpl distributedPipelineService;

    @InjectMocks
    private CreditApplyPipelineProcess creditApplyPipelineProcess;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void doProcessing() {
        // Arrange
        Map<String, Object> facts = new HashMap<>();
        facts.put("channel", "testChannel");
        facts.put("lawId", "testLawId");
        facts.put("uid", "testUid");

        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setApplyNo("testApplyNo");

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();


        Mockito.when(userInfoWrapMapper.queryByUidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(new UserInfo());
        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.doNothing().when(userApplyLogLocalService).insertApplyCreditLog(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any());

        BizContext request = BizContext.builder().creditApplyRequest(applyRequest).build();
        // Act
        creditApplyPipelineProcess.doProcessing(processContext, request);


    }
}