package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class BuybackReconServiceTest extends BaseMockTest {

    @InjectMocks
    BuybackReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationSummaryMapper reconciliationSummaryMapper;

    @Test
    public void isHbDropped() {

        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(new StageOrder());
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
    public void compare() {
    }

    @Test
    public void testUpdateReconStatus() {
        Map<String, Object> map = new HashMap<>();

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
        map.put(ReconConstants.BANK_DATA, jsonObject);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setTotalStage(3);
        stageOrder.setStageOrderNo("CH11");

        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalAmount(100);
        when(stagePlanService.listByCondition(any())).thenReturn(Arrays.asList(stagePlan));

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        doNothing().when(bankDockingProducer).sendProfitAccountTrade(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());
        service.updateReconStatus(map);
    }


    @Test
    public void summaryRecon() {
        when(reconciliationSummaryMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconResult(any());
        service.summaryRecon(new ReconCounts(), new Date());
    }
}