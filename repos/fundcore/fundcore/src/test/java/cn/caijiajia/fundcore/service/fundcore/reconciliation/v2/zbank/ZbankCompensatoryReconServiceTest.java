package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zafr.ZafrRepayReconService;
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
import static org.mockito.Mockito.*;

public class ZbankCompensatoryReconServiceTest extends BaseMockTest {

    @InjectMocks
    ZbankCompensatoryReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    protected CreditLimitService creditLimitService;

    @Test
    public void testBankDropped() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setId(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setStageOrderNo("CH11");
        when(stagePlanMapper.selectOverdueList(any(), anyInt(), anyString(), anyString())).thenReturn(Arrays.asList(stagePlan));
        when(stagePlanMapper.selectByPrimaryKey(any())).thenReturn(stagePlan);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("SRCBANK");
        stageOrder.setUid("CH111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());
        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(), anyString(), anyString(), anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();

        service.bankDropped(reconCounts, new Date());
    }

    @Test
    public void testUpdateReconStatus() {
        Map<String, Object> map = new HashMap<>();

        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("repayNo", "1");
        bankData.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_DATE, "2020-11-12");
        jsonObject.put("repayMode", "N");
        jsonObject.put("loanNo", "loanNo");
        jsonObject.put("repayStage", 3);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setId(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setStageOrderNo("CH11");
        map.put(ReconConstants.STAGE_PLAN, stagePlan);

        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        doReturn(1).when(stageOrderService).updateOrderByOrderNo(any(), anyString());
        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("SRCBANK");
        stageOrder.setUid("CH111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(),anyString(),anyString(), anyString());

        service.updateReconStatus(map);
    }
}