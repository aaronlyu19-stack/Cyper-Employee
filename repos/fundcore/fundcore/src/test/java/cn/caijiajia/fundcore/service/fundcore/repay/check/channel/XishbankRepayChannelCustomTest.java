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

import static org.mockito.Mockito.when;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class XishbankRepayChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private XishbankRepayChannelCustom xishbankRepayChannelCustom;


    @Test
    public void testGetBank() {
        BankEnum bank = xishbankRepayChannelCustom.getBank();
        Assert.assertEquals(bank, BankEnum.XISHBANK);
    }

    @Test
    public void testGetRepayChannelPayment() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK",1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(),-2));
        stagePlan.setTotalAmount(100);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        when(stagePlanService.getStagePlans(Mockito.anyList())).thenReturn(stagePlans);

        PreRepayReq preRepayReq = PreRepayReq.builder().bank("XISHBANK").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().build())).build();
        preRepayReq.setRepayTotal(100);
        xishbankRepayChannelCustom.getRepayChannel(preRepayReq, new HashMap<>());
//        Assert.assertEquals(repayChannel,RepayChannelEnum.PAYMENT);
//        Mockito.verify(configs,Mockito.times(1)).getFundcoreRepayGr
//        acePeriod();
//        Mockito.verify(stagePlanService,Mockito.times(1)).getStagePlans(Mockito.anyList());
    }

    @Test
    public void testGetRepayChannelXishbank() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK",1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(new Date());
        stagePlan.setTotalAmount(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyList());

        PreRepayReq preRepayReq = PreRepayReq.builder()
                .bank("XISHBANK")
                .stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().build()))
                .repayTotal(1)
                .build();


        RepayChannelEnum repayChannel = xishbankRepayChannelCustom.getRepayChannel(preRepayReq, new HashMap<>());
        Assert.assertEquals(repayChannel,RepayChannelEnum.XISHBANK);
        Mockito.verify(configs,Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService,Mockito.times(1)).getStagePlans(Mockito.anyList());
    }


}
