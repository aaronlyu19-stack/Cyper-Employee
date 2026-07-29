package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @author 胡彪
 * @date 2020-08-18
 */
public class RepayHandleV2ProcessTest extends BaseMockTest {
    @InjectMocks
    private RepayHandleV2Process repayHandleV2Process;


    @Before
    public void before() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
    }

    @Test
    public void testDoProcessNullPAUSED(){
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(new HashMap<>()).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("DYCCB").bizSerial("2").dataJson(new JSONObject()).stageNoList(Lists.newArrayList(1, 2)).build();

        ProcessResult processResult = repayHandleV2Process.doProcess(context, repayTransBo);
//        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
//        Mockito.verify(repayService,Mockito.times(1)).repayApply(Mockito.any(RepayTransBo.class));
    }

    @Test
    public void testDoProcessNullSUCCESS(){
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(new HashMap<>()).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK").bizSerial("2").dataJson(new JSONObject()).stageNoList(Lists.newArrayList(1, 2)).build();

        ProcessResult processResult = repayHandleV2Process.doProcess(context, repayTransBo);
//        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
//        Mockito.verify(repayService,Mockito.times(1)).repayApply(Mockito.any(RepayTransBo.class));
    }

    @Test
    public void testDoProcessSUCCESS(){
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(new HashMap<>()).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK").bizSerial("2").dataJson(new JSONObject()).stageNoList(Lists.newArrayList(1, 2)).build();

        ProcessResult processResult = repayHandleV2Process.doProcess(context, repayTransBo);
//        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
//        Mockito.verify(repayService,Mockito.times(1)).repayApply(Mockito.any(RepayTransBo.class));
    }
}
