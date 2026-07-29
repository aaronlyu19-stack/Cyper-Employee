package cn.caijiajia.fundcore.service.fundcore.clearing.syncplan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.ClearingHistoryDataSyncReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingDataSyncServiceTest extends BaseMockTest {

    @InjectMocks
    ClearingDataSyncService service;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    protected ClearingConfigs clearingConfigs;
    @Mock
    RepayPlanService repayPlanService;
    @Mock
    protected ClearingRepayRepository clearingRepayRepository;

    @Test
    public void clearingDataSync() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setActualAmount(200);
        stagePlan.setPrincipal(100);
        stagePlan.setFundRepaidTime(new Date());
        stagePlan.setIsMargin(true);
        stagePlan.setFundPreStatus("BUYBACK");
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        stagePlan1.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setActualAmount(200);
        stagePlan1.setPrincipal(100);
        stagePlan1.setFundRepaidTime(new Date());
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan,stagePlan1));

        when(clearingConfigs.getNotNeedShrinkBanks()).thenReturn(Arrays.asList(BankEnum.AIBANK.name()));

        when(repayPlanService.listRepayPlan(anyLong())).thenReturn(null);

        when(configs.getFundcoreRepayGracePeriod()).thenReturn(new HashMap<>());

        doNothing().when(clearingRepayRepository).saveRepayPlanByDataSync(anyList());
        ClearingHistoryDataSyncReq req = new ClearingHistoryDataSyncReq();
        req.setStageOrderNo("CH1111");
        req.setBank(BankEnum.SRCBANK.name());
        req.setStageNo("1");

        service.clearingDataSync(req);
    }



    @Test
    public void clearingDataSync2() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setActualAmount(200);
        stagePlan.setPrincipal(100);
        stagePlan.setFundRepaidTime(new Date());
        stagePlan.setIsMargin(true);
        stagePlan.setFundPreStatus("BUYBACK");
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        stagePlan1.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setActualAmount(200);
        stagePlan1.setPrincipal(100);
        stagePlan1.setFundRepaidTime(new Date());
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan,stagePlan1));

        when(clearingConfigs.getNotNeedShrinkBanks()).thenReturn(Arrays.asList(BankEnum.AIBANK.name()));

        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        itemBo.setStageNo(1);
        itemBo.setFundRepaidTime(new Date());
        itemBo.setDuePrincipal(100);
        RepayPlanItemBo itemBo1 = new RepayPlanItemBo();
        itemBo1.setStageNo(2);
        itemBo1.setFundRepaidTime(new Date());
        itemBo1.setDuePrincipal(100);
        when(repayPlanService.listRepayPlan(anyLong())).thenReturn(Arrays.asList(itemBo,itemBo1));

        when(configs.getFundcoreRepayGracePeriod()).thenReturn(new HashMap<>());

        doNothing().when(clearingRepayRepository).saveRepayPlanByDataSync(anyList());
        ClearingHistoryDataSyncReq req = new ClearingHistoryDataSyncReq();
        req.setStageOrderNo("CH1111");
        req.setBank(BankEnum.SRCBANK.name());
        req.setStageNo("1");

        service.clearingDataSync(req);
    }
}