package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

public class CheckNoSkipPlanServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckNoSkipPlanService service;

    @Test
    public void testCheckRepay(){
        //准备测试数据
        String bank = "bank";
        List<String> checkItems = new ArrayList<>();
        checkItems.add(RepayCheckEnum.NO_SKIP_PLAN.toString());

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("orderNo");
        stagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> plans = new ArrayList<>();
        RepayReq.StagePlanBo planBoA = new RepayReq.StagePlanBo();
        planBoA.setStage(2);
        plans.add(planBoA);
        RepayReq.StagePlanBo planBoB = new RepayReq.StagePlanBo();
        planBoB.setStage(3);
        plans.add(planBoB);

        Map<String, Integer> resultMap = new HashMap<>();
        RepayReq repayReq=new RepayReq();
//        when(stagePlanService.isStagePlanFundPayOff(stagePlan.getStageOrderNo(),new ArrayList<Integer>())).thenReturn(false);

        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        }catch (Exception e){
            Assert.assertEquals("资方不允许跳期还款",e.getMessage());
        }
        Mockito.verify(stagePlanService,Mockito.times(0)).settleAdvance(stagePlans,bank);

        checkItems.remove(0);
        checkItems.add(RepayCheckEnum.NO_SKIP_PLAN_WHEN_ADVANCE.toString());

        when(stagePlanService.settleAdvance(stagePlans)).thenReturn(true);

        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        }catch (Exception e){
            Assert.assertEquals("资方不允许跳期还款",e.getMessage());
        }
    }
}