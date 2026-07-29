package cn.caijiajia.fundcore.service.fundcore.batch.xmgj;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

public class XmgjbankOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private XmgjbankOfflineRepayService service;
    @Mock
    private XmgjbankRepaySuccessService xmgjbankRepaySuccessService;


    @Test
    public void newPipelineTask() {{

        Mockito.doReturn(new StageOrder()).when(stageOrderService).getStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.doNothing().when(xmgjbankRepaySuccessService).doAfterStagePlanPayOff(Mockito.any(RepaySuccessInfo.class));
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("12");
        service.newPipelineTask(stagePlan);
        Mockito.verify(xmgjbankRepaySuccessService,Mockito.times(1)).doAfterStagePlanPayOff(Mockito.any(RepaySuccessInfo.class));
        Mockito.verify(stageOrderService,Mockito.times(1)).getStageOrderByStageOrderNo(Mockito.anyString());
    }
    }
}