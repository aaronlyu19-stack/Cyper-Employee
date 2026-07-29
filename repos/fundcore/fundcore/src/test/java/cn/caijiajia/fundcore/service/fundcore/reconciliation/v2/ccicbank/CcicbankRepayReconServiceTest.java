package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ccicbank;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankRepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class CcicbankRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    CcicbankRepayReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    private ReconciliationSummaryMapper reconciliationSummaryMapper;

    @Test
    public void testIsHbDropped() {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("repayNo", "1");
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
    public void testIsHbDropped2() {


        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH11");
        transLog.setResult(TransResultStatus.SUCCESS.name());
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = new ArrayList<>();
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = new CommonRepayTrialResp.BalanceItemPlan();
        CommonRepayTrialResp.BalanceItem balanceItem = new CommonRepayTrialResp.BalanceItem();
        balanceItem.setType(ComponentsEnum.AMOUNT.name());
        balanceItem.setAmount(100);
        balanceItemPlan.setBalanceItems(Arrays.asList(balanceItem));
        balanceItemPlans.add(balanceItemPlan);
        transLog.setEndStage(1);
        transLog.setRespInfo(JSONArray.toJSONString(balanceItemPlans));
        when(transLogMapper.selectByExampleWithBLOBs(any())).thenReturn(Arrays.asList(transLog));

        doReturn(1).when(transLogMapper).updateByPrimaryKey(any());


        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        stageOrder.setId(1);
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        doReturn(1).when(stageOrderService).updateOrderByOrderNo(any(),anyString());


        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("repayNo", "1");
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
    public void compare() {
        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH11");
        transLog.setResult(TransResultStatus.SUCCESS.name());
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = new ArrayList<>();
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = new CommonRepayTrialResp.BalanceItemPlan();
        CommonRepayTrialResp.BalanceItem balanceItem = new CommonRepayTrialResp.BalanceItem();
        balanceItem.setType(ComponentsEnum.AMOUNT.name());
        balanceItem.setAmount(100);
        balanceItemPlan.setBalanceItems(Arrays.asList(balanceItem));
        balanceItemPlans.add(balanceItemPlan);
        transLog.setEndStage(1);
        transLog.setBeginStage(1);
        transLog.setRespInfo(JSONArray.toJSONString(balanceItemPlans));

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
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setActualAmount(100);
        map.put("stagePlan", Arrays.asList(stagePlan));
        map.put("transLog", transLog);

        when(stagePlanService.selectEarltSettlePlans(anyString(), anyInt(), anyInt())).thenReturn(Arrays.asList(stagePlan));

        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(bankDockingProducer).sendRepayResultMsg(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());

        service.compare(map, new ReconCounts());
    }

    @Test
    public void compare2() {
        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH11");
        transLog.setResult(TransResultStatus.SUCCESS.name());
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = new ArrayList<>();
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = new CommonRepayTrialResp.BalanceItemPlan();
        CommonRepayTrialResp.BalanceItem balanceItem = new CommonRepayTrialResp.BalanceItem();
        balanceItem.setType(ComponentsEnum.AMOUNT.name());
        balanceItem.setAmount(100);
        balanceItemPlan.setBalanceItems(Arrays.asList(balanceItem));
        balanceItemPlans.add(balanceItemPlan);
        transLog.setEndStage(1);
        transLog.setBeginStage(1);
        transLog.setRespInfo(JSONArray.toJSONString(balanceItemPlans));

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_AMT, 1000);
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
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setActualAmount(100);
        map.put("stagePlan", Arrays.asList(stagePlan));
        map.put("transLog", transLog);

        when(stagePlanService.selectEarltSettlePlans(anyString(), anyInt(), anyInt())).thenReturn(Arrays.asList(stagePlan));

        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(bankDockingProducer).sendRepayResultMsg(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());

        service.compare(map, new ReconCounts());
    }

    @Test
    public void testBankDropped() {


        TransLog transLog = new TransLog();
        transLog.setStageOrderNo("CH11");
        transLog.setResult(TransResultStatus.SUCCESS.name());
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = new ArrayList<>();
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = new CommonRepayTrialResp.BalanceItemPlan();
        CommonRepayTrialResp.BalanceItem balanceItem = new CommonRepayTrialResp.BalanceItem();
        balanceItem.setType(ComponentsEnum.AMOUNT.name());
        balanceItem.setAmount(100);
        balanceItemPlan.setBalanceItems(Arrays.asList(balanceItem));
        balanceItemPlans.add(balanceItemPlan);
        transLog.setEndStage(1);
        transLog.setRespInfo(JSONArray.toJSONString(balanceItemPlans));
        when(transLogMapper.selectByExampleWithBLOBs(any())).thenReturn(Arrays.asList(transLog));

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts, new Date());
    }

    @Test
    public void summaryRecon() {
        when(reconciliationSummaryMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconResult(any());
        service.summaryRecon(new ReconCounts(), new Date());
    }

}