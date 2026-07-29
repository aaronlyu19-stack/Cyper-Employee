package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckMultiOverdueServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckMultiOverdueService service;

    @Test
    public void testCheckRepay(){
        String bank = "bank";
        List<String> checkItems = new ArrayList<>();
        checkItems.add(RepayCheckEnum.NOT_MULTI_OVERDUE.toString());

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> plans = new ArrayList<>();
        RepayReq repayReq=new RepayReq();
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.OVERDUE.toString(),1);

        //执行情况1
        service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        Assert.assertEquals(2, resultMap.size());
        Assert.assertEquals(true,resultMap.containsKey("NOT_MULTI_OVERDUE"));

        RepayReq.StagePlanBo planBoA = new RepayReq.StagePlanBo();
        planBoA.setStageOrderNo("test");
        plans.add(planBoA);
        RepayReq.StagePlanBo planBoB = new RepayReq.StagePlanBo();
        planBoB.setStageOrderNo("test1");
        plans.add(planBoB);

        //执行情况2
        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        } catch (Exception e) {
            Assert.assertEquals("订单已逾期，不允许结清", e.getMessage());
        }
    }
}