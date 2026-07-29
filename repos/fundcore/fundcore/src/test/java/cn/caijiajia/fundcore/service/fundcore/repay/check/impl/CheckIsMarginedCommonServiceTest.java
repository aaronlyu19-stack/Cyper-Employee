package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckIsMarginedCommonServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckIsMarginedCommonService service;

    @Test
    public void testCheckRepay(){
        String bank = "bank";
        List<String> checkItems = new ArrayList<>();
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setIsMargin(false);
        stagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> plans = new ArrayList<>();
        plans.add(new RepayReq.StagePlanBo());
        plans.add(new RepayReq.StagePlanBo());
        Map<String, Integer> resultMap = new HashMap<>();
        RepayReq repayReq=new RepayReq();
        service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);

        Assert.assertEquals(0,resultMap.size());

        stagePlan.setIsMargin(true);
        service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        Assert.assertEquals(1,resultMap.size());
    }


    @Test
    public void testPriorityOrder(){
        int i = service.priorityOrder();
        Assert.assertEquals(0,i);
    }
}