package cn.caijiajia.fundcore.service.pipeline.lend.lanzhoubank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.LanZhouEsginService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;

/**
 * 兰州银行实时签章Process单元测试
 */
public class LanzhoubankRealtimeSignProcessTest extends BaseMockTest {

    @InjectMocks
    private LanzhoubankRealtimeSignProcess lanzhoubankRealtimeSignProcess;

    @Mock
    private LanZhouEsginService lanZhouEsginService;

    private LendTransBo buildLendTransBo() {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setStageOrderNo("TEST_ORDER_001");
        lendForm.setUid("test_uid");
        return LendTransBo.builder()
                .bank("LANZHOUBANK")
                .lendForm(lendForm)
                .lendProcess(LendProcessParam.builder().build())
                .build();
    }

    private ProcessContext<LendTransBo> buildProcessContext(LendTransBo lendTransBo) {
        ProcessContext<LendTransBo> context = new ProcessContext<>();
        context.setFacts(new HashMap<>());
        context.setParam(lendTransBo);
        return context;
    }

    /**
     * 测试场景：签章成功，继续放款
     */
    @Test
    public void testRealtimeSign_success() {
        LendTransBo lendTransBo = buildLendTransBo();
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);

        Mockito.when(lanZhouEsginService.realtimeSign("TEST_ORDER_001")).thenReturn(true);

        ProcessResult result = lanzhoubankRealtimeSignProcess.doProcess(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        // 签章成功时，FACT_LEND_STATUS 不应该被设置为FAIL
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        // LendResult 不应该被设置
        Assert.assertNull(lendTransBo.getLendProcess().getLendResult());
    }

    /**
     * 测试场景：签章失败，阻断放款
     */
    @Test
    public void testRealtimeSign_fail() {
        LendTransBo lendTransBo = buildLendTransBo();
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);

        Mockito.when(lanZhouEsginService.realtimeSign("TEST_ORDER_001")).thenReturn(false);

        ProcessResult result = lanzhoubankRealtimeSignProcess.doProcess(context, lendTransBo);

        // 返回SUCCESS（交给规则引擎决定下一步）
        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        // FACT_LEND_STATUS 和 FUNDSTANDARD_LEND_PERSONALIZED_STATUS 应该被设置为FAIL
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS));
        // LendResult 应该包含失败信息
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        Assert.assertNotNull(lendResult);
        Assert.assertEquals(StatusEnum.FAIL, lendResult.getStatus());
        Assert.assertEquals("SIGN_FAILED", lendResult.getRetCode());
        Assert.assertEquals("兰州银行电子签章失败", lendResult.getRetMsg());
    }

    /**
     * 测试场景：签章异常，阻断放款
     */
    @Test
    public void testRealtimeSign_exception() {
        LendTransBo lendTransBo = buildLendTransBo();
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);

        Mockito.when(lanZhouEsginService.realtimeSign("TEST_ORDER_001"))
                .thenThrow(new RuntimeException("签章服务超时"));

        ProcessResult result = lanzhoubankRealtimeSignProcess.doProcess(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS));
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        Assert.assertNotNull(lendResult);
        Assert.assertEquals(StatusEnum.FAIL, lendResult.getStatus());
    }
}
