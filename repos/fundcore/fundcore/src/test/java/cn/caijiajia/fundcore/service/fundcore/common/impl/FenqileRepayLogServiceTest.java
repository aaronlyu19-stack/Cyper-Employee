package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class FenqileRepayLogServiceTest extends BaseMockTest {

    @InjectMocks
    FenqileRepayLogService service;

    @Test
    public void updateStagePlanFundStatus() {


        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bizSerial("CH1111")
                .repayReq(RepayReq.builder().orderNo("BL202011051000030")
                        .stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stage(3).principal(100).totalStage(3).build())).build())
                .repayTrialResp(RepayTrialResp.builder().trialAmount(new BigDecimal("110")).build())
                .isMargin(true)
                .bizSerial("1111")
                .stageNoList(Arrays.asList(1))
                .orderNo("CH23456")
                .settle(true)
                .build();


        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("BL202011051000030");
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalStage(3);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        Mockito.doReturn(stagePlan).when(stagePlanService).getStagePlan(Mockito.any(), Mockito.anyInt());

        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());

        RepayResult repayResult = RepayResult.builder().repayAmount(100l).build();
        repayResult.setStatus(StatusEnum.SUCCESS);
        repayResult.setRetMsg("成功");
        repayResult.setOrderNo("CH111");
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(3);
        repayStagePlan.setStageStatus(StagePlanStatusEnum.PAY_OFF.name());
        repayResult.setRepayStagePlanList(Arrays.asList(repayStagePlan));

        service.updateStagePlanFundStatus(repayResult, repayTransBo);


    }
}