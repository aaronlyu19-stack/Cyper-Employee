package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class XwyhHandleOverRepayStageTest extends BaseMockTest {

    @InjectMocks
    XwyhHandleOverRepayStage service;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void getCount() {
        when(stagePlanService.countOverdueRepayPlanByDate(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void handle() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        when(stagePlanService.getOverdueRepayPlanByLimit(any(), any(), any())).thenReturn(Arrays.asList(stagePlan));
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        Map<String, String> map = new HashMap<>();
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), "bs_key");
        when(configs.getPostLoanStatusBsKey()).thenReturn(map);

        Mockito.doNothing().when(bizFlowFactory).createBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.anyMap(), Mockito.any(RepayTransBo.class));
        service.handle(new Date(), 1, 10);
    }
}