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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

public class CheckOverdueCommonRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckOverdueCommonRepayService service;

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

        Map<String, Integer> resultMap = new HashMap<>();
        RepayReq repayReq=new RepayReq();
        when(stagePlanService.isOverdue(stagePlan)).thenReturn(true);

        service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);

        Assert.assertEquals(1,resultMap.size());
        Assert.assertEquals(true,resultMap.containsKey(RepayCheckEnum.OVERDUE.toString()));

    }

    @Test
    public void testPriorityOrder(){
        int i = service.priorityOrder();
        Assert.assertEquals(0,i);
    }
}