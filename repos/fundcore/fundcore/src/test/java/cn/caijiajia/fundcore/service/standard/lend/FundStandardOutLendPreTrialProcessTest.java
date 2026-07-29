package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendPreTrialService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class FundStandardOutLendPreTrialProcessTest extends BaseMockTest {

    @InjectMocks
    private FundStandardOutLendPreTrialProcess process;

    @Mock
    private LendPreTrialService lendPreTrialService;

    private LendTransBo buildBo() {
        LendForm form = LendForm.builder().build();
        form.setUid("uid_001");
        form.setBank("YIZHIFU");
        form.setAmount(100000);
        form.setStageOrderNo("SO_001");
        return LendTransBo.builder()
                .bank("YIZHIFU")
                .lendForm(form)
                .lendProcess(LendProcessParam.builder().build())
                .build();
    }

    @SuppressWarnings("unchecked")
    private ProcessContext<LendTransBo> buildCtx(LendTransBo bo) {
        ProcessContext<LendTransBo> ctx = Mockito.mock(ProcessContext.class);
        Map<String, Object> facts = new HashMap<>();
        Mockito.when(ctx.getFacts()).thenReturn(facts);
        Mockito.when(ctx.getRequestParam()).thenReturn(bo);
        Mockito.doAnswer(invocation -> {
            facts.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).addFact(ArgumentMatchers.anyString(), ArgumentMatchers.any());
        return ctx;
    }

    @Test
    public void doProcessAction_试算成功_写入_loanTrialNo() {
        Mockito.when(lendPreTrialService.refreshLoanTrialNo(ArgumentMatchers.any()))
                .thenReturn("LTN_NEW_001");
        LendTransBo bo = buildBo();
        ProcessContext<LendTransBo> ctx = buildCtx(bo);

        ProcessResult result = process.doProcessAction(ctx, bo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals("SUCCESS", ctx.getFacts().get("lendPreTrialStatus"));
        Assert.assertEquals("LTN_NEW_001", bo.getLendProcess().getLoanTrialNo());
    }

    @Test
    public void doProcessAction_试算异常_facts_置_FAILED_且节点返回_SUCCESS() {
        Mockito.when(lendPreTrialService.refreshLoanTrialNo(ArgumentMatchers.any()))
                .thenThrow(new RuntimeException("gateway timeout"));
        LendTransBo bo = buildBo();
        ProcessContext<LendTransBo> ctx = buildCtx(bo);

        ProcessResult result = process.doProcessAction(ctx, bo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals("FAILED", ctx.getFacts().get("lendPreTrialStatus"));
        Assert.assertNull(bo.getLendProcess().getLoanTrialNo());
        QuotaHandleResult lendResult = bo.getLendProcess().getLendResult();
        Assert.assertNotNull(lendResult);
        Assert.assertEquals(StatusEnum.FAILED, lendResult.getStatus());
        Assert.assertTrue(lendResult.getRetMsg().contains("放款前试算失败"));
    }

    @Test
    public void doProcessAction_lendProcess_为_null_异常分支_不抛_NPE() {
        Mockito.when(lendPreTrialService.refreshLoanTrialNo(ArgumentMatchers.any()))
                .thenReturn("LTN_NEW_001");
        LendTransBo bo = buildBo();
        bo.setLendProcess(null);
        ProcessContext<LendTransBo> ctx = buildCtx(bo);

        ProcessResult result = process.doProcessAction(ctx, bo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals("FAILED", ctx.getFacts().get("lendPreTrialStatus"));
    }
}
