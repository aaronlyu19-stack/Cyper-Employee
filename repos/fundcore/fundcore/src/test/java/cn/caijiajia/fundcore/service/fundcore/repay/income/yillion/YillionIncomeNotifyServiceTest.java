package cn.caijiajia.fundcore.service.fundcore.repay.income.yillion;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.RepaySplitAccountByStagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class YillionIncomeNotifyServiceTest extends BaseMockTest {

    @InjectMocks
    YillionIncomeNotifyService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private LoanIncomeInfoService loanIncomeInfoService;
    @Mock
    private RepaySplitAccountByStagePlanService repaySplitAccountByStagePlanService;

    @Test
    public void buildTransLog() {
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("YILLION")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(1).realRepayAmount(100).stageOrderNo("1111").build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true}")
                .deductChannel("channel")
                .build();

        when(transLogService.selectByPrimaryKey(anyString())).thenReturn(new TransLog());
        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(new TransLog());

        service.buildTransLog(incomeNotify, new StageOrder());
    }

    @Test
    public void buildTransLog2() {
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("YILLION")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(1).realRepayAmount(100).stageOrderNo("1111").build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true,\"online\":false}")
                .deductChannel("channel")
                .build();

        when(transLogService.selectByPrimaryKey(anyString())).thenReturn(new TransLog());
        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(new TransLog());

        service.buildTransLog(incomeNotify, new StageOrder());
    }

    @Test
    public void recordIncomeNotify() {
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("YILLION")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(1).status(StagePlanStatusEnum.PAY_OFF.name()).realRepayAmount(100).stageOrderNo("1111").build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true,\"online\":false}")
                .deductChannel("channel")
                .build();

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNoList(any(), anyString(), anyList());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlans.add(stagePlan);

        when(stagePlanService.getStagePlans(anyString(),anyList())).thenReturn(stagePlans);

        when(repaySplitAccountByStagePlanService.repaySplitAmount(any())).thenReturn(Arrays.asList(100));

        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());

        LoanIncomeInfoLog loanIncomeInfoLog = new LoanIncomeInfoLog();
        loanIncomeInfoLog.setAmount(100);
        when(loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(anyString(),anyInt())).thenReturn(Arrays.asList(loanIncomeInfoLog));
        doNothing().when(bizFlowFactory).createBizFlow(anyString(), anyString(), anyMap(), any());

        service.recordIncomeNotify(incomeNotify);

    }

    @Test
    public void recordIncomeNotify2() {
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("YILLION")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(1).status(StagePlanStatusEnum.PAY_OFF.name()).realRepayAmount(100).stageOrderNo("1111").build(),
                        IncomeNotify.NotifyPlan.builder().stageNo(2).status(StagePlanStatusEnum.PAY_OFF.name()).realRepayAmount(100).stageOrderNo("1111").build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true,\"online\":false}")
                .deductChannel("channel")
                .build();

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setTotalStage(2);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNoList(any(), anyString(), anyList());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(2);
        stagePlans.add(stagePlan);

        when(stagePlanService.getStagePlans(anyString(),anyList())).thenReturn(stagePlans);

        when(repaySplitAccountByStagePlanService.repaySplitAmount(any())).thenReturn(Arrays.asList(100));

        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());

        LoanIncomeInfoLog loanIncomeInfoLog = new LoanIncomeInfoLog();
        loanIncomeInfoLog.setAmount(100);
        when(loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(anyString(),anyInt())).thenReturn(Arrays.asList(loanIncomeInfoLog));
        doNothing().when(bizFlowFactory).createBizFlow(anyString(), anyString(), anyMap(), any());

        service.recordIncomeNotify(incomeNotify);

    }
}