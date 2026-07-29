package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank;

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
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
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

public class HtbankRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    HtbankRepayReconService service;
    @Mock
    protected CreditLimitService creditLimitService;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    private ReconciliationSummaryMapper reconciliationSummaryMapper;

    @Test
    public void testIsHbDropped() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setPrincipal(100);
        stagePlan1.setInterest(0);
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan, stagePlan1));

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);
        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(), anyString(), anyString(),anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        String str = "{\"reconType\":\"REPAY\",\"bankData\":{\"repayMode\":\"3\",\"transId\":\"BT2021011910000353-3\",\"actualRepaidFee\":0,\"actualRepaidPrincipal\":16605,\"actualRepaidPenalty\":0,\"stageOrder\":\"BT202101191000035\",\"actualRepaidInterest\":300,\"principal\":16605.00,\"reconType\":\"REPAY\",\"stage\":\"3\",\"transAmt\":16905.00,\"transDate\":\"20210922\",\"originData\":\"{\\\"accountDate\\\":\\\"20210921\\\",\\\"autoRepayInd\\\":\\\"0\\\",\\\"feeRepay\\\":\\\"0.00\\\",\\\"interestRepay\\\":\\\"3.00\\\",\\\"outerLoanId\\\":\\\"BT202101191000035\\\",\\\"outerTransactionId\\\":\\\"20210922015793161840749453397\\\",\\\"paymentChannel\\\":\\\"3\\\",\\\"penaltyRepay\\\":\\\"0.00\\\",\\\"principalRepay\\\":\\\"166.05\\\",\\\"scheduleNo\\\":\\\"3\\\",\\\"status\\\":\\\"1\\\",\\\"totalAmt\\\":\\\"169.05\\\",\\\"transactionDate\\\":\\\"20210922\\\",\\\"unionOrderId\\\":\\\"20210922035770216922848903794\\\"}\",\"transStatus\":\"SUCCESS\"}}";
        service.isHbDropped(JSON.parseObject(str), new ReconCounts());
    }


    @Test
    public void testIsHbDropped2() {

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setPrincipal(100);
        stagePlan1.setInterest(0);
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan1));

        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(), anyString(), anyString(),anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        String str = "{\"reconType\":\"REPAY\",\"bankData\":{\"repayMode\":\"1\",\"transId\":\"BT2021011910000353-3\",\"actualRepaidFee\":0,\"actualRepaidPrincipal\":16605,\"actualRepaidPenalty\":0,\"stageOrder\":\"BT202101191000035\",\"actualRepaidInterest\":300,\"principal\":16605.00,\"reconType\":\"REPAY\",\"stage\":\"3\",\"transAmt\":16905.00,\"transDate\":\"20210922\",\"originData\":\"{\\\"accountDate\\\":\\\"20210921\\\",\\\"autoRepayInd\\\":\\\"0\\\",\\\"feeRepay\\\":\\\"0.00\\\",\\\"interestRepay\\\":\\\"3.00\\\",\\\"outerLoanId\\\":\\\"BT202101191000035\\\",\\\"outerTransactionId\\\":\\\"20210922015793161840749453397\\\",\\\"paymentChannel\\\":\\\"3\\\",\\\"penaltyRepay\\\":\\\"0.00\\\",\\\"principalRepay\\\":\\\"166.05\\\",\\\"scheduleNo\\\":\\\"3\\\",\\\"status\\\":\\\"1\\\",\\\"totalAmt\\\":\\\"169.05\\\",\\\"transactionDate\\\":\\\"20210922\\\",\\\"unionOrderId\\\":\\\"20210922035770216922848903794\\\"}\",\"transStatus\":\"SUCCESS\"}}";
        service.isHbDropped(JSON.parseObject(str), new ReconCounts());

        TransLog transLog = new TransLog();
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        service.isHbDropped(JSON.parseObject(str), new ReconCounts());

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
        jsonObject.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.name());
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);

        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setActualAmount(100);
        map.put("stagePlan", Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.UNKNOWN.name());
        stageOrder.setAmount(1000);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
        doNothing().when(bankDockingProducer).sendProfitAccountTrade(any());
        doNothing().when(bankDockingProducer).sendCompensateIncomeMsg(any());
        service.compare(map, new ReconCounts());
    }

    @Test
    public void testBankDropped() {

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setPrincipal(100);
        stagePlan1.setInterest(0);
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setStageOrderNo("CH11");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan1));

        TransLog transLog = new TransLog();
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts, null);
    }

    @Test
    public void summaryRecon() {
        when(reconciliationSummaryMapper.insertSelective(any())).thenReturn(1);
        doNothing().when(bankDockingProducer).sendReconResult(any());
        service.summaryRecon(new ReconCounts(), new Date());
    }

}