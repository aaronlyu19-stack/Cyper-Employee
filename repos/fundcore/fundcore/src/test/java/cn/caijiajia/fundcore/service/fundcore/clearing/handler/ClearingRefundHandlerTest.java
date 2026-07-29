package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingReExchangeContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRefundContext;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRefundHandlerTest extends BaseMockTest {

    @InjectMocks
    ClearingRefundHandler service;
    @Mock
    private RepayPlanService repayPlanService;
    @Mock
    private RepayPlanSnapshotService repayPlanSnapshotService;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;

    @Test
    public void handle() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);
        ClearingRefundContext context = new ClearingRefundContext();
        context.setStageOrderNo("CH1111");
        context.setBank("SRCBANK");
        context.setServiceFee(1);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayPlanItemBo.setVersion(1);
        repayPlanItemBo.setDuePrincipal(1);
        repayPlanItemBo.setDueInterest(1);
        repayPlanItemBo.setDueFee(1);
        repayPlanItemBo.setOrigDuePrincipal(1);
        repayPlanItemBo.setStageNo(1);
        RepayPlanItemBo repayPlanItemBo1 = new RepayPlanItemBo();
        repayPlanItemBo1.setVersion(1);
        repayPlanItemBo1.setDuePrincipal(1);
        repayPlanItemBo1.setDueInterest(1);
        repayPlanItemBo1.setDueFee(1);
        repayPlanItemBo1.setOrigDuePrincipal(1);
        repayPlanItemBo1.setStageNo(2);
        when(repayPlanService.listRepayPlan(anyLong())).thenReturn(Arrays.asList(repayPlanItemBo,repayPlanItemBo1));

        doNothing().when(repayPlanService).updateRepayPlan(anyList());
        doNothing().when(repayPlanSnapshotService).recordSnapshot(anyList(),anyMap(),any());
        service.handle(context);
    }
}