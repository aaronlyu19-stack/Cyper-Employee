package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.OrderPayOffProducer;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ComLightFundOperatorDataServiceTest extends BaseMockTest {

    @Mock
    private OrderPayOffProducer orderPayOffProducer;
    @InjectMocks
    ComLightFundOperatorDataService service;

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
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        stageOrder.setId(1);
        stageOrder.setTotalStage(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(orderPayOffProducer.sendOrderPayOffMessage(anyString())).thenReturn(true);

        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(3);
        repayPlan.setPaidAmount(100);
        assetPlans.add(repayPlan);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(3);
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));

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
        stagePlanBo.setStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal(100));
        repayTrialResp.setTotalAmt(new BigDecimal(100));
        repayTransBo.setRepayTrialResp(repayTrialResp);
        repayTransBo.setRepayResult(result);

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        repayTransBo.setResultMap(resultMap);
        service.updateStagePlanFundStatus(result, repayTransBo);
    }
}