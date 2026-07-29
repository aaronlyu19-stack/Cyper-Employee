package cn.caijiajia.fundcore.service.fundcore.batch.hrbbcf;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.message.hrbbcf.HrbbcfRepaySuccessMqService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class HrbbcfSyncRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private HrbbcfSyncRepayService hrbbcfSyncRepayService;
    @Mock
    private HrbbcfRepaySuccessMqService hrbbcfRepaySuccessMqService;

    @Test
    public void handleTaskByOrderNo() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setHbStatus(StageOrderStatus.PAY_OFF.name());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        when(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(any())).thenReturn(new RepaySuccessInfo());
        doNothing().when(hrbbcfRepaySuccessMqService).createAndRunRepayBizFlowTask(any(), isNull(), anyList(), anyMap(), anyString());

        hrbbcfSyncRepayService.handleTaskByOrderNo("CH111");

    }

    @Test
    public void handleTaskByOrderNo2() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        when(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(any())).thenReturn(new RepaySuccessInfo());
        doNothing().when(hrbbcfRepaySuccessMqService).createAndRunRepayBizFlowTask(any(), isNull(), anyList(), anyMap(), anyString());

        hrbbcfSyncRepayService.handleTaskByOrderNo("CH111");

    }

    @Test
    public void getCount() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        hrbbcfSyncRepayService.getCount(new Date());
    }

    @Test
    public void handle() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        when(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(any())).thenReturn(new RepaySuccessInfo());

        hrbbcfSyncRepayService.handle(new Date(), 1, 10);
    }

    @Test
    public void createAndRunRepayBizFlowTask() {
    }
}