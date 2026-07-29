package cn.caijiajia.fundcore.service.fundcore.batch.haiercash;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.income.haiercash.HaiercashIncomeNotifyService;
import cn.caijiajia.loanutil.enums.BankEnum;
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

public class HaiercashPushRepayInfoServiceTest extends BaseMockTest {

    @InjectMocks
    private HaiercashPushRepayInfoService haiercashPushRepayInfoService;
    @Mock
    private HaiercashIncomeNotifyService haiercashIncomeNotifyService;

    @Test
    public void getCount() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        haiercashPushRepayInfoService.getCount(new Date());
    }

    @Test
    public void execute() {
    }

    @Test
    public void handle() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUMIN.name());
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(haiercashIncomeNotifyService).createIncomeNotifyAndRun(any());
        haiercashPushRepayInfoService.handle(new Date(), 1, 10);
    }

    @Test
    public void newPipelineTask() {
    }
}