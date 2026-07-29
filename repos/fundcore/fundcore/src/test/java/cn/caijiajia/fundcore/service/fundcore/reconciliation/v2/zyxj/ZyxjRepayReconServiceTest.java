package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zyxj;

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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZyxjRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    private ZyxjRepayReconService service;
    @Mock
    protected ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    protected BankDockingProducer bankDockingProducer;
    @Mock
    protected ReconciliationSummaryMapper reconciliationSummaryMapper;

    @Test
    public void isHbDropped() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        when(stagePlanService.getStagePlanByLoanReceiptNo(anyString(), anyInt())).thenReturn(stagePlan);

        Map<String, Object> map = new HashMap<>();
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNoList(any(), anyString(), anyList());
        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);
        service.isHbDropped(map, new ReconCounts());
    }

    @Test
    public void saveDif2DB() {

        when(reconciliationDifLogMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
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
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        map.put("stagePlan", stagePlan);
        service.saveDif2DB(map, new Date());
    }

    @Test
    public void compare() {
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
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageOrderNo("CH1111");
        map.put("stagePlan", stagePlan);
        service.compare(map, new ReconCounts());
    }

    @Test
    public void compare2() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.PAY_OFF.name());
        stageOrder.setAmount(1000);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setTotalAmount(50);
        map.put("stagePlan", stagePlan);
        service.compare(map, new ReconCounts());
    }

    @Test
    public void compare3() {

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

    @Test
    public void bankDropped() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalAmount(100);
        stagePlan.setStageOrderNo("CH1111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        when(reconciliationDifLogMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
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
        map.put("stagePlan", stagePlan);

        service.bankDropped(new ReconCounts(), new Date());
    }

    @Test
    public void summaryRecon() {

        when(reconciliationSummaryMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconResult(any());
        service.summaryRecon(new ReconCounts(), new Date());
    }

    @Test
    public void insertRepayTcCode() {
    }

    @Test
    public void compareRepay() {
    }

    @Test
    public void getRepaySubTransTypeList() {
    }

    @Test
    public void getBank() {
    }

    @Test
    public void getReconType() {
    }
}