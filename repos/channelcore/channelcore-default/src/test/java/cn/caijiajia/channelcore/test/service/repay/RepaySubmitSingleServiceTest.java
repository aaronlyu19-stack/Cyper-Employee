package cn.caijiajia.channelcore.test.service.repay;

import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.repay.RepaySubmitReq;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepaySubmitSingleServiceImpl;
import cn.caijiajia.channelcore.service.processor.pipeline.RepaySyncStatusPipeline;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class RepaySubmitSingleServiceTest extends PowerMockBaseTest {
@InjectMocks
private RepaySubmitSingleServiceImpl repaySubmitSingleServiceImpl;

    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private RepayengineFeignClient repayengineFeignClient;
    @Mock
    private ICardBasicService iCardBasicService;
    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Mock
    private RepaySyncStatusPipeline repaySyncStatusPipeline;
    @Mock
    private IRepayBasicService iRepayBasicService;
    @Test
    public void repayMode() throws Exception {
    repaySubmitSingleServiceImpl.repayMode();
    }
    @Test
    public void repaySubmit() throws Exception {
    repaySubmitSingleServiceImpl.repaySubmit(new RepaySubmitReq());
    }
}

