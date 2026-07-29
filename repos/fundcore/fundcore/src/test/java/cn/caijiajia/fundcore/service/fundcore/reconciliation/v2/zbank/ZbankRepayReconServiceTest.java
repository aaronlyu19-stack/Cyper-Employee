package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ZbankRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    ZbankRepayReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    protected CreditLimitService creditLimitService;

    @Test
    public void testBankDropped() {

        TransLog transLog = new TransLog();
        transLog.setBeginStage(3);
        transLog.setEndStage(3);
        transLog.setAmount(100);
        transLog.setStageOrderNo("CH11");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(3);
        stagePlan.setTotalStage(3);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setId(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setStageOrderNo("CH11");
        when(stagePlanService.getStagePlanByStage(anyString(), anyInt())).thenReturn(stagePlan);

        when(reconciliationDifLogMapper.insert(any())).thenReturn(1);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        doNothing().when(bankDockingProducer).sendReconDiffInfo(any());
        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());
        doNothing().when(creditLimitService).updateCreditLimitByEventListener(anyString(), anyString(), anyString(), anyString());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        ReconCounts reconCounts = new ReconCounts();

        service.bankDropped(reconCounts, new Date());
    }
}