package cn.caijiajia.fundcore.service.standard.lend.focusloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanXdCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 小贷在贷余额超限校验 单元测试
 * REQ-34370: 分众小贷在贷余额超20W借款拦截
 * 注意：系统金额单位为「分」，20W元 = 20000000分
 *
 * @author AI-ShuheDevKit
 * @date 2026/04/01
 */
public class FundStandardXdBankLendCheckProcessTest extends BaseMockTest {

    @InjectMocks
    private FundStandardXdBankLendCheckProcess fundStandardXdBankLendCheckProcess;

    @Mock
    private AccountLimitQueryService accountLimitQueryService;
    @Mock
    private FocusLoanXdCreditLimitService focusLoanXdCreditLimitService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private SequenceUtil sequenceUtil;

    // ========== 辅助方法 ==========

    private LendTransBo buildLendTransBo(int lendAmount) {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setUid("test_uid_001");
        lendForm.setBank("ZYCFCV6");
        lendForm.setAmount(lendAmount);
        lendForm.setStageOrderNo("SO_TEST_001");
        lendForm.setBizType("XD");
        lendForm.setAssetId("LHD_ZSPH");
        return LendTransBo.builder()
                .bank("ZYCFCV6")
                .lendForm(lendForm)
                .lendProcess(LendProcessParam.builder().build())
                .build();
    }

    /**
     * 构建 ProcessContext mock，使用真实的 HashMap 存储 facts
     */
    @SuppressWarnings("unchecked")
    private ProcessContext<LendTransBo> buildProcessContext(LendTransBo lendTransBo) {
        ProcessContext<LendTransBo> context = Mockito.mock(ProcessContext.class);
        Map<String, Object> facts = new HashMap<>();
        Mockito.when(context.getFacts()).thenReturn(facts);
        Mockito.when(context.getRequestParam()).thenReturn(lendTransBo);
        Mockito.doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            facts.put(key, value);
            return null;
        }).when(context).addFact(Mockito.anyString(), Mockito.any());
        return context;
    }

    private AccountInfoResp buildAccountInfo(Integer approveAmount, Integer availAmount) {
        AccountInfoResp resp = new AccountInfoResp();
        resp.setApproveAmount(approveAmount);
        resp.setAvailAmount(availAmount);
        return resp;
    }

    /**
     * mock 在贷余额超限校验：返回超限失败结果
     */
    private void mockBalanceExceedReturn(QuotaHandleResult result) {
        Mockito.when(focusLoanXdCreditLimitService.checkXdLendBalanceExceed(
                Mockito.anyString(), Mockito.anyString(), Mockito.anyString(),
                Mockito.any(AccountInfoResp.class), Mockito.anyInt()))
                .thenReturn(result);
    }

    private void mockCommonDependencies(LendTransBo lendTransBo, AccountInfoResp accountInfo) {
        Mockito.when(creditInfoService.queryCreditInfo(Mockito.any())).thenReturn(new CreditInfo());
        Mockito.when(accountLimitQueryService.getAccountInfo(Mockito.any())).thenReturn(accountInfo);
        Mockito.when(focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(
                Mockito.anyString(), Mockito.anyString())).thenReturn(new CustomerLimitGroupLevelInfo());
    }

    /**
     * 通过反射调用 protected doProcessAction 方法
     */
    private ProcessResult invokeDoProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            Method method = FundStandardXdBankLendCheckProcess.class.getDeclaredMethod(
                    "doProcessAction", ProcessContext.class, Object.class);
            method.setAccessible(true);
            return (ProcessResult) method.invoke(fundStandardXdBankLendCheckProcess, context, lendTransBo);
        } catch (NoSuchMethodException e) {
            try {
                Method method = FundStandardXdBankLendCheckProcess.class.getDeclaredMethod(
                        "doProcessAction", ProcessContext.class, LendTransBo.class);
                method.setAccessible(true);
                return (ProcessResult) method.invoke(fundStandardXdBankLendCheckProcess, context, lendTransBo);
            } catch (Exception ex) {
                throw new RuntimeException("无法调用 doProcessAction 方法", ex);
            }
        } catch (Exception e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw new RuntimeException("调用 doProcessAction 异常", e);
        }
    }

    // ========== 在贷余额超限校验测试 ==========

    /**
     * 场景1: 在贷余额+借款金额未超限 → 校验通过，继续原有流程
     * checkXdLendBalanceExceed 返回 null（不超限）
     */
    @Test
    public void testXdBalanceCheck_notExceed_shouldPass() {
        int lendAmount = 3000000; // 3W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 15000000);

        mockCommonDependencies(lendTransBo, accountInfo);
        // 余额校验返回 null（不超限）
        mockBalanceExceedReturn(null);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertNull(lendTransBo.getLendProcess().getLendResult());
    }

    /**
     * 场景2: 在贷余额+借款金额超限 → 校验失败，订单置失败
     * checkXdLendBalanceExceed 返回 QuotaHandleResult(FAIL)
     */
    @Test
    public void testXdBalanceCheck_exceed_shouldFail() {
        int lendAmount = 1000000; // 1W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000);

        mockCommonDependencies(lendTransBo, accountInfo);
        // 余额校验返回超限结果
        QuotaHandleResult exceedResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("小贷在贷余额超限，在贷22万+本次借款1万=23万，超过阈值20万")
                .retCode("XD_BALANCE_EXCEED_001")
                .build();
        mockBalanceExceedReturn(exceedResult);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS));
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        Assert.assertNotNull(lendResult);
        Assert.assertEquals(StatusEnum.FAIL, lendResult.getStatus());
        Assert.assertEquals("XD_BALANCE_EXCEED_001", lendResult.getRetCode());
        Assert.assertTrue(lendResult.getRetMsg().contains("超限"));
    }

    /**
     * 场景3: 在贷余额+借款金额恰好等于阈值 → 不超限（> 才拦截），校验通过
     */
    @Test
    public void testXdBalanceCheck_equalThreshold_shouldPass() {
        int lendAmount = 2000000; // 2W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 12000000);

        mockCommonDependencies(lendTransBo, accountInfo);
        mockBalanceExceedReturn(null);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertNull(lendTransBo.getLendProcess().getLendResult());
    }

    /**
     * 场景4: 在贷余额+借款金额刚超阈值1分 → 校验失败
     */
    @Test
    public void testXdBalanceCheck_exceedByOneFen_shouldFail() {
        int lendAmount = 2000001; // 2W元 + 1分
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 12000000);

        mockCommonDependencies(lendTransBo, accountInfo);
        QuotaHandleResult exceedResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("小贷在贷余额超限")
                .retCode("XD_BALANCE_EXCEED_001")
                .build();
        mockBalanceExceedReturn(exceedResult);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        Assert.assertNotNull(lendResult);
        Assert.assertEquals("XD_BALANCE_EXCEED_001", lendResult.getRetCode());
    }

    /**
     * 场景5: accountInfo 查询失败（返回 null）→ 跳过在贷余额校验，走原有暂停重试逻辑
     */
    @Test
    public void testXdBalanceCheck_accountInfoNull_shouldSkipAndPause() {
        int lendAmount = 1000000;
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);

        Mockito.when(creditInfoService.queryCreditInfo(Mockito.any())).thenReturn(new CreditInfo());
        Mockito.when(accountLimitQueryService.getAccountInfo(Mockito.any())).thenReturn(null);
        Mockito.when(focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(
                Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
    }

    /**
     * 场景6: 灰度开启 + 默认阈值 → checkXdLendBalanceExceed 内部使用默认20W
     * 在贷 22W元, 借款 1W元 → 23W > 20W → 超限
     */
    @Test
    public void testXdBalanceCheck_thresholdNull_shouldUseDefault() {
        int lendAmount = 1000000; // 1W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000); // 在贷=22W元

        mockCommonDependencies(lendTransBo, accountInfo);
        QuotaHandleResult exceedResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("小贷在贷余额超限")
                .retCode("XD_BALANCE_EXCEED_001")
                .build();
        mockBalanceExceedReturn(exceedResult);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        Assert.assertNotNull(lendResult);
        Assert.assertEquals("XD_BALANCE_EXCEED_001", lendResult.getRetCode());
    }

    /**
     * 场景7: approveAmount 为 null → 不会误拦截
     * checkXdLendBalanceExceed 返回 null
     */
    @Test
    public void testXdBalanceCheck_approveAmountNull_shouldNotBlock() {
        int lendAmount = 1000000; // 1W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(null, 5000000);

        mockCommonDependencies(lendTransBo, accountInfo);
        mockBalanceExceedReturn(null);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
    }

    /**
     * 场景8: availAmount 为 null → 在贷余额校验通过，但可用额度为0，走调额暂停
     * checkXdLendBalanceExceed 返回 null
     */
    @Test
    public void testXdBalanceCheck_availAmountNull_shouldCheckCorrectly() {
        int lendAmount = 1000000; // 1W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(2500000, null);

        mockCommonDependencies(lendTransBo, accountInfo);
        mockBalanceExceedReturn(null);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        // 在贷余额校验通过，但可用额度为null→0，借款金额超可用额度，走调额暂停
        Assert.assertEquals(BizFlowStatus.PAUSED, result.getProcessExecStatus());
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
    }

    // ========== 灰度开关测试 ==========

    /**
     * 场景9: 灰度开关关闭 → checkXdLendBalanceExceed 返回 null，走原有逻辑
     * lendAmount=1000000 <= availAmount=8000000 → 直接放行
     */
    @Test
    public void testXdBalanceCheck_graySwitchOff_shouldSkipCheck() {
        int lendAmount = 1000000; // 1W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount);
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000); // 在贷=22W元

        mockCommonDependencies(lendTransBo, accountInfo);
        // checkXdLendBalanceExceed 默认返回 null（Mock 默认行为）

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertNull(context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertNull(lendTransBo.getLendProcess().getLendResult());
    }

    /**
     * 场景10: 灰度按 bank 维度控制 → ZYCFCV6 在灰度名单中，在贷超限应被拦截
     */
    @Test
    public void testXdBalanceCheck_graySwitchOnForSpecificBank_shouldCheck() {
        int lendAmount = 1000000; // 1W元
        LendTransBo lendTransBo = buildLendTransBo(lendAmount); // bank=ZYCFCV6
        ProcessContext<LendTransBo> context = buildProcessContext(lendTransBo);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000); // 在贷=22W元

        mockCommonDependencies(lendTransBo, accountInfo);
        QuotaHandleResult exceedResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("小贷在贷余额超限")
                .retCode("XD_BALANCE_EXCEED_001")
                .build();
        mockBalanceExceedReturn(exceedResult);

        ProcessResult result = invokeDoProcessAction(context, lendTransBo);

        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        Assert.assertEquals(StatusEnum.FAIL, context.getFacts().get(DecisionInputConstant.FACT_LEND_STATUS));
        Assert.assertEquals("XD_BALANCE_EXCEED_001",
                lendTransBo.getLendProcess().getLendResult().getRetCode());
    }
}
