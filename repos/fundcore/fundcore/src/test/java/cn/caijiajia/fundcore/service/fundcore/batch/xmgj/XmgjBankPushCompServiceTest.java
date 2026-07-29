package cn.caijiajia.fundcore.service.fundcore.batch.xmgj;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj.XmgjCompensatoryReconService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XmgjBankPushCompServiceTest extends BaseMockTest {

    @InjectMocks
    XmgjBankPushCompService service;
    @Mock
    private XmgjCompensatoryReconService xmgjCompensatoryReconService;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void getCount() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void execute() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setStageOrderNo("CH");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        when(xmgjCompensatoryReconService.getFreeFeeDays()).thenReturn(1);

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        when(transLogMapper.insertSelective(any())).thenReturn(1);

        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH1111");
        transLog.setBeginStage(1);
        transLog.setEndStage(10);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(), anyString(), any(), any());

        service.execute(new Date());

    }
}