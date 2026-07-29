package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.repay.message.srcb.SrcbRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SrcbRepeatPushRepayServiceTest extends BaseMockTest {

    @InjectMocks
    SrcbRepeatPushRepayService service;
    @Mock
    private SequenceUtil sequenceUtil;
    @Mock
    private SrcbRepaySuccessService srcbRepaySuccessService;
    @Mock
    BizFlowFactory bizFlowFactory;

    @Test
    public void getCount() {
        when(transLogMapper.countByExample(any())).thenReturn(1);
    }

    @Test
    public void execute() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);
        when(transLogMapper.countByExample(any())).thenReturn(1);
        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH111");
        transLog.setBeginStage(1);
        transLog.setEndStage(12);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        when(srcbRepaySuccessService.isNewAssetId(anyString())).thenReturn(false);
        doNothing().when(srcbRepaySuccessService).newPipelineTask(any());

        when(sequenceUtil.getSeqNo(anyString(), any())).thenReturn("CH1111");
        doNothing().when(bizFlowFactory).createBizFlow(anyString(), anyString(), anyMap(), any());
        service.execute(new Date());

    }
}
