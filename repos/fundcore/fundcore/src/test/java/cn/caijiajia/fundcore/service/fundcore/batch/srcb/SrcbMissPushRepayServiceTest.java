package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SrcbMissPushRepayServiceTest extends BaseMockTest {

    @InjectMocks
    SrcbMissPushRepayService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private SequenceUtil sequenceUtil;

    @Test
    public void getCount() {
        when(transLogMapper.countByExample(any())).thenReturn(1);
    }

    @Test
    public void execute() {
        when(transLogMapper.countByExample(any())).thenReturn(1).thenReturn(0);
        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH1111");
        transLog.setBeginStage(1);
        transLog.setEndStage(10);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        service.execute(new Date());
        when(transLogMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),anyMap(),any());
        service.execute(new Date());

    }

    @Test
    public void handle() {
    }

    @Test
    public void limit() {
    }
}