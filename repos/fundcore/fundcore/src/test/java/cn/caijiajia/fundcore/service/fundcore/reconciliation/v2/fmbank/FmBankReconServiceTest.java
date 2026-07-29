package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.fmbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class FmBankReconServiceTest extends BaseMockTest {

    @InjectMocks
    FmBankReconService service;
    @Mock
    protected BankDockingProducer bankDockingProducer;
    @Mock
    CreditLimitService creditLimitService;

    @Test
    public void begin() {
    }

    @Test
    public void isHbDropped() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.PAY_OFF.name());
        stageOrder.setFundStatus(StageOrderStatus.LENDING.name());
        stageOrder.setAmount(1000);
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(3);
        stageOrder.setFund("SRCBANK");
        stageOrder.setUid("CH11");
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setActualAmount(100);
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(),anyString(),anyString(),anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, "SUCCESS");
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        jsonObject.put("reconType", ReconType.MARGIN.name());
        jsonObject.put(ReconConstants.STAGE, 1);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        service.isHbDropped(map, new ReconCounts());

    }
    @Test
    public void compare() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        jsonObject.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.name());
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.UNKNOWN.name());
        stageOrder.setAmount(1000);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalAmount(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setStageOrderNo("CH1111");
        map.put("stagePlan", stagePlan);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(bankDockingProducer).sendProfitAccountTrade(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());


        service.compare(map, new ReconCounts());
    }
}