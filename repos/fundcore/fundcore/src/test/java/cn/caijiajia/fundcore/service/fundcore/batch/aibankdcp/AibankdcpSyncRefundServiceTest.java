package cn.caijiajia.fundcore.service.fundcore.batch.aibankdcp;

import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.refund.AibankdcpRefundService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AibankdcpSyncRefundServiceTest extends BaseMockTest {

    @InjectMocks
    private AibankdcpSyncRefundService service;
    @Mock
    private AibankdcpRefundService aibankdcpRefundService;

    @Test
    public void getCount() {
        service.getCount(new Date());
    }

    @Test
    public void handle() {
        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("11111");
        transLog.setMerchDate(new Date());
        transLog.setRespInfo("{}");
        when(transLogService.selectTransLogsWithBlobs(any()))
                .thenReturn(Arrays.asList(transLog))
                .thenReturn(null);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(PlanStatusEnum.LENDING.name());
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(transLogService).updateTransLogByBizSerial(any(),anyString());
        when(aibankdcpRefundService.getStageOfPasteTag(any(), anyList(), anyBoolean())).thenReturn(Arrays.asList(1));
        doNothing().when(aibankdcpRefundService).createRepayBizFlowTask(anyString(), anyList(), any(),anyString(),anyBoolean(),any());
        service.handle(new Date(), 1, 10);
    }

    @Test
    public void handleTaskByOrderNo() {

        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("11111");
        transLog.setMerchDate(new Date());
        transLog.setRespInfo("{}");
        when(transLogService.selectTransLogsWithBlobs(any()))
                .thenReturn(Arrays.asList(transLog))
                .thenReturn(null);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(PlanStatusEnum.LENDING.name());
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(PlanStatusEnum.LENDING.name());
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        doNothing().when(transLogService).updateTransLogByBizSerial(any(),anyString());
        doNothing().when(transLogService).insertTransLog(any());
        when(aibankdcpRefundService.getStageOfPasteTag(any(), anyList(), anyBoolean())).thenReturn(Arrays.asList(1));
        doNothing().when(aibankdcpRefundService).createRepayBizFlowTask(anyString(), anyList(), any(),anyString(),anyBoolean(),any());
        service.handleTaskByOrderNo("CH11111");
    }
}