package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingReExchangeContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingReExchangeHandlerTest extends BaseMockTest {

    @InjectMocks
    ClearingReExchangeHandler service;
    @Mock
    private RepayPlanService repayPlanService;
    @Mock
    private RepayPlanSnapshotService repayPlanSnapshotService;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Test
    public void handle() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);
        ClearingReExchangeContext context = new ClearingReExchangeContext();
        context.setStageOrderNoList(Arrays.asList("CH1111"));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayPlanItemBo.setVersion(1);
        when(repayPlanService.listRepayPlan(anyLong())).thenReturn(Arrays.asList(repayPlanItemBo));

        doNothing().when(repayPlanService).updateRepayPlan(anyList());
        doNothing().when(repayPlanSnapshotService).recordSnapshot(anyList(),anyMap(),any());
        service.handle(context);
    }
}