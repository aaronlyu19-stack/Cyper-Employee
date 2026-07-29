package cn.caijiajia.fundcore.service.fundcore.common.impl.citiccfc.zsph;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class CiticcfcZsphRepaySuccessServiceTest extends BaseMockTest {

    @InjectMocks
    CiticcfcZsphRepaySuccessService service;

    @Test
    public void updateStagePlanFundStatus() {

        TransLog transLog = new TransLog();
        transLog.setAmount(100);
        when(transLogService.findTransLogByBizSerial(any())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        when(stagePlanService.getStagePlansByOrderNoAndStageNo(anyList(), anyString())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setSettle(false);
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayTransBo.setRepayReq(repayReq);

        service.updateStagePlanFundStatus(result, repayTransBo);

    }

    @Test
    public void updateStagePlanFundStatus2() {

        TransLog transLog = new TransLog();
        transLog.setAmount(100);
        when(transLogService.findTransLogByBizSerial(any())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);
        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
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
}