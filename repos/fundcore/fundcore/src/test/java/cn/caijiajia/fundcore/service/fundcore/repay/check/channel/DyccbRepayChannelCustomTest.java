package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class DyccbRepayChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private DyccbRepayChannelCustom dyccbRepayChannelCustom;


    @Test
    public void testGetBank() {
        BankEnum bank = dyccbRepayChannelCustom.getBank();
        Assert.assertEquals(bank, BankEnum.DYCCB);
    }

    @Test
    public void testGetRepayChannelPayment() {
        Map hashMap = new HashMap();
        hashMap.put("DYCCB ",1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-2));
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyList());

        PreRepayReq preRepayReq = PreRepayReq.builder().bank("DYCCB").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().build())).build();


        RepayChannelEnum repayChannel = dyccbRepayChannelCustom.getRepayChannel(preRepayReq, new HashMap<>());
        Assert.assertEquals(repayChannel,RepayChannelEnum.PAYMENT);
        Mockito.verify(configs,Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService,Mockito.times(1)).getStagePlans(Mockito.anyList());
    }

    @Test
    public void testGetRepayChannelXishbank() {
        Map hashMap = new HashMap();
        hashMap.put("DYCCB",1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(new Date());
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyList());

        PreRepayReq preRepayReq = PreRepayReq.builder().bank("DYCCB").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().build())).build();


        RepayChannelEnum repayChannel = dyccbRepayChannelCustom.getRepayChannel(preRepayReq, new HashMap<>());
        Assert.assertEquals(repayChannel,RepayChannelEnum.DYCCB);
        Mockito.verify(configs,Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService,Mockito.times(1)).getStagePlans(Mockito.anyList());
    }


}
