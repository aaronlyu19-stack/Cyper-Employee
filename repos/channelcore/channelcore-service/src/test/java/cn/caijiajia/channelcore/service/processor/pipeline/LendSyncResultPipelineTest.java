package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 16:52
 */
public class LendSyncResultPipelineTest {

    @Mock
    private LendFeignClient lendFeignClient;
    @Mock
    private ChannelcoreProductImpl channelcoreProduct;
    @Mock
    private TerminalProcessService terminalProcessService;
    @InjectMocks
    private LendSyncResultPipeline lendSyncResultPipeline;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void pipelineProcess() {
        PipelineProcessRequest processRequest = PipelineProcessRequest.builder().build();
        processRequest.setFacts("{\"innerSerial\":\"123456\"}");
        processRequest.setContextParam("contextParam");

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setInnerSerial("123456");
        lendOrderExt.setOrderNo("orderNo");
        lendOrderExt.setSerial("serial");
        lendOrderExt.setChannel("channel");
        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.anyString())).thenReturn(lendOrderExt);

        GetLendResultV2Resp getLendResultV2Resp = GetLendResultV2Resp.builder().build();
        getLendResultV2Resp.setLendStatus("lent");

        Mockito.when(lendFeignClient.getLendResultV2(Mockito.anyMap())).thenReturn(getLendResultV2Resp);

        // Act
        PipelineProcessResponse result = lendSyncResultPipeline.pipelineProcess(processRequest);


    }
}