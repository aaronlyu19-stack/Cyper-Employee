package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.StagePlanStatusHelper;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;

import static org.mockito.Mockito.mock;

public class HrbbcfRepayChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private HrbbcfRepayChannelCustom custom;

    @Mock
    private StagePlanService stagePlanService;

    @Test
    public void testGetRepayChannel() {
        //准备数据
        List<RepayReq.StagePlanBo> plans = Lists.newArrayList();
        RepayReq.StagePlanBo bo1 = RepayReq.StagePlanBo.builder().stage(1).stageOrderNo("orderNo01").build();
        RepayReq.StagePlanBo bo2 = RepayReq.StagePlanBo.builder().stage(2).stageOrderNo("orderNo01").build();
        plans.add(bo1);
        plans.add(bo2);

        List<StagePlan> stagePlans = Lists.newArrayList();
        StagePlan plan01 = new StagePlan();
        plan01.setStageNo(1);
        stagePlans.add(plan01);
        StagePlan plan02 = new StagePlan();
        plan02.setStageNo(2);
        stagePlans.add(plan02);

        PreRepayReq preRepayReq = mock(PreRepayReq.class);
        StagePlanStatusHelper helper = mock(StagePlanStatusHelper.class);
//        when(preRepayReq.getStagePlans()).thenReturn(plans);
//        when(helper.valueOf(any())).thenReturn(helper);
//        when(helper.fundUnPaid()).thenReturn(true);
//        when(helper.hbUnPaid()).thenReturn(true);

//        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(stagePlans);

    }


    @Test
    public void testGetBank() {
    }
}