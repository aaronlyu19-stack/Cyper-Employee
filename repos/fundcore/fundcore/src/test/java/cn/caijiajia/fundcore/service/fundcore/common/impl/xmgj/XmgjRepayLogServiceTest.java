package cn.caijiajia.fundcore.service.fundcore.common.impl.xmgj;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

public class XmgjRepayLogServiceTest extends BaseMockTest {

    @InjectMocks
    private XmgjRepayLogService service;
    @Mock
    private RepayLogService repayLogService;

    @Test
    public void testUpdateStagePlanFundStatus() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("BL202011051000030");
        stagePlan.setId(1);
        stagePlan.setStageNo(3);
        stagePlan.setPrincipal(100);
        stagePlan.setTotalStage(3);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);

        RepayResult repayResult = RepayResult.builder().repayAmount(100l).build();
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .repayReq(RepayReq.builder().orderNo("BL202011051000030")
                        .stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stage(3).principal(100).totalStage(3).build())).build())
                .repayTrialResp(RepayTrialResp.builder().trialAmount(new BigDecimal("110")).build())
                .isMargin(true)
                .bizSerial("1111")
                .stageNoList(Arrays.asList(1))
                .orderNo("CH23456")
                .settle(true)
                .build();


        Mockito.doReturn(stagePlan).when(stagePlanService).getStagePlan(Mockito.any(),Mockito.anyInt());


        Mockito.doNothing().when(repayLogService).updateStagePlanFundStatus(any(),any());

        service.updateStagePlanFundStatus(repayResult,repayTransBo);

    }

    @Test
    public void testGetBank() {
        String bank = service.getBank();
        Assert.assertEquals(bank, BankEnum.XMGJBANK.toString());
    }
}