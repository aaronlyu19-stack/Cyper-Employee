package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class ZyxjBankRepayTrialSericeImplTest extends BaseMockTest {

    @InjectMocks
    private ZyxjBankRepayTrialSericeImpl service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;
    @Mock
    private IObtainDataService obtainDataService;

    @Test
    public void getPaymentQuery1() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(null);
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setSerialNo("11");
        transLog.setAmount(100);
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem));

        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);
        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 1));
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery2() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(null);
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setSerialNo("11");
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH111");
        transLog.setCreatedAt(new Date());
        transLog.setBank("SRCBANK");
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setRepaymentNo("111");
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -91));
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        when(zyxfbankOrderQueryService.getRepayInfoResult(any(), anyString())).thenReturn(result);
        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery3() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(null);
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setSerialNo("11");
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH111");
        transLog.setCreatedAt(new Date());
        transLog.setBank("SRCBANK");
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setRepaymentNo("111");
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-10));
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        when(zyxfbankOrderQueryService.getRepayInfoResult(any(), anyString())).thenReturn(result);
        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery4() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1,2));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(null);
        transLog.setBeginStage(1);
        transLog.setEndStage(2);
        transLog.setSerialNo("11");
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH111");
        transLog.setCreatedAt(new Date());
        transLog.setBank("SRCBANK");
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "Y");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setRepaymentNo("111");
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-10));
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        when(zyxfbankOrderQueryService.getRepayInfoResult(any(), anyString())).thenReturn(result);
        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery5() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1,2));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(null);
        transLog.setBeginStage(1);
        transLog.setEndStage(2);
        transLog.setSerialNo("11");
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH111");
        transLog.setCreatedAt(new Date());
        transLog.setBank("SRCBANK");
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setRepaymentNo("111");
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-10));
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        when(zyxfbankOrderQueryService.getRepayInfoResult(any(), anyString())).thenReturn(result);
        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery6() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1,2));
        commonRepayTrialReq.setBank("SRCBANK");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        stageOrder.setTotalStage(2);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery7() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1,2));
        commonRepayTrialReq.setBank("SRCBANK");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery8() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setBank("SRCBANK");
        commonRepayTrialReq.setTrialAmount(50);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setDamageFee(1);
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery9() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setBank("SRCBANK");
        commonRepayTrialReq.setTrialAmount(50);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setDamageFee(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-91));
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery10() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setBank("SRCBANK");
        commonRepayTrialReq.setTrialAmount(100);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        stageOrder.setTotalStage(2);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setDamageFee(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-91));
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery11() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setBank("SRCBANK");
        commonRepayTrialReq.setTrialAmount(100);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setDamageFee(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),1));
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .interest(BigDecimal.ZERO)
                .penaltyInterest(BigDecimal.ZERO)
                .earlySettleFee(BigDecimal.ZERO)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery12() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setBank("SRCBANK");
        commonRepayTrialReq.setTrialAmount(100);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setDamageFee(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),0));
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .interest(BigDecimal.ZERO)
                .penaltyInterest(BigDecimal.ZERO)
                .earlySettleFee(BigDecimal.ZERO)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }

    @Test
    public void getPaymentQuery13() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1,2));
        commonRepayTrialReq.setBank("SRCBANK");
        commonRepayTrialReq.setTrialAmount(100);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("SRCBANK");
        stageOrder.setTotalStage(2);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setDamageFee(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),1));
        StagePlan stagePlan2 = new StagePlan();
        stagePlan2.setStageNo(2);
        stagePlan2.setPrincipal(100);
        stagePlan2.setInterest(0);
        stagePlan2.setDamageFee(1);
        stagePlan2.setRepayDate(DateUtils.addDay(new Date(),30));
        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(Arrays.asList(stagePlan,stagePlan2));

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem amountBalanceItem = new BankStagePlanBo.BalanceItem();
        amountBalanceItem.setType(ComponentsEnum.AMOUNT.name());
        amountBalanceItem.setAmount(100);
        repayPlan.setComponents(Arrays.asList(balanceItem,amountBalanceItem));
        repayPlan.setRealComponents(Arrays.asList(balanceItem,amountBalanceItem));
        JSONObject extParam = new JSONObject();
        extParam.put("hkTyp", "N");
        repayPlan.setExtParam(extParam);
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);

        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        JSONObject dataJsonResp = new JSONObject();
        dataJsonResp.put(GwParamKeyConstant.DATA_JSON, new JSONObject());
        when(obtainDataService.obtainDate(anyString(), any(), any())).thenReturn(dataJsonResp);


        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .interest(BigDecimal.ZERO)
                .penaltyInterest(BigDecimal.ZERO)
                .earlySettleFee(BigDecimal.ZERO)
                .trialAmount(new BigDecimal("100"))
                .build());
        Map<String, Map<String, Object>> bankMap = new HashMap<>();
        bankMap.put("SRCBANK", new HashMap<>());
        when(configs.getBankProperties()).thenReturn(bankMap);

        service.getPaymentQuery(commonRepayTrialReq);

    }
}