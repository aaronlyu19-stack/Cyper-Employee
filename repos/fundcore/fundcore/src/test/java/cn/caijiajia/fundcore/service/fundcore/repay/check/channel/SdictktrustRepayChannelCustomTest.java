package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class SdictktrustRepayChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private SdictktrustRepayChannelCustom custom;

    @Test
    public void testGetRepayChannel() {
        List<StagePlan> targetStagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
        stagePlan.setStagePlanNo("est");
        targetStagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder().stageOrderNo("est").build();
        stagePlans.add(stagePlanBo);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("SDICTKTRUST11");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(stagePlanService.getStagePlanByStageOrderNo("est")).thenReturn(targetStagePlans);

        PreRepayReq preRepayReq = PreRepayReq.builder().bank("XISHBANK").stagePlans(stagePlans).build();
        custom.getRepayChannel(preRepayReq, new HashMap<>());

    }
}