package cn.caijiajia.fundcore.service.fundcore.common.impl.xishang;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XishangRepaySuccessServiceTest extends BaseMockTest {

    @InjectMocks
    XishangRepaySuccessService service;

    @Test
    public void updateStagePlanFundStatus() {

        doNothing().when(stagePlanService).updateStagePlanSelective(any(), any());
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setPlanNos(Arrays.asList(3));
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

        service.updateStagePlanFundStatus(result,repayTransBo);
    }
}