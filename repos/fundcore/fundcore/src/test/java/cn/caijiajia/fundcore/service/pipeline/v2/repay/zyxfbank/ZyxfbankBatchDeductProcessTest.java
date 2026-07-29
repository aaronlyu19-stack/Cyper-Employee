package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.feign.repayengine.RepayEngineFeignClient;
import cn.caijiajia.fundcore.service.fundcore.common.impl.ZyxfbankRepayLogService;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZyxfbankBatchDeductProcessTest extends BaseMockTest {

    @InjectMocks
    ZyxfbankBatchDeductProcess service;
    @Mock
    private RepayEngineFeignClient repayEngineFeignClient;
    @Mock
    ZyxfbankRepayLogService repayLogService;

    @Test
    public void doProcess() {
        RepayResult repayResult = new RepayResult();
        repayResult.setBank("ZYXFBANK");
        repayResult.setLoanNo("CH1111");
        repayResult.setRepayNo("CH1111");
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

        TransLog transLog = new TransLog();
        transLog.setBeginStage(1);
        transLog.setEndStage(2);
        transLog.setSerialNo("11");
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH111");
        transLog.setCreatedAt(new Date());
        transLog.setBizSerial("CH111");
        transLog.setBank("ZYXFBANK");
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("setRepayInfo", "T");
        map.put(repayResult.getLoanNo(), JSON.toJSONString(repayStagePlan1));
        bankProperties.put(repayResult.getBank(), map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        RepayApplySubmitResp repayApplySubmitResp = new RepayApplySubmitResp();
        repayApplySubmitResp.setStatus(RepayStatus.SUCCESS);
        when(repayEngineFeignClient.repayApply(any())).thenReturn(repayApplySubmitResp);

        doNothing().when(repayLogService).updateInfoByBatchAfter(anyString(), anyString(), anyString(), any());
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
                return "CH111";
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