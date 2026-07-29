package cn.caijiajia.fundcore.service.fundcore.batch.xianbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xianbank.XianBankRepaySuccessMqService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XianbankOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    XianbankOfflineRepayService service;
    @Mock
    XianBankRepaySuccessMqService xianBankRepaySuccessMqService;
    @Test
    public void newPipelineTask() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(new StageOrder());
        doNothing().when(xianBankRepaySuccessMqService).doAfterStagePlanPayOff(any());
        service.newPipelineTask(stagePlan);
    }
}