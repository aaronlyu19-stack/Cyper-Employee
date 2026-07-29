package cn.caijiajia.fundcore.service.fundcore.batch.hrbbcf;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.message.hrbbcf.HrbbcfRepaySuccessMqService;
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

public class HrbbcfBuybackServiceTest extends BaseMockTest {
    @InjectMocks
    private HrbbcfBuybackService service;
    @Mock
    private HrbbcfRepaySuccessMqService hrbbcfRepaySuccessMqService;
    @Mock
    private RepayConfigs repayConfigs;

    @Test
    public void getCount() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUMIN.name());
        Map<String, Integer> buyBackPeriod = new HashMap<>();
        buyBackPeriod.put(BankEnum.FUMIN.name(), 1);
        when(repayConfigs.getBuyBackPeriod()).thenReturn(buyBackPeriod);
        when(stagePlanMapper.countByExample(any())).thenReturn(1);

        service.getCount(new Date());
    }

    @Test
    public void handle() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUMIN.name());
        Map<String, Integer> buyBackPeriod = new HashMap<>();
        buyBackPeriod.put(BankEnum.FUMIN.name(), 1);
        when(repayConfigs.getBuyBackPeriod()).thenReturn(buyBackPeriod);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        stagePlan.setFundStatus(PlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -10));
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));
        when(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(any())).thenReturn(new RepaySuccessInfo());
        doNothing().when(hrbbcfRepaySuccessMqService).createAndRunRepayBizFlowTask(any(), isNull(), anyList(), anyMap(), anyString());
        service.handle(null, 1, 10);
    }

    @Test
    public void handleTaskByOrderNo() {
    }

    @Test
    public void testHandleTaskByOrderNo() {
    }
}