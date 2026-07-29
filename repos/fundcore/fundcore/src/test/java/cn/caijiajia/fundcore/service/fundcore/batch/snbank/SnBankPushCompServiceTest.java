package cn.caijiajia.fundcore.service.fundcore.batch.snbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class SnBankPushCompServiceTest extends BaseMockTest {

    @InjectMocks
    private SnBankPushCompService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private FundConfigService fundConfigService;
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
        stagePlan.setStageNo(1);
        stagePlan.setStageOrderNo("CH111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        when(transLogMapper.selectByExample(any())).thenReturn(null);

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        when(transLogMapper.insertSelective(any())).thenReturn(1);

        Map<String, String> bizKeyMap = new HashMap<>();
        when(repayConfigs.getRepayBizkey()).thenReturn(bizKeyMap);
        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());
        service.execute(new Date());
    }

    @Test
    public void handle() {
    }

    @Test
    public void limit() {
    }
}