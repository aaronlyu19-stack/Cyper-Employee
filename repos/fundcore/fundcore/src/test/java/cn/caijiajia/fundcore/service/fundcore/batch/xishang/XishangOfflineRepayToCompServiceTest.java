package cn.caijiajia.fundcore.service.fundcore.batch.xishang;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XishangOfflineRepayToCompServiceTest extends BaseMockTest {

    @InjectMocks
    XishangOfflineRepayToCompService service;
    @Mock
    private ClearingRepayService clearingRepayService;

    @Test
    public void getCount() {
        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.SRCBANK.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        when(stagePlanService.getStagePlanByExample(any())).thenReturn(Arrays.asList(stagePlan));
        service.getCount(new Date());
    }

    @Test
    public void execute() {
        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.SRCBANK.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        when(stagePlanService.getStagePlanByExample(any())).thenReturn(Arrays.asList(stagePlan));
        doNothing().when(clearingRepayService).markDueLabel(anyString(), anyString(), anyInt(), any());
        service.execute(new Date());
    }
}