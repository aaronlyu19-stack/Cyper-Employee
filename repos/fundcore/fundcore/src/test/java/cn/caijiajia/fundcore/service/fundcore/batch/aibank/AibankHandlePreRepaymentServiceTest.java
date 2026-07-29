package cn.caijiajia.fundcore.service.fundcore.batch.aibank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.aibank.AibankRepaySuccessMqService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AibankHandlePreRepaymentServiceTest extends BaseMockTest {

    @InjectMocks
    private AibankHandlePreRepaymentService service;
    @Mock
    private AibankRepaySuccessMqService aibankRepaySuccessMqService;

    @Test
    public void getCount() {
        DbKeyThreadlocalStore.setBankThreadLocal("SRCBANK");
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void handle() {
        DbKeyThreadlocalStore.setBankThreadLocal("SRCBANK");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH11111");
        stagePlan.setStageNo(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        doNothing().when(aibankRepaySuccessMqService).crtRepayTransLog(any(),any());
        doNothing().when(aibankRepaySuccessMqService).crtRepayBizFlowTask(any());
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
        service.handle(new Date(), 1, 10);
    }
}