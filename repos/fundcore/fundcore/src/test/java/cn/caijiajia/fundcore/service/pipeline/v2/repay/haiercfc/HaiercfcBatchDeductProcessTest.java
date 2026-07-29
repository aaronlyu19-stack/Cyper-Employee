package cn.caijiajia.fundcore.service.pipeline.v2.repay.haiercfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.BizFlowFactory;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.common.resp.BizflowAllResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.feign.repayengine.RepayEngineFeignClient;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.AbstractClearingRepayHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class HaiercfcBatchDeductProcessTest extends BaseMockTest {

    @InjectMocks
    HaiercfcBatchDeductProcess service;
    @Mock
    private RepayEngineFeignClient repayEngineFeignClient;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private IObtainDataService obtainDataService;
    @Mock
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Test
    public void doProcess() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setFund(BankEnum.HAIERCFC.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setBizSerial("CH111");
        transLog.setResult(StatusEnum.UNKNOWN.name());
        transLog.setBeginStage(1);
        when(transLogService.selectByPrimaryKey(anyString())).thenReturn(transLog);

        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        repayPlanStoreResult.setStatus(StatusEnum.SUCCESS);
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        repayPlanStoreResult.setPlans(Arrays.asList(repayPlan));
        when(fundGatewayAdaptor.sendMsg(anyString(),any(),anyString(),any())).thenReturn(repayPlanStoreResult);
        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("principal", 100);
        map.put("interest", 0);
        map.put("fee", 0);
        map.put("damageFee", 0);
        map.put("amount", 0);
        map.put("shdPrincipal", 100);
        map.put("shdInterest", 0);
        map.put("shdFee", 0);
        map.put("shdDamageFee", 0);
        map.put("shdTotalAmount", 100);
        map.put("paidAmount", 100);
        bankProperties.put("HAIERCFC#CH111#1", map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setLoanNo("CH11");
        Map<String, String> repayExts = new HashMap<>();
        repayExts.put("fixRepayFlag", "true");
        result.setRepayExts(repayExts);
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
        service.doProcess(new ProcessContext<RepayResult>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public RepayResult getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayResult> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                BizFlowTask bizFlowTask = new BizFlowTask() {
                    @Override
                    public BizflowResp execute() {
                        return null;
                    }

                    @Override
                    public BizflowAllResp executeAll() {
                        return null;
                    }

                    @Override
                    public String getBizKey() {
                        return null;
                    }

                    @Override
                    public String getBizSerial() {
                        return null;
                    }

                    @Override
                    public Map<String, Object> getFacts() {
                        return null;
                    }

                    @Override
                    public Object getRequestParam() {
                        return null;
                    }

                    @Override
                    public void setRequestParam(Object o) {

                    }

                    @Override
                    public BizFlowFactory getBizFlowFactory() {
                        return null;
                    }

                    @Override
                    public ProcessContext<?> getProcessContext() {
                        return null;
                    }

                    @Override
                    public Date getNextHandleTime() {
                        return null;
                    }

                    @Override
                    public void setNextHandleTime(Date date) {

                    }

                    @Override
                    public Integer getHandledTimes() {
                        return 1;
                    }

                    @Override
                    public void cleanHandledTimes() {

                    }

                    @Override
                    public ProcessNode getProcessNode() {
                        return null;
                    }

                    @Override
                    public BizFlowStatus getBizFlowStatus() {
                        return null;
                    }

                    @Override
                    public void updateFlowInfoPaused() {

                    }

                    @Override
                    public void updateFlowInfoWait() {

                    }

                    @Override
                    public void updateFlowInfoCallback() {

                    }

                    @Override
                    public void updateFlowInfoSuccess() {

                    }

                    @Override
                    public void updateFlowInfoRunning() {

                    }

                    @Override
                    public void updateFlowInfoError() {

                    }

                    @Override
                    public boolean isStateful() {
                        return false;
                    }

                    @Override
                    public String getProcessExtraData() {
                        return null;
                    }

                    @Override
                    public void setProcessExtraData(String s) {

                    }

                    @Override
                    public String getVersionNo() {
                        return null;
                    }

                    @Override
                    public void setVersionNo(String s) {

                    }

                    @Override
                    public void setExceptionExecutedFlowNodeKeys(List<String> list) {

                    }

                    @Override
                    public List<String> getExceptionExecutedFlowNodeKeys() {
                        return null;
                    }

                    @Override
                    public void setValidateFlag(Boolean aBoolean) {

                    }

                    @Override
                    public Boolean getValidateFlag() {
                        return null;
                    }
                };
                return bizFlowTask;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        }, result);
    }

    @Test
    public void doProcess2() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setFund(BankEnum.HAIERCFC.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setBizSerial("CH111");
        transLog.setResult(StatusEnum.SUCCESS.name());
        transLog.setBeginStage(1);
        when(transLogService.selectByPrimaryKey(anyString())).thenReturn(transLog);

        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        repayPlanStoreResult.setStatus(StatusEnum.SUCCESS);
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        repayPlanStoreResult.setPlans(Arrays.asList(repayPlan));
        when(fundGatewayAdaptor.sendMsg(anyString(),any(),anyString(),any())).thenReturn(repayPlanStoreResult);
        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("principal", 100);
        map.put("interest", 0);
        map.put("fee", 0);
        map.put("damageFee", 0);
        map.put("amount", 0);
        map.put("shdPrincipal", 100);
        map.put("shdInterest", 0);
        map.put("shdFee", 0);
        map.put("shdDamageFee", 0);
        map.put("shdTotalAmount", 100);
        map.put("paidAmount", 100);
        bankProperties.put("HAIERCFC#CH111#1", map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });

        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setLoanNo("CH11");
        Map<String, String> repayExts = new HashMap<>();
        repayExts.put("msgTyp", "09");
        result.setRepayExts(repayExts);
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
        service.doProcess(new ProcessContext<RepayResult>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public RepayResult getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayResult> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                BizFlowTask bizFlowTask = new BizFlowTask() {
                    @Override
                    public BizflowResp execute() {
                        return null;
                    }

                    @Override
                    public BizflowAllResp executeAll() {
                        return null;
                    }

                    @Override
                    public String getBizKey() {
                        return null;
                    }

                    @Override
                    public String getBizSerial() {
                        return null;
                    }

                    @Override
                    public Map<String, Object> getFacts() {
                        return null;
                    }

                    @Override
                    public Object getRequestParam() {
                        return null;
                    }

                    @Override
                    public void setRequestParam(Object o) {

                    }

                    @Override
                    public BizFlowFactory getBizFlowFactory() {
                        return null;
                    }

                    @Override
                    public ProcessContext<?> getProcessContext() {
                        return null;
                    }

                    @Override
                    public Date getNextHandleTime() {
                        return null;
                    }

                    @Override
                    public void setNextHandleTime(Date date) {

                    }

                    @Override
                    public Integer getHandledTimes() {
                        return 1;
                    }

                    @Override
                    public void cleanHandledTimes() {

                    }

                    @Override
                    public ProcessNode getProcessNode() {
                        return null;
                    }

                    @Override
                    public BizFlowStatus getBizFlowStatus() {
                        return null;
                    }

                    @Override
                    public void updateFlowInfoPaused() {

                    }

                    @Override
                    public void updateFlowInfoWait() {

                    }

                    @Override
                    public void updateFlowInfoCallback() {

                    }

                    @Override
                    public void updateFlowInfoSuccess() {

                    }

                    @Override
                    public void updateFlowInfoRunning() {

                    }

                    @Override
                    public void updateFlowInfoError() {

                    }

                    @Override
                    public boolean isStateful() {
                        return false;
                    }

                    @Override
                    public String getProcessExtraData() {
                        return null;
                    }

                    @Override
                    public void setProcessExtraData(String s) {

                    }

                    @Override
                    public String getVersionNo() {
                        return null;
                    }

                    @Override
                    public void setVersionNo(String s) {

                    }

                    @Override
                    public void setExceptionExecutedFlowNodeKeys(List<String> list) {

                    }

                    @Override
                    public List<String> getExceptionExecutedFlowNodeKeys() {
                        return null;
                    }

                    @Override
                    public void setValidateFlag(Boolean aBoolean) {

                    }

                    @Override
                    public Boolean getValidateFlag() {
                        return null;
                    }
                };
                return bizFlowTask;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        }, result);
    }

    @Test
    public void doProcess3() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setFund(BankEnum.HAIERCFC.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setBizSerial("CH111");
        transLog.setResult(StatusEnum.SUCCESS.name());
        transLog.setBeginStage(1);
        when(transLogService.selectByPrimaryKey(anyString())).thenReturn(transLog);

        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        repayPlanStoreResult.setStatus(StatusEnum.SUCCESS);
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        repayPlan.setCurrentStatus(BankPlanStatusEnum.PAY_OFF);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        RepayPlanStoreResult.RepayPlan repayPlan2 = new RepayPlanStoreResult.RepayPlan();
        repayPlan2.setStageNo(1);
        repayPlan2.setCurrentStatus(BankPlanStatusEnum.PAY_OFF);
        repayPlan2.setRealComponents(Arrays.asList(balanceItem));
        repayPlanStoreResult.setPlans(Arrays.asList(repayPlan,repayPlan2));
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(repayPlanStoreResult);

        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("principal", 100);
        map.put("interest", 0);
        map.put("fee", 0);
        map.put("damageFee", 0);
        map.put("amount", 0);
        map.put("shdPrincipal", 100);
        map.put("shdInterest", 0);
        map.put("shdFee", 0);
        map.put("shdDamageFee", 0);
        map.put("shdTotalAmount", 100);
        map.put("paidAmount", 100);
        bankProperties.put("HAIERCFC#CH111#1", map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        result.setLoanNo("CH11");
        Map<String, String> repayExts = new HashMap<>();
        result.setRepayExts(repayExts);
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


        RepayResult repayResult = RepayResult.builder().repayAmount(100l).build();
        repayResult.setStatus(StatusEnum.SUCCESS);
        repayResult.setRetMsg("成功");
        repayResult.setOrderNo("CH111");
        RepayResult.RepayStagePlan repayStagePlan2 = new RepayResult.RepayStagePlan();
        repayStagePlan2.setStageRepayAmount(100);
        repayStagePlan2.setStageNo(2);
        repayStagePlan2.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan2.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan2.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan2.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan2.setRepaidTotalAmt(new BigDecimal(100));
        repayResult.setRepayStagePlanList(Arrays.asList(repayStagePlan,repayStagePlan2));
        when(fundGatewayAdaptor.sendMsg(anyString(), any(TransCodeEnum.class), anyString(), eq(RepayResult.class))).thenReturn(repayResult);
        service.doProcess(new ProcessContext<RepayResult>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public RepayResult getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayResult> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                BizFlowTask bizFlowTask = new BizFlowTask() {
                    @Override
                    public BizflowResp execute() {
                        return null;
                    }

                    @Override
                    public BizflowAllResp executeAll() {
                        return null;
                    }

                    @Override
                    public String getBizKey() {
                        return null;
                    }

                    @Override
                    public String getBizSerial() {
                        return null;
                    }

                    @Override
                    public Map<String, Object> getFacts() {
                        return null;
                    }

                    @Override
                    public Object getRequestParam() {
                        return null;
                    }

                    @Override
                    public void setRequestParam(Object o) {

                    }

                    @Override
                    public BizFlowFactory getBizFlowFactory() {
                        return null;
                    }

                    @Override
                    public ProcessContext<?> getProcessContext() {
                        return null;
                    }

                    @Override
                    public Date getNextHandleTime() {
                        return null;
                    }

                    @Override
                    public void setNextHandleTime(Date date) {

                    }

                    @Override
                    public Integer getHandledTimes() {
                        return 1;
                    }

                    @Override
                    public void cleanHandledTimes() {

                    }

                    @Override
                    public ProcessNode getProcessNode() {
                        return null;
                    }

                    @Override
                    public BizFlowStatus getBizFlowStatus() {
                        return null;
                    }

                    @Override
                    public void updateFlowInfoPaused() {

                    }

                    @Override
                    public void updateFlowInfoWait() {

                    }

                    @Override
                    public void updateFlowInfoCallback() {

                    }

                    @Override
                    public void updateFlowInfoSuccess() {

                    }

                    @Override
                    public void updateFlowInfoRunning() {

                    }

                    @Override
                    public void updateFlowInfoError() {

                    }

                    @Override
                    public boolean isStateful() {
                        return false;
                    }

                    @Override
                    public String getProcessExtraData() {
                        return null;
                    }

                    @Override
                    public void setProcessExtraData(String s) {

                    }

                    @Override
                    public String getVersionNo() {
                        return null;
                    }

                    @Override
                    public void setVersionNo(String s) {

                    }

                    @Override
                    public void setExceptionExecutedFlowNodeKeys(List<String> list) {

                    }

                    @Override
                    public List<String> getExceptionExecutedFlowNodeKeys() {
                        return null;
                    }

                    @Override
                    public void setValidateFlag(Boolean aBoolean) {

                    }

                    @Override
                    public Boolean getValidateFlag() {
                        return null;
                    }
                };
                return bizFlowTask;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        }, result);
    }
}