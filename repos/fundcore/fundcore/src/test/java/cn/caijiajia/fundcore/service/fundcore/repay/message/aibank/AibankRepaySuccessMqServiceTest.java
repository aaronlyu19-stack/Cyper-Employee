package cn.caijiajia.fundcore.service.fundcore.repay.message.aibank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class AibankRepaySuccessMqServiceTest extends BaseMockTest {
    @InjectMocks
    AibankRepaySuccessMqService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private RepayConfigs repayConfigs;

    @Test
    public void doAfterStagePlanPayOff() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 5));
        stagePlan.setTotalStage(1);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stagePlanService.getStagePlans(any(),anyList())).thenReturn(Arrays.asList(stagePlan));

        when(transLogMapper.selectByExample(any())).thenReturn(null);

        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("CH11111");
        repaySuccessInfo.setBank(BankEnum.SRCBANK);
        repaySuccessInfo.setStageList(Arrays.asList(1));
        service.doAfterStagePlanPayOff(repaySuccessInfo);
    }

    @Test
    public void crtRepayTransLog() {
    }

    @Test
    public void isCrtRepayTransLog() {
    }

    @Test
    public void crtRepayBizFlowTask() {
    }
}