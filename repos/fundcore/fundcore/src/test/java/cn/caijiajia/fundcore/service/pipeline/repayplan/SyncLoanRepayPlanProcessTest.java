package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.AbstractClearingRepayHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @author 胡彪
 * @date 2020-07-29
 */
public class SyncLoanRepayPlanProcessTest extends BaseMockTest {
    @InjectMocks
    private SyncLoanRepayPlanProcess syncLoanRepayPlanProcess;
    @Mock
    private StageService stageService;

    @Test
    public void testPlanIsNull() {

        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(LendForm.builder().planList(new ArrayList<>()).build())
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = syncLoanRepayPlanProcess.doProcess(context, lendTransBo);
        Mockito.verify(stageService, Mockito.times(0)).deleteStagePlansByStageOrderNo(Mockito.anyString());
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
    }


    @Test
    public void testBefore28() {

        Mockito.doNothing().when(stageService).deleteStagePlansByStageOrderNo(Mockito.anyString());
        Mockito.doNothing().when(stageService).batchInsertStagePlan(Mockito.anyList());
        Mockito.doReturn(new StageOrder()).when(stageService).queryStageOrderByStageOrderNo(Mockito.anyString());

        Map<String, Object> fact = new HashMap<>();
        StagePlanBo stagePlanBo = new StagePlanBo();
        stagePlanBo.setPrincipal(1);
        stagePlanBo.setInterest(1);
        stagePlanBo.setFee(1);
        stagePlanBo.setStage(0);
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(LendForm.builder().stageOrderNo("1").planList(Lists.newArrayList(stagePlanBo)).build())
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().lendApplyTime(DateFormatUtil.parse("yyyyMMdd", "20200722")).lendResult(QuotaHandleResult.builder().contractNo("123").actualLendDt(new Date()).build()).build())
                .build();
        ProcessResult processResult = syncLoanRepayPlanProcess.doProcess(context, lendTransBo);
        Mockito.verify(stageService, Mockito.times(1)).deleteStagePlansByStageOrderNo(Mockito.anyString());
        Mockito.verify(stageService, Mockito.times(1)).queryStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.verify(stageService, Mockito.times(1)).batchInsertStagePlan(Mockito.anyList());

    }

    @Test
    public void testAfter28() {

        Mockito.doNothing().when(stageService).deleteStagePlansByStageOrderNo(Mockito.anyString());
        Mockito.doNothing().when(stageService).batchInsertStagePlan(Mockito.anyList());
        StageOrder order = new StageOrder();
        order.setStageOrderNo("1");
        order.setTotalStage(2);
        Mockito.doReturn(order).when(stageService).queryStageOrderByStageOrderNo(Mockito.anyString());

        Map<String, Object> fact = new HashMap<>();
        StagePlanBo stagePlanBo = new StagePlanBo();
        stagePlanBo.setPrincipal(1);
        stagePlanBo.setInterest(1);
        stagePlanBo.setFee(1);
        stagePlanBo.setStage(1);
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(LendForm.builder().stageOrderNo("1").planList(Lists.newArrayList(stagePlanBo)).build())
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().lendApplyTime(DateFormatUtil.parse("yyyyMMdd", "20200729")).lendResult(QuotaHandleResult.builder().contractNo("123").actualLendDt(new Date()).build()).build())
                .build();
        ProcessResult processResult = syncLoanRepayPlanProcess.doProcess(context, lendTransBo);
        Mockito.verify(stageService, Mockito.times(1)).deleteStagePlansByStageOrderNo(Mockito.anyString());
        Mockito.verify(stageService, Mockito.times(1)).queryStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.verify(stageService, Mockito.times(1)).batchInsertStagePlan(Mockito.anyList());

    }

    @Test
    public void testException() {

        Mockito.doNothing().when(stageService).deleteStagePlansByStageOrderNo(Mockito.anyString());
        StageOrder order = new StageOrder();
        order.setStageOrderNo("CH111");
        order.setTotalStage(3);
        Mockito.doReturn(order).when(stageService).queryStageOrderByStageOrderNo(Mockito.anyString());
        Map<String, Object> fact = new HashMap<>();
        StagePlanBo stagePlanBo = new StagePlanBo();
        stagePlanBo.setPrincipal(1);
        stagePlanBo.setInterest(1);
        stagePlanBo.setFee(1);
        stagePlanBo.setStage(1);
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(LendForm.builder().stageOrderNo("1").planList(Lists.newArrayList(stagePlanBo)).build())
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().lendApplyTime(DateFormatUtil.parse("yyyyMMdd", "20200729")).lendResult(QuotaHandleResult.builder().contractNo("123").actualLendDt(new Date()).build()).build())
                .build();
        ProcessResult processResult = syncLoanRepayPlanProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);

    }
}
