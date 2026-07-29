package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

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
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class RepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    RepayReconService service;
    @Mock
    protected CreditLimitService creditLimitService;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    private ReconciliationSummaryMapper reconciliationSummaryMapper;

    @Test
    public void isHbDropped() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        stageOrder.setFund("ZYBANK");
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageOrderNo("CH111");
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setPrincipal(100);
        stagePlan1.setTotalAmount(100);
        stagePlan1.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stagePlanService.listByStageScopeOrdered(anyString(), anyInt(),anyInt())).thenReturn(Arrays.asList(stagePlan,stagePlan1));

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(),anyString(),anyString(),anyString());

        Map<String, Object> map = new HashMap<>();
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

        service.isHbDropped(map, new ReconCounts());
    }

    @Test
    public void isHbDropped1() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(3);
        stageOrder.setFund("ZYBANK");
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageOrderNo("CH111");
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setPrincipal(100);
        stagePlan1.setTotalAmount(100);
        stagePlan1.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stagePlanService.listByStageScopeOrdered(anyString(), anyInt(),anyInt())).thenReturn(Arrays.asList(stagePlan,stagePlan1));

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(),anyString(),anyString(),anyString());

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
    public void bankDropped() {

        TransLog transLog = new TransLog();
        transLog.setAmount(100);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts, new Date());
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
        stagePlan.setActualAmount(100);
        map.put("stagePlan", Arrays.asList(stagePlan));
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
        stageOrder.setHbStatus(StageOrderStatus.UNKNOWN.name());
        stageOrder.setAmount(1000);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        transLog.setBeginStage(1);
        transLog.setEndStage(3);
        transLog.setAmount(100);
        transLog.setResult(TransResultStatus.SUCCESS.name());
        transLog.setStageOrderNo("CH111");
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        map.put("stagePlan", stagePlan);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        when(stagePlanService.selectEarltSettlePlans(anyString(),anyInt(),anyInt())).thenReturn(Arrays.asList(stagePlan));

        service.compare(map, new ReconCounts());
    }

    @Test
    public void compare3() {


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
        transLog.setBeginStage(1);
        transLog.setEndStage(3);
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH111");
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());

        map.put("stagePlan", stagePlan);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        when(stagePlanService.selectEarltSettlePlans(anyString(),anyInt(),anyInt())).thenReturn(Arrays.asList(stagePlan));

        service.compare(map, new ReconCounts());
    }


    @Test
    public void summaryRecon() {
        when(reconciliationSummaryMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconResult(any());
        service.summaryRecon(new ReconCounts(), new Date());
    }


}