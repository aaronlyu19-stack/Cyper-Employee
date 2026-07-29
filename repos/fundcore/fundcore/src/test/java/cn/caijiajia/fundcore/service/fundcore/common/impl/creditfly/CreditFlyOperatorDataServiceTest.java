package cn.caijiajia.fundcore.service.fundcore.common.impl.creditfly;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.OrderPayOffProducer;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class CreditFlyOperatorDataServiceTest extends BaseMockTest {

    @InjectMocks
    CreditFlyOperatorDataService service;
    @Mock
    private OrderPayOffProducer orderPayOffProducer;
    @Mock
    private CommonOrderQueryService commonOrderQueryService;

    @Test
    public void updateStagePlanFundStatus() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlans(anyList())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(3);
        repayPlan.setPaidAmount(100);
        assetPlans.add(repayPlan);
        when(commonOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(RepayPlanStoreResult.builder().plans(assetPlans).build());

        when(orderPayOffProducer.sendOrderPayOffMessage(anyString())).thenReturn(true);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayReq.setOrderNo("CH111");
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setTotalStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal(100));
        repayTransBo.setRepayTrialResp(repayTrialResp);
        service.updateStagePlanFundStatus(result, repayTransBo);
    }

    @Test
    public void updateStagePlanFundStatus2() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlans(anyList())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(3);
        repayPlan.setPaidAmount(100);
        assetPlans.add(repayPlan);
        when(commonOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(RepayPlanStoreResult.builder().plans(assetPlans).build());

        when(orderPayOffProducer.sendOrderPayOffMessage(anyString())).thenReturn(true);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(false);
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayReq.setOrderNo("CH111");
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setStage(3);
        stagePlanBo.setTotalStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal(100));
        repayTransBo.setRepayTrialResp(repayTrialResp);
        service.updateStagePlanFundStatus(result, repayTransBo);
    }
}