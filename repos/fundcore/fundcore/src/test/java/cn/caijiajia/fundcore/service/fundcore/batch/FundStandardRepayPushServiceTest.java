package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class FundStandardRepayPushServiceTest extends BaseMockTest {

    @InjectMocks
    FundStandardRepayPushService service;
    @Mock
    private LoanIncomeInfoService loanIncomeInfoService;
    @Mock
    private BankBizDecisionService bankBizDecisionService;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void pushOfflineRepay() {
        LoanIncomeInfoLog loanIncomeInfoLog = new LoanIncomeInfoLog();
        loanIncomeInfoLog.setBizSeiral("CH1112");
        when(loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(anyString(), anyInt())).thenReturn(Arrays.asList(loanIncomeInfoLog));

        TransLog transLog = new TransLog();
        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(transLog);

        doNothing().when(transLogService).insertSelective(any());

        Map<String, String> map = new HashMap<>();
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), "bs_key");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),anyMap(),anyString());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1112");
        stagePlan.setStageNo(1);

        StageOrder stageOrder = new StageOrder();
        service.pushOfflineRepay(stagePlan,stageOrder);
    }
}