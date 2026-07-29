package cn.caijiajia.channelcore.test.service.repay;

import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayTrialPayOffServiceImpl;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class RepayTrialPayOffServiceTest extends PowerMockBaseTest {
@InjectMocks
private RepayTrialPayOffServiceImpl repayTrialPayOffServiceImpl;

    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private RepayengineFeignClient repayengineFeignClient;
    @Test
    public void repayTrial() throws Exception {
        OrderInfoResp orderInfoResp =new OrderInfoResp();
        OrderPlanResp planResp=new OrderPlanResp();
        planResp.setLendStatus("LENDING");
        planResp.setExceedStatus("M0");
        planResp.setStageNo(3);
        planResp.setLeftAmount(10000);
        orderInfoResp.setPlans(Lists.newArrayList(planResp));
        when(iRepayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);


        RepayTrialResp repayTrialResp =new RepayTrialResp();
        repayTrialResp.setRepayAmount(10000);
        RepayTrialResp.StageRepayTrial stageRepayTrial=new RepayTrialResp.StageRepayTrial();
        repayTrialResp.setPlanRepayTrialList(Lists.newArrayList(stageRepayTrial));
        when(repayengineFeignClient,"repayTrial",any()).thenReturn(repayTrialResp);

        RepayApplySubmitResp repayApplySubmitResp = new RepayApplySubmitResp();
        repayApplySubmitResp.setStatus(RepayStatus.PROCESSING);

        when(repayengineFeignClient, "repayApply", any()).thenReturn(repayApplySubmitResp);

        RepayTrialReq trialReq=new RepayTrialReq();
        trialReq.setStages(Lists.newArrayList(3));

        repayTrialPayOffServiceImpl.repayTrial(trialReq);
    }
    @Test
    public void repayMode() throws Exception {
        repayTrialPayOffServiceImpl.repayMode();
    }
}

