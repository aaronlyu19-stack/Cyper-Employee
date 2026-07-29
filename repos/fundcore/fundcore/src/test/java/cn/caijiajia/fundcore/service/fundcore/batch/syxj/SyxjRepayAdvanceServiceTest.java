package cn.caijiajia.fundcore.service.fundcore.batch.syxj;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SyxjRepayAdvanceServiceTest extends BaseMockTest {

    @InjectMocks
    SyxjRepayAdvanceService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private BankBizDecisionService bankBizDecisionService;

    @Test
    public void getCount() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void execute() {

        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stageOrder.setFund(BankEnum.SRCBANK.name());
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object>  map = new HashMap<>();
        map.put("offLineBskey", "bs_ket");
        bankProperties.put(stageOrder.getFund(), map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        doNothing().when(bizFlowFactory).runBizFlow(anyString(),anyString(),anyString(),anyMap(),anyString());
        service.execute(new Date());

    }
}