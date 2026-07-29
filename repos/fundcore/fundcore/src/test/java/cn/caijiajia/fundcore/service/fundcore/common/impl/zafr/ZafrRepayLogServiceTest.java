package cn.caijiajia.fundcore.service.fundcore.common.impl.zafr;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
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
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ZafrRepayLogServiceTest extends BaseMockTest {

    @InjectMocks
    ZafrRepayLogService service;

    @Test
    public void updateStagePlanFundStatus() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("BL202011051000030");
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalStage(3);

        RepayResult repayResult = RepayResult.builder().repayAmount(100l).build();
        repayResult.setStatus(StatusEnum.SUCCESS);
        repayResult.setRetMsg("成功");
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

        Mockito.doReturn(stagePlan).when(stagePlanService).getStagePlan(Mockito.any(),Mockito.anyInt());

        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());

        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayResult.setRepayStagePlanList(Arrays.asList(repayStagePlan));

        service.updateStagePlanFundStatus(repayResult,repayTransBo);

    }

    @Test
    public void updateTransLogByDeduct() {
        RepayResult repayResult = RepayResult.builder().repayAmount(100l).build();
        repayResult.setStatus(StatusEnum.SUCCESS);
        repayResult.setRetMsg("成功");
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(3);
        repayResult.setRepayStagePlanList(Arrays.asList(repayStagePlan));


        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
        stageOrder.setTotalStage(3);

        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());
        doNothing().when(stagePlanService).updatePlanByOrderNoAndStageNoList(any(),anyString(),anyList());
        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());


        service.updateTransLogByDeduct(repayResult, stageOrder, "111", "111");
    }
}