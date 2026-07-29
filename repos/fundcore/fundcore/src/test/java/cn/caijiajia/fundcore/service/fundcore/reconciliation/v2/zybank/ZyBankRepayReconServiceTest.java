package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zybank;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationContext;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZyBankRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    ZyBankRepayReconService service;
    @Mock
    private ApplicationContext applicationContext;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;


    @Test
    public void reconciliation() {
    }

    @Test
    public void isHbDropped() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        stageOrder.setFund("ZYBANK");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        when(stagePlanService.getStagePlansBetween(anyString(), anyInt(), anyInt())).thenReturn(Arrays.asList(stagePlan));

        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        doNothing().when(applicationContext).publishEvent(any());

        Map<String, Integer> fundcoreRepayGracePeriod = new HashMap<>();
        fundcoreRepayGracePeriod.put(BankEnum.ZYBANK.name(), 0);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);
        when(configs.getFundcoreRepayMaxCompensateDay()).thenReturn(fundcoreRepayGracePeriod);

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);


        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);

        service.isHbDropped(map, new ReconCounts());
    }


    @Test
    public void isHbDropped2() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(3);
        stageOrder.setFund("ZYBANK");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(1);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalAmount(100);
        stagePlan.setRepayDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(any(), anyInt())).thenReturn(stagePlan);

        when(stagePlanService.getStagePlansBetween(anyString(), anyInt(), anyInt())).thenReturn(Arrays.asList(stagePlan));

        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        doNothing().when(applicationContext).publishEvent(any());

        Map<String, Integer> fundcoreRepayGracePeriod = new HashMap<>();
        fundcoreRepayGracePeriod.put(BankEnum.ZYBANK.name(), 0);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);
        when(configs.getFundcoreRepayMaxCompensateDay()).thenReturn(fundcoreRepayGracePeriod);

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        when(stageOrderService.updateOrderByOrderNo(any(), anyString())).thenReturn(1);


        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "S");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);

        service.isHbDropped(map, new ReconCounts());
    }


    @Test
    public void compareRepay() {
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "S");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);
        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        service.compareRepay(map);
    }

    @Test
    public void compareRepay2() {
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "S");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);
        TransLog transLog = new TransLog();
        transLog.setMerchDate(DateUtils.stringToDate("2022-02-02", DateStyle.YYYY_MM_DD));
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH111");
        transLog.setTransType("REPAY");
        transLog.setReconState("UNRECON");
        transLog.setResult("SUCCESS");
        transLog.setAmount(100);
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        service.compareRepay(map);
    }

    @Test
    public void differentData() {
    }

    @Test
    public void bankDropped() {

        TransLog transLog = new TransLog();
        transLog.setAmount(100);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();
        service.bankDropped(reconCounts, new Date());
    }
}