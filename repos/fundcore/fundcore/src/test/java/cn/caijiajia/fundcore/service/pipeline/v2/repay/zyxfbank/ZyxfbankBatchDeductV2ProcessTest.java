package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.repayengine.RepayEngineFeignClient;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank.ZyxfbankBatchDeductV2Process.REPET_APPLY_CODE;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZyxfbankBatchDeductV2ProcessTest extends BaseMockTest {

    @InjectMocks
    ZyxfbankBatchDeductV2Process service;
    @Mock
    private RepayEngineFeignClient repayEngineFeignClient;

    @Test
    public void doProcess() {

        RepayResult repayResult = new RepayResult();
        repayResult.setBank("ZYXFBANK");
        repayResult.setLoanNo("CH1111");
        repayResult.setPlanNos(Arrays.asList(1));
        repayResult.setRepayAmount(100L);
        List<RepayResult.RepayStagePlan> repayStagePlanList = new ArrayList<>();
        RepayResult.RepayStagePlan repayStagePlan1 = new RepayResult.RepayStagePlan();
        repayStagePlan1.setStageNo(1);
        repayStagePlan1.setStageRepayAmount(100);
        repayStagePlan1.setStageRepayPrinciple(100);
        repayStagePlan1.setStageRepayPenalty(0);
        repayStagePlan1.setStageRepayInterest(0);
        repayStagePlan1.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan1.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan1.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan1.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan1.setRepaidTotalAmt(new BigDecimal(100));
        repayStagePlanList.add(repayStagePlan1);
        repayResult.setRepayStagePlanList(repayStagePlanList);
        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("setRepayInfo", "T");
        map.put("multiterm", "N");
        map.put(repayResult.getLoanNo(), JSON.toJSONString(repayStagePlan1));
        bankProperties.put(repayResult.getBank(), map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(PlanStatusEnum.LENDING.name());
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        RepayApplySubmitResp repayApplySubmitResp = new RepayApplySubmitResp();
        repayApplySubmitResp.setStatus(RepayStatus.SUCCESS);
        when(repayEngineFeignClient.repayApply(any())).thenReturn(repayApplySubmitResp);

        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());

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
        }, repayResult);
    }

    @Test
    public void doProcess2() {

        RepayResult repayResult = new RepayResult();
        repayResult.setBank("ZYXFBANK");
        repayResult.setLoanNo("CH1111");
        repayResult.setPlanNos(Arrays.asList(1));
        repayResult.setRepayAmount(100L);
        List<RepayResult.RepayStagePlan> repayStagePlanList = new ArrayList<>();
        RepayResult.RepayStagePlan repayStagePlan1 = new RepayResult.RepayStagePlan();
        repayStagePlan1.setStageNo(1);
        repayStagePlan1.setStageRepayAmount(100);
        repayStagePlan1.setStageRepayPrinciple(100);
        repayStagePlan1.setStageRepayPenalty(0);
        repayStagePlan1.setStageRepayInterest(0);
        repayStagePlan1.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan1.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan1.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan1.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan1.setRepaidTotalAmt(new BigDecimal(100));
        repayStagePlanList.add(repayStagePlan1);
        repayResult.setRepayStagePlanList(repayStagePlanList);
        Map<String, String> repayExts = new HashMap<>();
        repayExts.put("loanSts", "SETL");
        repayResult.setRepayExts(repayExts);

        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("setRepayInfo", "T");
        map.put("multiterm", "T");
        map.put(repayResult.getLoanNo(), JSON.toJSONString(repayResult));
        bankProperties.put(repayResult.getBank(), map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(PlanStatusEnum.LENDING.name());
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        stagePlan1.setFundStatus(PlanStatusEnum.LENDING.name());
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan,stagePlan1));

        RepayApplySubmitResp repayApplySubmitResp = new RepayApplySubmitResp();
        repayApplySubmitResp.setStatus(RepayStatus.FAILURE);
        repayApplySubmitResp.setCode(REPET_APPLY_CODE);
        when(repayEngineFeignClient.repayApply(any())).thenReturn(repayApplySubmitResp);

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
        }, repayResult);
    }
}