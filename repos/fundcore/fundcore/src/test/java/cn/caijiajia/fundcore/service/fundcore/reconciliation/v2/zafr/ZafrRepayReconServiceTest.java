package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zafr;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doNothing;

public class ZafrRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    ZafrRepayReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;

    @Test
    public void isHbDropped() {

        TransLog transLog = new TransLog();
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        transLog.setBeginStage(3);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType(TransType.REPAY.name());
        transLog.setReconState(ReconResultStatus.UNRECON.name());
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-01", DateStyle.YYYY_MM_DD));
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(any(),anyInt())).thenReturn(stagePlan);
        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());
        doReturn(1).when(stageOrderService).updateOrderByOrderNo(any(), anyString());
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
    public void isHbDropped2() {
        when(transLogMapper.selectByExample(any())).thenReturn(null);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setTotalStage(3);
        stageOrder.setStageOrderNo("CH11");
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);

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
    public void compareRepay() {
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "S");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);
        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        map.put(ReconConstants.STAGE_PLAN, stagePlan);
        service.compareRepay(map);
    }

    @Test
    public void compareRepay2() {
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "S");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);
        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        map.put(ReconConstants.STAGE_PLAN, stagePlan);
        service.compareRepay(map);
    }


    @Test
    public void testBankDropped() {

        TransLog transLog = new TransLog();
        transLog.setAmount(100);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts,new Date());
    }

    @Test
    public void testUpdateReconStatus() {
        Map<String, Object> map = new HashMap<>();

        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("repayNo", "1");
        map.put(ReconConstants.BANK_DATA, bankData);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_DATE,"2020-11-12");
        jsonObject.put("repayMode","N");
        jsonObject.put("loanNo","loanNo");
        jsonObject.put("repayStage",3);

        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        service.updateReconStatus(map);
    }
}