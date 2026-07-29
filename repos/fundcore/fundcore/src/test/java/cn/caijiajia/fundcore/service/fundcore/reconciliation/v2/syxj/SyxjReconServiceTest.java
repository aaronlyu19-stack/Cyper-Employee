package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.syxj;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SyxjReconServiceTest extends BaseMockTest {

    @InjectMocks
    SyxjReconService service;

    @Test
    public void isHbDropped() {

        when(transLogService.getCommonSwitch()).thenReturn(true);

        TransLog transLog = new TransLog();
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        transLog.setBeginStage(3);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNo(any(), anyString(), anyInt());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        jsonObject.put(ReconConstants.STAGE_ORDER, "HC111");
        jsonObject.put(ReconConstants.STAGE, "3");
        jsonObject.put(ReconConstants.TRANS_DATE, "2022-02-01");
        jsonObject.put("principalRepay", 100);
        jsonObject.put("repayNo", "CH111");
        jsonObject.put("repayMode", "E");
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        service.isHbDropped(map, new ReconCounts());

    }

    @Test
    public void isHbDropped1() {

        when(transLogService.getCommonSwitch()).thenReturn(true);

        TransLog transLog = new TransLog();
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        transLog.setBeginStage(2);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setPrincipal(100);

        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan,stagePlan1));
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNo(any(), anyString(), anyInt());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 200);
        jsonObject.put(ReconConstants.STAGE_ORDER, "HC111");
        jsonObject.put(ReconConstants.STAGE, "3");
        jsonObject.put(ReconConstants.TRANS_DATE, "2022-02-01");
        jsonObject.put("principalRepay", 100);
        jsonObject.put("repayNo", "CH111");
        jsonObject.put("repayMode", "E");
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        service.isHbDropped(map, new ReconCounts());

    }

    @Test
    public void isHbDropped2() {

        when(transLogService.getCommonSwitch()).thenReturn(true);

        when(transLogMapper.selectByExample(any())).thenReturn(null);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNo(any(), anyString(), anyInt());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        jsonObject.put(ReconConstants.STAGE_ORDER, "HC111");
        jsonObject.put(ReconConstants.STAGE, "3");
        jsonObject.put(ReconConstants.TRANS_DATE, "2022-02-01");
        jsonObject.put("principalRepay", 100);
        jsonObject.put("repayNo", "CH111");
        jsonObject.put("repayMode", "E");
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        service.isHbDropped(map, new ReconCounts());

    }

    @Test
    public void bankDropped() {
    }
}