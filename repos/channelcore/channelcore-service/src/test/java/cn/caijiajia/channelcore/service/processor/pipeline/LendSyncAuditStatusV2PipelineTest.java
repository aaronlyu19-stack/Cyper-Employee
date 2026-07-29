package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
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
 * @date 2023/12/6 16:47
 */
public class LendSyncAuditStatusV2PipelineTest {

    @InjectMocks
    private LendSyncAuditStatusV2Pipeline lendSyncAuditStatusV2Pipeline;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private LendFeignClient lendFeignClient;

    @Mock
    private ChannelcoreProductImpl channelcoreProduct;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void pipelineProcess() {
        PipelineProcessRequest processRequest = PipelineProcessRequest.builder().build();
        processRequest.setFacts("{\"innerSerial\":\"123456\"}");
        processRequest.setContextParam("contextParam");

        LendParams lendParams = new LendParams();
        lendParams.setInnerSerial("123456");
        lendParams.setChannel("channel");
        lendParams.setBizSerial("bizSerial");

        GetLendResultResp getLendResultResp = new GetLendResultResp();
        getLendResultResp.setRealLendStatus("lent");

        Mockito.when(lendFeignClient.getLendResult(Mockito.anyMap())).thenReturn(getLendResultResp);

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setInnerSerial("123456");
        lendOrderExt.setOrderNo("orderNo");
        lendOrderExt.setSerial("serial");
        lendOrderExt.setChannel("channel");
        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.anyString())).thenReturn(lendOrderExt);
        Mockito.when(lendOrderWrapMapper.updateAuditStatusByOrderNo(Mockito.anyString(), Mockito.anyString())).thenReturn(1);

        PipelineProcessResponse response = lendSyncAuditStatusV2Pipeline.pipelineProcess(processRequest);

    }
}