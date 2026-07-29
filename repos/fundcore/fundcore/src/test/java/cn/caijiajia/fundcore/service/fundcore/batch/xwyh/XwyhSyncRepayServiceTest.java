package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xwyh.XwyhRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XwyhSyncRepayServiceTest extends BaseMockTest {

    @InjectMocks
    XwyhSyncRepayService service;
    @Mock
    private RepairOrderService repairOrderService;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private ValidationLogService validationLogService;
    @Mock
    private XwyhRepaySuccessService xwyhRepaySuccessService;


    @Test
    public void execute() {
        when(stagePlanService.countSyncFundPlan(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -1));
        when(stagePlanService.getSyncFundPlanByLimit(any(), anyInt(), anyInt())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setUid("11111");
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        Map<String, String> map = new HashMap<>();
        map.put(BankEnum.XWYH.name(), "bs_key");
        when(configs.getOfflineRepayBizkey()).thenReturn(map);

        ValidationLog validationLog = new ValidationLog();
        when(validationLogService.getValidationLog(anyString(), any())).thenReturn(validationLog);
        when(repairOrderService.getOriginOrderNo(anyString())).thenReturn("CH1111");
        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),anyMap(),any());

        when(stageOrderService.getOrdersByHbAndFundStatus(anyString(), anyString())).thenReturn(Arrays.asList(stageOrder));

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageOrderNo("CH1111");
        stagePlan1.setRepayDate(DateUtils.addDay(new Date(), 1));
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan1);

        doNothing().when(xwyhRepaySuccessService).createRepayBizFlowTask(any(), any(), anyMap(), anyString());

        service.execute(new Date());
    }

    @Test
    public void handleSettleUp() {
    }

    @Test
    public void buildRepaySuccessInfo() {
    }
}