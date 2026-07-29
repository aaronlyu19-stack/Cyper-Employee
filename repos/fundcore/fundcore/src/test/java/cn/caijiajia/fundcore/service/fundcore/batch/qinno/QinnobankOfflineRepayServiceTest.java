package cn.caijiajia.fundcore.service.fundcore.batch.qinno;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xishbank.XishbankRepaySuccessService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class QinnobankOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    QinnobankOfflineRepayService service;
    @Mock
    private XishbankRepaySuccessService xishbankRepaySuccessService;

    @Test
    public void newPipelineTask() {
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(xishbankRepaySuccessService).doAfterStagePlanPayOff(any());
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH11111");
        service.newPipelineTask(stagePlan);
    }
}