package cn.caijiajia.fundcore.service.fundcore.batch.zybank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zybank.ZybankRepaySuccessService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZybankRepayAdvanceServiceTest extends BaseMockTest {

    @InjectMocks
    private ZybankRepayAdvanceService service;
    @Mock
    private ZybankRepaySuccessService zybankRepaySuccessService;

    @Test
    public void execute() {

        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        doNothing().when(zybankRepaySuccessService).newPipelineTask(any(), any());
        service.execute(new Date());

    }
}