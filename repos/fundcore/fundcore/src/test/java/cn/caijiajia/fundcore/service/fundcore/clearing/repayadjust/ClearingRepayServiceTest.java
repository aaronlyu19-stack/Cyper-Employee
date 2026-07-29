package cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRepayServiceTest extends BaseMockTest {

    @InjectMocks
    ClearingRepayService service;
    @Mock
    private RepayPlanService repayPlanService;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    private ClearingRepayRepository clearingRepayRepository;
    @Mock
    private DistributedLock distributedLock;

    @Test
    public void handleRepaySuccessInfo() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        RepayPlanItemBo currPlanBo = new RepayPlanItemBo();
        currPlanBo.setStageNo(1);
        currPlanBo.setVersion(1);
        currPlanBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        currPlanBo.setUnpaidTotalAmount(0);
        when(repayPlanService.listRepayPlan(any())).thenReturn(Arrays.asList(currPlanBo));

        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(),anyMap());


        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("CH11111");
        repaySuccessInfo.setBank(BankEnum.SRCBANK);
        repaySuccessInfo.setStageList(Arrays.asList(1));
        when(clearingCheckHelper.supportBank(anyString())).thenReturn(true);
        service.handleRepaySuccessInfo(repaySuccessInfo);
    }

    @Test
    public void repayStatusAdjust() {


        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        RepayPlanItemBo currPlanBo = new RepayPlanItemBo();
        currPlanBo.setStageNo(1);
        currPlanBo.setVersion(1);
        currPlanBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        currPlanBo.setUnpaidTotalAmount(0);
        currPlanBo.setFund("SRCBANK");
        when(repayPlanService.listRepayPlan(any())).thenReturn(Arrays.asList(currPlanBo));

        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(),anyMap());
        when(clearingCheckHelper.supportBank(anyString())).thenReturn(true);


        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setBank("SRCBANK");
        incomeNotify.setStageOrderNo("CH1111");
        incomeNotify.setDeductChannel("SRCBANK");
        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setLeftAmount(0);
        notifyPlan.setStageNo(1);
        notifyPlan.setStatus(StageOrderStatus.PAY_OFF.name());
        incomeNotify.setNotifyPlans(Arrays.asList(notifyPlan));
        incomeNotify.setExt("{}");
        service.repayStatusAdjust(incomeNotify);
    }

    @Test
    public void markLabel() {
        when(clearingCheckHelper.supportBank(anyString())).thenReturn(true);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);


        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        RepayPlanItemBo currPlanBo = new RepayPlanItemBo();
        currPlanBo.setStageNo(1);
        currPlanBo.setVersion(1);
        currPlanBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        currPlanBo.setUnpaidTotalAmount(0);
        currPlanBo.setFund("SRCBANK");
        when(repayPlanService.listRepayPlan(any())).thenReturn(Arrays.asList(currPlanBo));

        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(), anyMap());

        service.markPreActualLabel("SRCBANK","CH111",Arrays.asList(1), ClearingRepayLabelEnum.BUYBACK);
    }

    @Test
    public void markDueLabel() {
        when(clearingCheckHelper.supportBank(anyString())).thenReturn(true);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        RepayPlanItemBo currPlanBo = new RepayPlanItemBo();
        currPlanBo.setStageNo(1);
        currPlanBo.setVersion(1);
        currPlanBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        currPlanBo.setUnpaidTotalAmount(0);
        currPlanBo.setFund("SRCBANK");
        when(repayPlanService.listRepayPlan(any())).thenReturn(Arrays.asList(currPlanBo));


        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(), anyMap());

        service.markDueLabel("SRCBANK","CH111",1, ClearingRepayLabelEnum.BUYBACK);
    }
}