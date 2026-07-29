package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 16:43
 */
public class LendSyncAuditStatusPipelineTest {

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private LendFeignClient lendFeignClient;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Mock
    private ChannelcoreProductImpl channelcoreProduct;

    @InjectMocks
    private LendSyncAuditStatusPipeline pipeline;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void pipelineProcess() {
        // Arrange
        String innerSerial = "testInnerSerial";
        String orderNo = "testOrderNo";
        String bizSerial = "testBizSerial";
        String realLendStatus = "audited";
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setInnerSerial(innerSerial);
        lendOrderExt.setOrderNo(orderNo);
        lendOrderExt.setChannel("testChannel");
        lendOrderExt.setSerial("testSerial");

        PipelineProcessRequest processReq = PipelineProcessRequest.builder().build();
        processReq.setFacts("{\"innerSerial\":\"" + innerSerial + "\"}");

        GetLendResultResp getLendResultResp = new GetLendResultResp();
        getLendResultResp.setRealLendStatus(realLendStatus);

        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(innerSerial)).thenReturn(lendOrderExt);
        Mockito.when(lendFeignClient.getLendResult(Mockito.anyMap())).thenReturn(getLendResultResp);

        // Act
        PipelineProcessResponse result = pipeline.pipelineProcess(processReq);

    }
}