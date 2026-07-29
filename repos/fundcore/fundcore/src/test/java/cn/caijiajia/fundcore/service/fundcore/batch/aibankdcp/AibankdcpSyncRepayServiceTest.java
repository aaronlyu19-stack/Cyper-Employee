package cn.caijiajia.fundcore.service.fundcore.batch.aibankdcp;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.poi.ss.formula.functions.T;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AibankdcpSyncRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private AibankdcpSyncRepayService service;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private BankBizDecisionService bankBizDecisionService;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void getCount() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void handle() {

        DbKeyThreadlocalStore.setBankThreadLocal("AIBANKDCP");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFund("SRCBNAK");
        stagePlan.setStageNo(2);
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setTotalAmount(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        when(transLogService.getCommonSwitch()).thenReturn(true);
        TransLog transLog = new TransLog();
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));
        when(stagePlanService.isStagePlanFundPayOff(anyString(), anyList())).thenReturn(false);

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        Map<String, String> map = new HashMap<>();
        map.put(BankEnum.AIBANKDCP.name(), "bs_key");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(), anyString(), any(), any());
        service.handle(new Date(), 1, 10);
    }

    @Test
    public void createRepayBizFlowTask() {
    }

    @Test
    public void addTransLog() {
    }
}