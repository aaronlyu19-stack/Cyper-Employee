package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.util.DateUtils;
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
public class XishbankRepayPrepareServiceTest extends BaseMockTest {

    @InjectMocks
    private XishbankRepayPrepareService xishbankRepayPrepareService;
    @Mock
    private RepayTrialCustomFactory repayTrialCustomFactory;


    @Test
    public void testStagePlanPayOff() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -2));
        stagePlan.setTotalAmount(100);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank("XISHBANK")
                .orderNo("1")
                .bizSerial("2")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(fact.get(DecisionInputConstant.FACT_REPAY_CHECK), StatusEnum.FAIL);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(0)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(0)).settleAdvance(Mockito.anyList(), Mockito.anyString());
    }


    @Test
    public void testStagePlanMargin() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -3));
        stagePlan.setTotalAmount(100);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(fact.get(DecisionInputConstant.FACT_REPAY_CHECK), StatusEnum.FAIL);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(0)).settleAdvance(Mockito.anyList(), Mockito.anyString());
    }

    @Test
    public void testStagePlanSettleSuccess() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 3));
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(80);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(true).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.doReturn(10).when(repayTrialCustomFactory).execute(Mockito.anyString(), Mockito.anyString());
        Mockito.doReturn(null).when(stagePlanService).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(fact.get(DecisionInputConstant.FACT_REPAY_CHECK), StatusEnum.SUCCESS);
        Assert.assertEquals(repayTransBo.getAmount().intValue(), 10);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());
        Mockito.verify(repayTrialCustomFactory, Mockito.times(1)).execute(Mockito.anyString(), Mockito.anyString());
    }


    @Test
    public void testStagePlanSettlePeriod() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 3);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -1));
        stagePlan.setTotalAmount(100);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(true).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
        Assert.assertNull(fact.get(DecisionInputConstant.FACT_REPAY_CHECK));
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.verify(stagePlanService, Mockito.times(0)).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());
    }


    @Test
    public void testStagePlanSettleHasNotPayOff() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 3));
        stagePlan.setTotalAmount(100);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(true).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());

        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setFundStatus(StagePlanStatusEnum.LENDING.name());
        Mockito.doReturn(Lists.newArrayList(stagePlan1)).when(stagePlanService).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
        Assert.assertNull(fact.get(DecisionInputConstant.FACT_REPAY_CHECK));
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());
        Mockito.verify(repayTrialCustomFactory, Mockito.times(0)).execute(Mockito.anyString(), Mockito.anyString());
    }

    @Test
    public void testStagePlanSettleTrialFail() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 3));
        stagePlan.setTotalAmount(100);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(true).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.doReturn(null).when(repayTrialCustomFactory).execute(Mockito.anyString(), Mockito.anyString());
        Mockito.doReturn(null).when(stagePlanService).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
        Assert.assertNull(fact.get(DecisionInputConstant.FACT_REPAY_CHECK));
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlanLessStageNo(Mockito.anyString(), Mockito.anyInt());
        Mockito.verify(repayTrialCustomFactory, Mockito.times(1)).execute(Mockito.anyString(), Mockito.anyString());
    }


    @Test
    public void testStagePlanSingleSuccess() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 3);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -1));
        stagePlan.setTotalAmount(100);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(false).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(fact.get(DecisionInputConstant.FACT_REPAY_CHECK), StatusEnum.SUCCESS);
        Assert.assertEquals(repayTransBo.getAmount().intValue(), 100);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());

    }

    @Test
    public void testStagePlanSingleAdvance() {
        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 3));
        stagePlan.setTotalAmount(100);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(false).when(stagePlanService).settleAdvance(Mockito.anyList(), Mockito.anyString());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK")
                .bizSerial("2")
                .orderNo("1")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();

        ProcessResult processResult = xishbankRepayPrepareService.repayCheck(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(fact.get(DecisionInputConstant.FACT_REPAY_CHECK), StatusEnum.FAIL);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stagePlanService, Mockito.times(1)).settleAdvance(Mockito.anyList(), Mockito.anyString());

    }
}
