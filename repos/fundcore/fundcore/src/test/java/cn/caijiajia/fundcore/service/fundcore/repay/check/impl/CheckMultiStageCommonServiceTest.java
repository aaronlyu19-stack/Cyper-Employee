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

public class CheckMultiStageCommonServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckMultiStageCommonService service;

    @Test
    public void testCheckRepay(){
        String bank = "bank";
        List<String> checkItems = new ArrayList<>();

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlans.add(stagePlan);

        StagePlan stagePlanB = new StagePlan();
        stagePlanB.setStageNo(2);
        stagePlanB.setTotalStage(2);
        stagePlans.add(stagePlanB);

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
        }catch (Exception e){
            Assert.assertEquals("当前不支持多期还款",e.getMessage());
            Assert.assertEquals(0,resultMap.size());
        }

        checkItems.add(RepayCheckEnum.MULTI_STAGE.toString());
        service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,repayReq);
        Assert.assertEquals(1,resultMap.size());
        Assert.assertEquals(true,resultMap.containsKey(RepayCheckEnum.MULTI_STAGE.toString()));

    }
}