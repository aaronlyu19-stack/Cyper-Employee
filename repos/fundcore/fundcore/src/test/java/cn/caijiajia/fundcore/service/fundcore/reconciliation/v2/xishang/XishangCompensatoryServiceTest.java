package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishang;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankCompensateService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.snbank.SnbankCompensatoryService;
import cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl.SnbankCompensatoryAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl.XishangCompensatoryAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class XishangCompensatoryServiceTest extends BaseMockTest {

    @InjectMocks
    XishangCompensatoryService service;
    @Mock
    private HtbankCompensateService compensateService;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private XishangCompensatoryAnalysisService compensatoryAnalysisService;
    @Mock
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Test
    public void executeInternal() {

        when(compensateService.findReconFile(anyString(), anyString())).thenReturn("");
        RepayReconInfo repayReconInfo = new RepayReconInfo();
        repayReconInfo.setTransStatus(TransResultStatus.SUCCESS);
        repayReconInfo.setTransId("CH11");
        repayReconInfo.setStage("1");
        repayReconInfo.setTransDate("2022-02-01");
        repayReconInfo.setTotalAmount(BigDecimal.ONE);
        when(compensatoryAnalysisService.parseFile(anyString(), anyString())).thenReturn(Arrays.asList(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo))));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setStageOrderNo("CH11");
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(clearingRepayReconAgentAdapter).handle(any());
        doNothing().when(bankDockingProducer).sendProfitAccountTrade(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());

        service.executeInternal("");

    }
}