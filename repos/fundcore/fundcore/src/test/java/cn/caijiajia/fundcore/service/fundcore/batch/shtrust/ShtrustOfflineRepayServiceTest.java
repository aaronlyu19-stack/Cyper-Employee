package cn.caijiajia.fundcore.service.fundcore.batch.shtrust;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.message.shtrust.ShtrustRepaySuccessService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ShtrustOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    ShtrustOfflineRepayService service;
    @Mock
    private ShtrustRepaySuccessService shtrustRepaySuccessService;

    @Test
    public void newPipelineTask() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        Map<String, List<String>> loanMap = new HashMap<>();
        loanMap.put("HAMI11", new ArrayList<>());
        when(configs.getLoanEndByAssetId()).thenReturn(loanMap);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH11111");
        stagePlan.setStageNo(1);
        doNothing().when(shtrustRepaySuccessService).doAfterStagePlanPayOff(any());

        service.newPipelineTask(stagePlan);
    }
}