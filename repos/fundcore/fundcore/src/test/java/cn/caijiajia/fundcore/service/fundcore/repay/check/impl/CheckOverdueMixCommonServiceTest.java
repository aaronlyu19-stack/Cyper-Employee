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

public class CheckOverdueMixCommonServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckOverdueMixCommonService service;

    @Test
    public void testCheckRepay(){
        //准备测试数据
        String bank = "bank";
        List<String> checkItems = new ArrayList<>();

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
        resultMap.put(RepayCheckEnum.IS_MARGINED.toString(),-1);
        RepayReq repayReq=new RepayReq();
        when(stagePlanService.isOverdue(stagePlan)).thenReturn(true);
        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        }catch (Exception e){
            Assert.assertEquals("代偿分期未先还款",e.getMessage());
        }

        checkItems.add(RepayCheckEnum.OVERDUE_MIX.toString());
        service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        Assert.assertEquals(2,resultMap.size());
        Assert.assertEquals(true,resultMap.containsKey(RepayCheckEnum.OVERDUE_MIX.toString()));

        plans.remove(0);
        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        }catch (Exception e){
            Assert.assertEquals("请先把宽限期内的订单分期还清",e.getMessage());
        }
    }
}