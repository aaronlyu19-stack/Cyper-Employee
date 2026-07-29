package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.service.standard.common.FundDarkPeriodProcess;
import cn.caijiajia.jasmine.RateLimiterClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FundStandardRepayCommonPreDealProcess#doProcessAction 单元测试
 */
public class FundStandardRepayCommonPreDealProcessTest extends BaseMockTest {

    @InjectMocks
    private FundStandardRepayCommonPreDealProcess process;

    @Mock
    private FundStandardRepayCheckProcess fundStandardRepayCheckProcess;
    @Mock
    private FundStandardRepayApplyNoGenerateProcess fundStandardRepayApplyNoGenerateProcess;
    @Mock
    private IRepayService repayService;
    @Mock
    private BfFlowService bfFlowService;
    @Mock
    private RateLimiterClient rateLimiterClient;
    @Mock
    private ConfigurationService configurationService;
    @Mock
    private FundConfigService fundConfigService;
    @Mock
    private FundDarkPeriodProcess fundDarkPeriodProcess;
    @Mock
    private FundStandardOutRepayTrialProcess fundStandardOutRepayTrialProcess;

    // ======================== 策略输出为空 ========================

    @Test
    public void doProcessAction_strategyOutputNull_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        // facts中不放OUTPUT -> 策略输出为空
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    @Test
    public void doProcessAction_strategyOutputEmpty_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        // OUTPUT为空对象 -> ObjectUtils.isEmpty判定为空
        facts.put("OUTPUT", new JSONObject());
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 还款基本校验失败 ========================

    @Test
    public void doProcessAction_repayCheckFailed_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        doAnswer(invocation -> {
            facts.put(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL.name());
            return null;
        }).when(fundStandardRepayCheckProcess).dealRepayCheck(any(), any());

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 还款取数失败 ========================

    @Test
    public void doProcessAction_obtainDataNull_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        when(repayService.obtainDataByStrategy(any())).thenReturn(null);

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    @Test
    public void doProcessAction_obtainDataEmpty_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        when(repayService.obtainDataByStrategy(any())).thenReturn(new JSONObject());

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    @Test
    public void doProcessAction_obtainDataException_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        when(repayService.obtainDataByStrategy(any())).thenThrow(new RuntimeException("取数异常"));

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 跨天还款校验失败 ========================

    @Test
    public void doProcessAction_strideDay_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        when(bfFlowService.checkBizFlowStrideDay("BIZ001")).thenReturn(true);

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
        Assert.assertNotNull(repayTransBo.getRepayResult());
        Assert.assertEquals(StatusEnum.FAIL, repayTransBo.getRepayResult().getStatus());
    }

    // ======================== 还款流水号生成失败 ========================

    @Test
    public void doProcessAction_applyNoGenerateException_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        when(bfFlowService.checkBizFlowStrideDay(anyString())).thenReturn(false);
        doThrow(new RuntimeException("生成流水号异常"))
                .when(fundStandardRepayApplyNoGenerateProcess).createRepayApplyNo(any());

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 还款限流拦截 ========================

    @Test
    public void doProcessAction_rateLimited_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        mockPassStrideDayAndApplyNo();

        Map<String, Map<String, String>> limitRateByScene = new HashMap<>();
        Map<String, String> bankLimitMap = new HashMap<>();
        bankLimitMap.put("TEST_BANK", "testLimitKey");
        limitRateByScene.put(BizSupportEnum.REPAY.name(), bankLimitMap);
        when(configs.getLimitRateByScene()).thenReturn(limitRateByScene);
        when(rateLimiterClient.acquire("testLimitKey")).thenReturn(false);

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 黑暗期拦截 ========================

    @Test
    public void doProcessAction_darkPeriodBlocked_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        mockPassStrideDayAndApplyNo();
        mockPassRateLimit();

        when(configurationService.isDarkness(anyString(), anyString(), anyString())).thenReturn(true);
        when(fundDarkPeriodProcess.isUnLimitedDarkPeriodByUid(any())).thenReturn(false);

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    @Test
    public void doProcessAction_darkLimitBlocked_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        mockPassStrideDayAndApplyNo();
        mockPassRateLimit();

        when(configurationService.isDarkness(anyString(), anyString(), anyString())).thenReturn(false);
        when(fundDarkPeriodProcess.checkDarkLimit(anyMap(), any())).thenReturn(true);

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 还款试算失败 ========================

    @Test
    public void doProcessAction_trialRequiredAndFailed_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        facts.put(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES.name());
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        mockPassStrideDayAndApplyNo();
        mockPassRateLimit();
        mockPassDarkPeriod();

        ProcessResult trialResult = mock(ProcessResult.class);
        when(trialResult.getProcessExecStatus()).thenReturn(BizFlowStatus.FAIL);
        when(fundStandardOutRepayTrialProcess.commonRepayTrialCheck(any(), any())).thenReturn(trialResult);

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 全局异常 ========================

    @Test
    public void doProcessAction_unexpectedException_returnFail() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        // repayCheck直接抛异常触发全局catch
        doThrow(new RuntimeException("unexpected"))
                .when(fundStandardRepayCheckProcess).dealRepayCheck(any(), any());

        process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.FAIL.name(), facts.get("preDealResult"));
    }

    // ======================== 全流程成功 ========================

    @Test
    public void doProcessAction_allStepsPass_returnSuccess() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        mockPassStrideDayAndApplyNo();
        mockPassRateLimit();
        mockPassDarkPeriod();

        ProcessResult result = process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.SUCCESS.name(), facts.get("preDealResult"));
        Assert.assertNotNull(result);
        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    @Test
    public void doProcessAction_trialRequiredAndPass_returnSuccess() {
        Map<String, Object> facts = new HashMap<>();
        putStrategyOutput(facts);
        facts.put(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES.name());
        BizflowProcessContext<RepayTransBo> context = buildContext(facts);
        RepayTransBo repayTransBo = buildDefaultRepayTransBo();

        mockObtainDataSuccess();
        mockPassStrideDayAndApplyNo();
        mockPassRateLimit();
        mockPassDarkPeriod();

        ProcessResult trialResult = mock(ProcessResult.class);
        when(trialResult.getProcessExecStatus()).thenReturn(BizFlowStatus.SUCCESS);
        when(fundStandardOutRepayTrialProcess.commonRepayTrialCheck(any(), any())).thenReturn(trialResult);

        ProcessResult result = process.doProcessAction(context, repayTransBo);

        Assert.assertEquals(StatusEnum.SUCCESS.name(), facts.get("preDealResult"));
        Assert.assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ======================== 辅助方法 ========================

    private BizflowProcessContext<RepayTransBo> buildContext(Map<String, Object> facts) {
        return BizflowProcessContext.<RepayTransBo>builder()
                .processInfo(ProcessInfo.builder().facts(facts).build())
                .build();
    }

    private RepayTransBo buildDefaultRepayTransBo() {
        return RepayTransBo.builder()
                .bank("TEST_BANK")
                .bizSerial("BIZ001")
                .assetId("ASSET001")
                .bizSupport(BizSupportEnum.REPAY)
                .build();
    }

    /**
     * 向facts中放入有效的策略输出（模拟sparkling策略返回）
     */
    private void putStrategyOutput(Map<String, Object> facts) {
        SparklingStrategyOutBo strategyOutBo = new SparklingStrategyOutBo();
        facts.put("OUTPUT", JSON.parseObject(JSON.toJSONString(strategyOutBo)));
    }

    /**
     * 模拟还款取数成功
     */
    private void mockObtainDataSuccess() {
        JSONObject dataJson = new JSONObject();
        dataJson.put("key", "value");
        when(repayService.obtainDataByStrategy(any())).thenReturn(dataJson);
    }

    /**
     * 模拟跨天校验通过 + 流水号生成成功
     */
    private void mockPassStrideDayAndApplyNo() {
        when(bfFlowService.checkBizFlowStrideDay(anyString())).thenReturn(false);
    }

    /**
     * 模拟限流通过（无限流配置）
     */
    private void mockPassRateLimit() {
        when(configs.getLimitRateByScene()).thenReturn(null);
    }

    /**
     * 模拟黑暗期校验通过
     */
    private void mockPassDarkPeriod() {
        when(configurationService.isDarkness(anyString(), anyString(), anyString())).thenReturn(false);
        when(fundDarkPeriodProcess.checkDarkLimit(anyMap(), any())).thenReturn(false);
    }
}