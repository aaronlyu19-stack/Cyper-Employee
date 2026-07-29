package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;
import java.util.List;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class XishbankRepaySplitAccountServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankRepaySplitAccountService xishbankRepaySplitAccountService;
    @Mock
    private RepayTrialCustomFactory repayTrialCustomFactory;

    @Test
    public void testSettle() {
        RepayReq preRepayReq = RepayReq.builder()
                .bank("XISHBANK")
                .orderNo("1")
                .stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stage(1).build()))
                .repayTotal(100)
                .build();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -2));
        stagePlan.setTotalAmount(100);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(),Mockito.anyList());
        Mockito.doReturn(true).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.doReturn(10).when(repayTrialCustomFactory).execute(Mockito.anyString(), Mockito.anyString());

        List<Integer> integers = xishbankRepaySplitAccountService.repaySplitAmount(preRepayReq);
        Mockito.verify(stagePlanService,Mockito.times(1)).getStagePlans(Mockito.anyString(),Mockito.anyList());
        Mockito.verify(stagePlanService,Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.verify(repayTrialCustomFactory,Mockito.times(1)).execute(Mockito.anyString(),Mockito.anyString());
        Assert.assertEquals(integers.get(0).intValue(),10);
    }


    @Test
    public void testNotSettle() {
        RepayReq preRepayReq = RepayReq.builder()
                .bank("XISHBANK")
                .orderNo("1")
                .stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stage(1).build()))
                .repayTotal(100)
                .build();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -2));
        stagePlan.setTotalAmount(100);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(),Mockito.anyList());
        Mockito.doReturn(false).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());

        List<Integer> integers = xishbankRepaySplitAccountService.repaySplitAmount(preRepayReq);
        Mockito.verify(stagePlanService,Mockito.times(1)).getStagePlans(Mockito.anyString(),Mockito.anyList());
        Mockito.verify(stagePlanService,Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.verify(repayTrialCustomFactory,Mockito.times(0)).execute(Mockito.anyString(),Mockito.anyString());
        Assert.assertEquals(integers.get(0).intValue(),100);
    }


    @Test(expected = CjjClientException.class)
    public void testNotException() {
        RepayReq preRepayReq = RepayReq.builder().bank("XISHBANK").orderNo("1").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stage(1).build())).build();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -2));
        stagePlan.setTotalAmount(null);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(),Mockito.anyList());
        Mockito.doReturn(false).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());


        List<Integer> integers = xishbankRepaySplitAccountService.repaySplitAmount(preRepayReq);
    }




}
