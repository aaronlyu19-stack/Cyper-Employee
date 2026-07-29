package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationContext;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

public class CommonRepayCheckServiceImplTest extends BaseMockTest {
    @InjectMocks
    private CommonRepayCheckServiceImpl service;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private StageService stageService;
    @Mock
    private StagePlanService stagePlanService;
    @Mock
    private ApplicationContext applicationContext;

    @Test
    public void testCheck() {
        String bank = "bank";
        List<RepayReq.StagePlanBo> plans = Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("orderNo").build());
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlans.add(stagePlan);
        when(stagePlanService.getStagePlansByOrderNoAndStageNo(plans)).thenReturn(stagePlans);

        try {
            service.check(bank,plans);
        }catch (Exception e){
        }

        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder().stageOrderNo("orderNo").build();
        plans.add(stagePlanBo);
        when(stageService.queryStageOrderByStageOrderNo(anyString())).thenReturn(null);
        try {
            service.check(bank,plans);
        }catch (Exception e){
        }

        when(stageService.queryStageOrderByStageOrderNo("orderNo")).thenReturn(new StageOrder());
        try {
            service.check(bank,plans);
        }catch (Exception e){
        }

        stagePlans.add(new StagePlan());
        when(stageService.queryStageOrderByStageOrderNo("orderNo")).thenReturn(new StageOrder());
        try {
            service.check(bank,plans);
        }catch (Exception e){
        }
    }

}