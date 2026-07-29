package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckDueSettleCommonServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckDueSettleCommonService service;

    @Test
    public void testCheckRepay(){
        String bank = "bank";
        List<String> checkItem = null;
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setStageOrderNo("test");
        stagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> plans = new ArrayList<>();
        plans.add(new RepayReq.StagePlanBo());
        plans.add(new RepayReq.StagePlanBo());
        Map<String, Integer> resultMap = new HashMap<>();
        RepayReq repayReq=new RepayReq();
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(stagePlans);
        when(stagePlanService.isDueRepay(anyList())).thenReturn(true);

        try {
            service.checkRepay(bank,checkItem,stagePlans,plans,resultMap,repayReq);
        }catch (Exception e) {
        }

        plans.remove(0);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(stagePlans);
        service.checkRepay(bank,checkItem,stagePlans,plans,resultMap,repayReq);
        Mockito.verify(stagePlanService,times(2)).getStagePlanByStageOrderNo(stagePlan.getStageOrderNo());
    }
}