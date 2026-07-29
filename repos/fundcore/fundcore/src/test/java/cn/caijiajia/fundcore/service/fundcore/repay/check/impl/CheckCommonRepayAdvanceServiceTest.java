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

import static org.mockito.Mockito.when;

public class CheckCommonRepayAdvanceServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckCommonRepayAdvanceService service;

    @Test
    public void testCheckRepay(){
        //准备测试数据
        String bank = "test";
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlans.add(stagePlan);

        List<String> checkItem = new ArrayList<>();
        checkItem.add("LAST_STAGE_REPAY_ADVANCE");

        Map<String,Integer> resultMap = new HashMap<>();
        RepayReq repayReq=new RepayReq();
        when(stagePlanService.isRepayAdvance(stagePlan,bank)).thenReturn(true);
        service.checkRepay(bank,checkItem,stagePlans,new ArrayList<>(),resultMap,repayReq);

        Assert.assertEquals(1, resultMap.size());
        Assert.assertEquals(true,resultMap.containsKey("SETTLE_ADVANCE"));
        resultMap.remove("SETTLE_ADVANCE");

        checkItem.remove(0);
        try {
            service.checkRepay(bank,checkItem,stagePlans,new ArrayList<>(),resultMap,repayReq);
        } catch (Exception e) {
            Assert.assertEquals("不支持提前还款", e.getMessage());
        }

        checkItem.add("REPAY_ADVANCE");
        service.checkRepay(bank,checkItem,stagePlans,new ArrayList<>(),resultMap,repayReq);
        Assert.assertEquals(1, resultMap.size());
        Assert.assertEquals(true,resultMap.containsKey("REPAY_ADVANCE"));

    }


    @Test
    public void testIslastStage(){
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlans.add(stagePlan);
        Assert.assertEquals(true,service.islastStage(stagePlans));

        stagePlan.setTotalStage(4);
        Assert.assertEquals(false,service.islastStage(stagePlans));

        StagePlan stagePlanB = new StagePlan();
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlans.add(stagePlanB);
        Assert.assertEquals(false,service.islastStage(stagePlans));
    }

}