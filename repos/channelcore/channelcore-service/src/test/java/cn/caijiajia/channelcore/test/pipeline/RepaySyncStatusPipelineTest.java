package cn.caijiajia.channelcore.test.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.processor.pipeline.RepaySyncStatusPipeline;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @author xun.wang
 * @description RepaySyncStatusPipelineTest
 * @date 2020/11/12 3:30 下午
 */
@Ignore
public class RepaySyncStatusPipelineTest extends PowerMockBaseTest {


    @InjectMocks
    private RepaySyncStatusPipeline repaySyncStatusPipeline;
    @Mock
    private RepayengineFeignClient repayFeignClient;
    @Mock
    private TerminalProcessService terminalProcessService;
    @Mock
    private IRepayBasicService iRepayBasicService;
    @Mock
    private ChannelcoreProductImpl channelcoreProduct;

    @Test
    public void pipelineProcess() throws Exception {
        PipelineProcessRequest processRequest = PipelineProcessRequest.builder().build();
        processRequest.setFacts("{\"innerSerial\":\"123344\"}");
        when(iRepayBasicService, "queryByInnerSerial", any()).thenReturn(new RepayOrder());
        RepayApplyResultResp tradeResultResp = JSONObject.parseObject("{\"uid\":\"28b40dec-f00b-4e8f-a579-8e175b009f0e\",\"bizSerial\":\"5fdaf81b-8ec1-4589-b636-72b0327885ad\",\"repayApplyNo\":\"ab73b3fd-c577-4527-a7c2-0460ba0f1c35\",\"lockSerial\":\"ab73b3fd-c577-4527-a7c2-0460ba0f1c35\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"repayTag\":\"\",\"repayAmount\":10046,\"successAmount\":0,\"failureAmount\":0,\"status\":\"PROCESSING\",\"repayApplySplit\":false,\"requestSource\":\"TCJR\",\"stageOrderNoList\":[\"AS202109211074153\"],\"stagePlanNoList\":[\"AS2021092110741531203\"],\"stagePlanItemList\":[{\"stagePlanNo\":\"AS2021092110741531203\",\"stageOrderNo\":\"AS202109211074153\",\"amount\":10046}],\"repayDetailList\":[{\"orderNo\":null,\"stagePlanNo\":\"-\",\"billNo\":null,\"repayChannel\":\"PAYMENT\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"deductStatus\":\"DEDUCTING\",\"deductDesc\":\"扣款中\",\"repayAmount\":null,\"principle\":null,\"fee\":null,\"lateFee\":null,\"interest\":null,\"warrantyFee\":null,\"earlySettleFee\":null}],\"message\":null,\"extInfoMap\":{\"authCode\":\"22012113552140654232211\",\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"assetType\":\"heavyAsset\"},\"createAt\":1642744522000,\"updateAt\":1642744522000}", RepayApplyResultResp.class);
        tradeResultResp.setStatus(RepayStatus.FAILURE);
        when(repayFeignClient, "queryApplyResult", any()).thenReturn(tradeResultResp);
        repaySyncStatusPipeline.pipelineProcess(processRequest);

        tradeResultResp.setStatus(RepayStatus.SUCCESS);
        when(repayFeignClient, "queryApplyResult", any()).thenReturn(tradeResultResp);
        repaySyncStatusPipeline.pipelineProcess(processRequest);
    }
}
