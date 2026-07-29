package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class FundStandardOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    FundStandardOfflineRepayService service;
    @Mock
    private FundConfigService fundConfigService;
    @Mock
    private FundStandardRepayPushService fundStandardRepayPushService;

    @Test
    public void execute() {
        when(stagePlanService.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        when(stagePlanService.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.LENDING.name());
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        doNothing().when(fundStandardRepayPushService).pushOfflineRepay(any(),any());
        service.execute(new Date());
    }
}