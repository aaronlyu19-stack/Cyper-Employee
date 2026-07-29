package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckMultiOrderCommonServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckMultiOrderCommonService service;

    @Test
    public void testCheckRepay(){
        String bank = "bank";
        List<String> checkItems = new ArrayList<>();
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> plans = new ArrayList<>();
        RepayReq.StagePlanBo planBoA = new RepayReq.StagePlanBo();
        planBoA.setStageOrderNo("test");
        plans.add(planBoA);
        RepayReq.StagePlanBo planBoB = new RepayReq.StagePlanBo();
        planBoB.setStageOrderNo("test1");
        plans.add(planBoB);
        Map<String, Integer> resultMap = new HashMap<>();
        RepayReq repayReq=new RepayReq();
        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        } catch (Exception e) {
            Assert.assertEquals("不支持多笔订单同时还款", e.getMessage());
        }


    }


    @Test
    public void testPriorityOrder(){
        int i = service.priorityOrder();
        Assert.assertEquals(0,i);
    }
}