package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;

/**
 * @author 胡彪
 * @date 2020-07-14
 */
public class XishbankRepayTrialServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankRepayTrialService xishbankRepayTrialService;
    @Mock
    private CommonRepayTrialService commonRepayTrialService;

    @Test
    public void testSuccess(){
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setPrincipal(1000);

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan1.setPrincipal(1000);
        Mockito.doReturn(Lists.newArrayList(stagePlan,stagePlan1)).when(stagePlanService).getStagePlanByStageOrderNo(Mockito.anyString());

        Mockito.doReturn(new StageOrder()).when(stageOrderService).getStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.doReturn(RepayTrialResp.builder().trialAmount(new BigDecimal(100)).status(StatusEnum.SUCCESS).build()).when(commonRepayTrialService).repayTrialV2(Mockito.any(RepayTransBo.class));
        Integer repayTrial = xishbankRepayTrialService.getRepayTrial("1");
        Mockito.verify(stageOrderService,Mockito.times(1)).getStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.verify(commonRepayTrialService,Mockito.times(1)).repayTrialV2(Mockito.any(RepayTransBo.class));
        Assert.assertEquals(repayTrial.intValue(),100);
    }

    @Test
    public void testFail(){

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setPrincipal(1000);

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan1.setPrincipal(1000);
        Mockito.doReturn(Lists.newArrayList(stagePlan,stagePlan1)).when(stagePlanService).getStagePlanByStageOrderNo(Mockito.anyString());

        Mockito.doReturn(new StageOrder()).when(stageOrderService).getStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.doReturn(null).when(commonRepayTrialService).repayTrialV2(Mockito.any(RepayTransBo.class));
        Integer repayTrial = xishbankRepayTrialService.getRepayTrial("1");
        Mockito.verify(stageOrderService,Mockito.times(1)).getStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.verify(commonRepayTrialService,Mockito.times(1)).repayTrialV2(Mockito.any(RepayTransBo.class));
        Assert.assertNull(repayTrial);
    }
}
