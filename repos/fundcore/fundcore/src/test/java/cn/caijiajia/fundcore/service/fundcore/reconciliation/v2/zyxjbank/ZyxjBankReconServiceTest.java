package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zyxjbank;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zyxj.ZyxjRepayReconService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ZyxjBankReconServiceTest extends BaseMockTest {

    @InjectMocks
    ZyxjBankReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;

    @Test
    public void isHbDropped() {

        when(transLogService.getCommonSwitch()).thenReturn(true);

        TransLog transLog = new TransLog();
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        transLog.setBeginStage(3);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setTotalAmount(100);
        stagePlan.setStageOrderNo("CH11");
        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNo(any(), anyString(), anyInt());
        doReturn(1).when(stageOrderService).updateOrderByOrderNo(any(), anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 90);
        jsonObject.put(ReconConstants.STAGE_ORDER, "HC111");
        jsonObject.put(ReconConstants.STAGE, "3");
        jsonObject.put(ReconConstants.TRANS_DATE, "2022-02-01");
        jsonObject.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.name());
        jsonObject.put("principalRepay", 100);
        jsonObject.put("repayNo", "CH111");
        jsonObject.put("repayMode", "E");
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        service.isHbDropped(map, new ReconCounts());

    }

    @Test
    public void isHbDropped1() {

        when(transLogService.getCommonSwitch()).thenReturn(true);

        TransLog transLog = new TransLog();
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        transLog.setBeginStage(2);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(2);
        stagePlan.setTotalStage(3);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setStageOrderNo("CH11");
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(3);
        stagePlan1.setTotalStage(3);
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setTotalAmount(100);
        stagePlan1.setPrincipal(100);
        stagePlan1.setStageOrderNo("CH11");
        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan,stagePlan1));
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNo(any(), anyString(), anyInt());
        doReturn(1).when(stageOrderService).updateOrderByOrderNo(any(), anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 200);
        jsonObject.put(ReconConstants.STAGE_ORDER, "HC111");
        jsonObject.put(ReconConstants.STAGE, "3");
        jsonObject.put(ReconConstants.TRANS_DATE, "2022-02-01");
        jsonObject.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.name());
        jsonObject.put("principalRepay", 100);
        jsonObject.put("repayNo", "CH111");
        jsonObject.put("repayMode", "E");
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        service.isHbDropped(map, new ReconCounts());

    }

    @Test
    public void bankDropped() {

        when(transLogService.getCommonSwitch()).thenReturn(true);

        TransLog transLog = new TransLog();
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        transLog.setBeginStage(2);
        transLog.setEndStage(3);
        transLog.setStageOrderNo("CH111");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        stagePlan.setTotalAmount(100);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNo(any(), anyString(), anyInt());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
        service.bankDropped(new ReconCounts(), new Date());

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
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        service.updateReconStatus(map);
    }
}