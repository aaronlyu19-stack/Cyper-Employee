package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class FetchLocalRepayPlanHandlerTest extends BaseMockTest {

    @InjectMocks
    FetchLocalRepayPlanHandler service;

    @Test
    public void queryAssetRepayPlan() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH1111");
        ClearingQueryAssetPlanContext context = ClearingQueryAssetPlanContext.builder().stagePlanList(null).build();
        context.setStageOrder(stageOrder);
        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        service.queryAssetRepayPlan(context);
    }
}