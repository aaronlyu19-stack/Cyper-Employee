package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.message.srcb.SrcbRepaySuccessService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SrcbSysRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private SrcbSysRepayService service;
    @Mock
    private SrcbRepaySuccessService srcbRepaySuccessService;

    @Test
    public void getCount() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void execute() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(srcbRepaySuccessService).newPipelineTask(any());
        service.execute(new Date());
    }

}