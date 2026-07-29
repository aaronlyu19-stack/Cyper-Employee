package cn.caijiajia.fundcore.service.individuation.repay.dxalbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.datahub.DefaultDatahubMapper;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.AbstractClearingRepayHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class DxalBankRepaySuccessProcessTest extends BaseMockTest {

    @InjectMocks
    DxalBankRepaySuccessProcess service;
    @Mock
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Mock
    private RepayDetailLogService repayDetailLogService;
    @Mock
    private DefaultDatahubMapper defaultDatahubMapper;
    @Mock
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Mock
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;
    @Mock
    private BankDockingProducer bankDockingProducer;

    @Test
    public void doProcessAction() {
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayReq.setOrderNo("CH111");
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setTotalStage(3);
        stagePlanBo.setStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal(100));
        repayTrialResp.setTotalAmt(new BigDecimal(100));
        repayTransBo.setRepayTrialResp(repayTrialResp);
        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        repayTransBo.setRepayResult(result);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("repayType", "REPAY_MULTI_OVERDUE");
        repayTransBo.setDataJson(jsonObject);
        repayTransBo.setIsMargin(true);

        TransLog transLog = new TransLog();
        transLog.setTransType(TransType.INCOME.name());
        transLog.setEndStage(3);
        transLog.setBeginStage(1);
        transLog.setSubTransType("ONLINE");
        when(transLogService.selectTransLogByBizSerial(anyString())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalStage(3);
        when(stagePlanService.getStagePlans(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);
        RepayDetailLogWithBLOBs repayDetailLogWithBLOBs = new RepayDetailLogWithBLOBs();
        repayDetailLogWithBLOBs.setRealRepayAmount(100);
        repayDetailLogWithBLOBs.setRepayAmount(100);
        repayDetailLogWithBLOBs.setPrinciple(100);
        repayDetailLogWithBLOBs.setInterest(0);
        repayDetailLogWithBLOBs.setWarrantyFee(0);
        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        repayDetailLogWithBLOBs.setRsvTxt1(JSON.toJSONString(notifyPlan));
        when(repayDetailLogService.queryRepayDetailsWithBLOBS(anyString(), anyList())).thenReturn(Arrays.asList(repayDetailLogWithBLOBs));

        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });

        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(transLogService).insertTransLog(any());
        doNothing().when(fundStrandIncomeNotifyPushService).runProcess(any(), anyBoolean());
        doNothing().when(fundStrandIncomeNotifyPushService).pushIncomeNotify(any(), anyBoolean());

        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(transLog);

        doNothing().when(bankDockingProducer).sendRepayResultMsg(any());

        Map<String, List<String>> workDayConfList = new HashMap<>();
        when(configs.getWorkDayConfList()).thenReturn(workDayConfList);

        when(defaultDatahubMapper.selectCurDayIsWorkDay(anyString())).thenReturn("1");

        doNothing().when(clearingRepayReconAgentAdapter).handleMargin(any(), any());
        service.doProcessAction(new ProcessContext<RepayTransBo>() {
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
            public RepayTransBo getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayTransBo> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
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
        }, repayTransBo);
    }

    @Test
    public void doProcessAction2() {
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayReq.setOrderNo("CH111");
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setTotalStage(3);
        stagePlanBo.setStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal(100));
        repayTrialResp.setTotalAmt(new BigDecimal(100));
        repayTransBo.setRepayTrialResp(repayTrialResp);
        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        repayTransBo.setRepayResult(result);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("repayType", "REPAY_SETTLE");
        repayTransBo.setDataJson(jsonObject);
        repayTransBo.setIsMargin(true);

        TransLog transLog = new TransLog();
        transLog.setTransType(TransType.INCOME.name());
        transLog.setEndStage(3);
        transLog.setBeginStage(1);
        transLog.setSubTransType("OFFLINE");
        when(transLogService.selectTransLogByBizSerial(anyString())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalStage(3);
        when(stagePlanService.getStagePlans(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);
        RepayDetailLogWithBLOBs repayDetailLogWithBLOBs = new RepayDetailLogWithBLOBs();
        repayDetailLogWithBLOBs.setRealRepayAmount(100);
        repayDetailLogWithBLOBs.setRepayAmount(100);
        repayDetailLogWithBLOBs.setPrinciple(100);
        repayDetailLogWithBLOBs.setInterest(0);
        repayDetailLogWithBLOBs.setWarrantyFee(0);
        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setSchdPrinciple(100);
        notifyPlan.setSchdFee(10);
        repayDetailLogWithBLOBs.setRsvTxt1(JSON.toJSONString(notifyPlan));
        when(repayDetailLogService.queryRepayDetailsWithBLOBS(anyString(), anyList())).thenReturn(Arrays.asList(repayDetailLogWithBLOBs));

        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });

        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(transLogService).insertTransLog(any());
        doNothing().when(fundStrandIncomeNotifyPushService).runProcess(any(), anyBoolean());
        doNothing().when(fundStrandIncomeNotifyPushService).pushIncomeNotify(any(), anyBoolean());

        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(transLog);

        doNothing().when(bankDockingProducer).sendRepayResultMsg(any());

        Map<String, List<String>> workDayConfList = new HashMap<>();
        when(configs.getWorkDayConfList()).thenReturn(workDayConfList);

        when(defaultDatahubMapper.selectCurDayIsWorkDay(anyString())).thenReturn("1");

        doNothing().when(clearingRepayReconAgentAdapter).handleMargin(any(), any());
        service.doProcessAction(new ProcessContext<RepayTransBo>() {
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
            public RepayTransBo getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayTransBo> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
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
        }, repayTransBo);
    }

    @Test
    public void doProcessAction3() {
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayReq.setOrderNo("CH111");
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setTotalStage(3);
        stagePlanBo.setStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal(100));
        repayTrialResp.setTotalAmt(new BigDecimal(100));
        repayTransBo.setRepayTrialResp(repayTrialResp);
        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        repayTransBo.setRepayResult(result);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("repayType", "REPAY");
        repayTransBo.setDataJson(jsonObject);
        repayTransBo.setIsMargin(true);

        TransLog transLog = new TransLog();
        transLog.setTransType(TransType.INCOME.name());
        transLog.setEndStage(3);
        transLog.setBeginStage(1);
        transLog.setSubTransType("OFFLINE");
        when(transLogService.selectTransLogByBizSerial(anyString())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalStage(3);
        when(stagePlanService.getStagePlans(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);
        RepayDetailLogWithBLOBs repayDetailLogWithBLOBs = new RepayDetailLogWithBLOBs();
        repayDetailLogWithBLOBs.setRealRepayAmount(100);
        repayDetailLogWithBLOBs.setRepayAmount(100);
        repayDetailLogWithBLOBs.setPrinciple(100);
        repayDetailLogWithBLOBs.setInterest(0);
        repayDetailLogWithBLOBs.setWarrantyFee(0);
        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setSchdPrinciple(100);
        notifyPlan.setSchdFee(10);
        repayDetailLogWithBLOBs.setRsvTxt1(JSON.toJSONString(notifyPlan));
        when(repayDetailLogService.queryRepayDetailsWithBLOBS(anyString(), anyList())).thenReturn(Arrays.asList(repayDetailLogWithBLOBs));

        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });

        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(transLogService).insertTransLog(any());
        doNothing().when(fundStrandIncomeNotifyPushService).runProcess(any(), anyBoolean());
        doNothing().when(fundStrandIncomeNotifyPushService).pushIncomeNotify(any(), anyBoolean());

        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(transLog);

        doNothing().when(bankDockingProducer).sendRepayResultMsg(any());

        Map<String, List<String>> workDayConfList = new HashMap<>();
        when(configs.getWorkDayConfList()).thenReturn(workDayConfList);

        when(defaultDatahubMapper.selectCurDayIsWorkDay(anyString())).thenReturn("1");

        doNothing().when(clearingRepayReconAgentAdapter).handleMargin(any(), any());
        service.doProcessAction(new ProcessContext<RepayTransBo>() {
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
            public RepayTransBo getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayTransBo> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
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
        }, repayTransBo);
    }


    @Test
    public void getName() {
    }
}