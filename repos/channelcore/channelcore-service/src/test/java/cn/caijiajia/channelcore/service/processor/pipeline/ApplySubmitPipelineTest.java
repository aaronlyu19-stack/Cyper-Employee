package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.service.common.credit.ApplySubmitService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 16:23
 */
public class ApplySubmitPipelineTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private ApplySubmitService applySubmitService;

    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @InjectMocks
    private ApplySubmitPipeline applySubmitPipeline;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void pipelineProcess() {
        // Arrange
        String channel = "channel";
        String lawId = "lawId";
        String uid = "uid";
        String facts = "{\"channel\":\"channel\",\"lawId\":\"lawId\",\"uid\":\"uid\",\"creditApplyRequest\":{\"applyNo\":\"123456\"}}";
        PipelineProcessRequest request = PipelineProcessRequest.builder().build();
        request.setFacts(facts);
        request.setHandledTimes(1);
        request.setMaxTimes(2);
        JSONObject applyRequest = JSONObject.parseObject(facts).getJSONObject("creditApplyRequest");
        UserApply userApply = new UserApply();
        Mockito.when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);

        // Act
        PipelineProcessResponse response = applySubmitPipeline.pipelineProcess(request);

    }
}