package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingLendTransContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingLendSuccessHandlerTest extends BaseMockTest {

    @InjectMocks
    private ClearingLendSuccessHandler lendSuccessHandler;
    @Mock
    protected RepayPlanService repayPlanService;
    @Mock
    private ClearingSyncPlanService syncPlanService;
    @Mock
    protected Configs configs;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;


    @Test
    public void testUnSupportBank() {
        ClearingLendTransContext lendTransContext = new ClearingLendTransContext();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        List<StagePlan> stagePlans = new ArrayList<>();
        LendForm lendForm = new LendForm();
        lendForm.setBank(BankEnum.AIBANK.name());
        lendTransContext.setAssetPlans(assetPlans);
        lendTransContext.setStagePlans(stagePlans);
        when(clearingCheckHelper.supportBank(any())).thenReturn(false);

        lendSuccessHandler.handle(lendTransContext);
    }

    @Test
    public void testSuccessHandle() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);

        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        assetPlans.add(repayPlan);

        ClearingLendTransContext lendTransContext = new ClearingLendTransContext();
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setOrderId(1000);
        stagePlan.setRepayDate(new Date());
        stagePlans.add(stagePlan);
        LendForm lendForm = new LendForm();
        lendForm.setBank(BankEnum.FENQILEFUND.name());
        lendTransContext.setAssetPlans(assetPlans);
        lendTransContext.setStagePlans(stagePlans);
        lendTransContext.setStageOrderNo("CH111");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        when(repayPlanService.listRepayPlan(any())).thenReturn(null);

        when(repayPlanService.clearRepayPlan(anyLong())).thenReturn(1);

        doNothing().when(syncPlanService).syncPlan(any());

        lendSuccessHandler.handle(lendTransContext);
    }
}