package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.jmx;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class JmxRepayReconServiceTest extends BaseMockTest {
    @InjectMocks
    JmxRepayReconService service;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    private ReconciliationSummaryMapper reconciliationSummaryMapper;
    @Mock
    private BankDockingProducer bankDockingProducer;

    @Test
    public void isHbDropped() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);

        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "200");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);

        service.isHbDropped(map, new ReconCounts());
    }

    @Test
    public void isHbDropped1() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        stagePlan.setInterest(0);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setPrincipal(100);
        stagePlan1.setStageNo(2);
        stagePlan1.setTotalStage(3);
        stagePlan1.setTotalAmount(100);
        stagePlan1.setInterest(0);
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan, stagePlan1));

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);

        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "200");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);

        service.isHbDropped(map, new ReconCounts());
    }

    @Test
    public void isHbDropped2() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        when(stagePlanMapper.selectByExample(any())).thenReturn(null);

        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1,2");
        bankData.put("transAmt", "200");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);

        service.isHbDropped(map, new ReconCounts());
    }

    @Test
    public void bankDropped() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setTotalAmount(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setPrincipal(100);
        stagePlan1.setStageNo(2);
        stagePlan1.setTotalStage(3);
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setTotalAmount(100);
        stagePlan1.setStageOrderNo("CH111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan, stagePlan1));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stagePlanService.getLastStagePlan(any())).thenReturn(null);

        when(reconciliationDifLogMapper.insertSelective(any())).thenReturn(1);
        when(stageOrderMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        map.put(ReconConstants.TRANS_LOG_LIST, new TransLog());

        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts, new Date());

    }

    @Test
    public void bankDropped2() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setTotalAmount(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stagePlanService.getLastStagePlan(any())).thenReturn(null);

        when(reconciliationDifLogMapper.insertSelective(any())).thenReturn(1);
        when(stageOrderMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        map.put(ReconConstants.TRANS_LOG_LIST, new TransLog());

        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts, new Date());

    }
    @Test
    public void summaryRecon() {

        when(reconciliationSummaryMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconResult(any());
        service.summaryRecon(new ReconCounts(), new Date());
    }

    @Test
    public void compare() {


        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        stagePlan.setInterest(0);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlanByStage(any(), anyInt())).thenReturn(stagePlan);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.UNKNOWN.name());
        stageOrder.setAmount(1000);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageOrderNo("CH1111");
        map.put("stagePlan", Arrays.asList(stagePlan));
        service.compare(map, new ReconCounts());
    }

    @Test
    public void compare2() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        stagePlan.setInterest(0);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlanByStage(any(), anyInt())).thenReturn(stagePlan);

        when(stagePlanService.getLastStagePlan(any())).thenReturn(null);


        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_AMT, 120);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.UNKNOWN.name());
        stageOrder.setAmount(1000);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setResult(TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        map.put("stagePlan", Arrays.asList(stagePlan));
        service.compare(map, new ReconCounts());
    }

    @Test
    public void compare3() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlanByStage(any(), anyInt())).thenReturn(stagePlan);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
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
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setAmount(100);
        transLog.setResult(TransResultStatus.SUCCESS.name());
        transLog.setStageOrderNo("CH111");
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        map.put("stagePlan", Arrays.asList(stagePlan));


        when(stagePlanService.getStagePlansBetween(anyString(), anyInt(), anyInt())).thenReturn(Arrays.asList(stagePlan));

        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        doNothing().when(bankDockingProducer).sendProfitAccountTrade(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());
        service.compare(map, new ReconCounts());
    }
}