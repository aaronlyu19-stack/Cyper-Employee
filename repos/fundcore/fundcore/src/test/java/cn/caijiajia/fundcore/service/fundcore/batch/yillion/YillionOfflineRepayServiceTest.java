package cn.caijiajia.fundcore.service.fundcore.batch.yillion;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class YillionOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    YillionOfflineRepayService service;
    @Mock
    private BizFlowFactory bizFlowFactory;


    @Test
    public void newPipelineTask() {

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalAmount(100);
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);
        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),anyMap(),anyString());

        service.newPipelineTask(stagePlan);
    }
}