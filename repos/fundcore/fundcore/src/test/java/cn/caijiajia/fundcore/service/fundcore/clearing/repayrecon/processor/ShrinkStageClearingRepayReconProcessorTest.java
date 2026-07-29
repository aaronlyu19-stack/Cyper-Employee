package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.AbstractClearingRepayHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class ShrinkStageClearingRepayReconProcessorTest extends BaseMockTest {

    @InjectMocks
    ShrinkStageClearingRepayReconProcessor service;
    @Mock
    protected ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Test

    public void ifParseCondition() {
        RepayReconInfo repayReconInfo = new RepayReconInfo();
        repayReconInfo.setActualLabel(null);
        repayReconInfo.setStage("1");
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        itemBo.setStageNo(1);
        itemBo.setDuePrincipal(100);
        service.ifParseCondition(repayReconInfo, ClearingRepayReconOperationContext.builder().repayPlanItemBoList(Arrays.asList(itemBo)).build());
    }

    @Test
    public void process() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        StagePlan stagePlan2 = new StagePlan();
        stagePlan2.setStageNo(3);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan,stagePlan1,stagePlan2));
        RepayReconInfo repayReconInfo = new RepayReconInfo();
        repayReconInfo.setActualLabel(null);
        repayReconInfo.setStage("1");
        repayReconInfo.setTransStatus(TransResultStatus.SUCCESS);
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        itemBo.setStageNo(1);
        itemBo.setDuePrincipal(100);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setTotalStage(3);
        stageOrder.setStageOrderNo("CH111");
        ClearingRepayReconOperationContext context = ClearingRepayReconOperationContext.builder()
                .stageOrder(stageOrder)
                .repayPlanItemBoList(Arrays.asList(itemBo))
                .build();
        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });
        service.process(repayReconInfo, context);
    }
}