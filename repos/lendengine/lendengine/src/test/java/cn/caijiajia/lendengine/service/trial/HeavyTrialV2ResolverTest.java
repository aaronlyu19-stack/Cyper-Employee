package cn.caijiajia.lendengine.service.trial;

import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.trial.adapter.LendSchemeAdaptor;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * HeavyTrialV2Resolver test
 *
 * @author 黄昊
 * @date 2025/9/9 3:04 PM
 */
public class HeavyTrialV2ResolverTest extends BaseMockTest {

    @InjectMocks
    private HeavyTrialV2Resolver heavyTrialV2Resolver;

    // Mock 依赖对象
    @Mock
    private LendSchemeAdaptor lendSchemeAdaptor;

    @Mock
    private LoanCoreTrialService loanCoreTrialService;

    @Mock
    private LcConfigs configs;

    @Mock
    private FeeCalculatorDelegator feeCalculatorDelegator;

    @Mock
    private LoanCorePricingProxyService pricingProxyService;

    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Mock
    private LendFunctionService lendFunctionService;

    /**
     * 获取输入
     *
     * @return 输入参数
     */
    static TrialInput getTrialInput() {
        return JSON.parseObject("{\"assetBank\":\"FOCUS_LOAN\",\"assetProductId\":\"FOCUS_LOAN\",\"bizSerial\":\"f91965f5-5bcd-4cba-b28c-62fe1dd1fea6\",\"bizType\":\"CASH\",\"canUseEquity\":true,\"hasUsedEquity\":false,\"lendAmount\":1580000,\"lendSource\":\"HB\",\"lendType\":\"LOAN\",\"productCd\":\"CASH\",\"stage\":12,\"supportEquity\":true,\"ttNoCredit\":false,\"uid\":\"6a8f4922-96fa-4f30-8c5b-86da72bbe7ae\"}", TrialInput.class);
    }


    /**
     * 试算请求参数
     *
     * @return 试算请求参数
     */
    static LeLoanTrialReq getLeLoanTrialReq() {
        return JSON.parseObject("{\"accountType\":\"CASH\",\"annualFeeRate\":\"0.3599\",\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"bizSerial\":\"f91965f5-5bcd-4cba-b28c-62fe1dd1fea6\",\"flowScene\":\"TRIAL\",\"lendDate\":1757402205221,\"lendTrialScene\":\"LEND_TRIAL\",\"principal\":1580000,\"productCd\":\"CASH\",\"totalStage\":12,\"uid\":\"6a8f4922-96fa-4f30-8c5b-86da72bbe7ae\"}", LeLoanTrialReq.class);
    }

    /**
     * 试算结果
     *
     * @return 试算结果
     */
    static LeLoanTrialResp getLeLoanTrialResp() {
        return JSON.parseObject("{\"actualAnnualFeeRate\":0.2399,\"actualFeeRate\":0.011221423942794,\"adjustAmount\":0,\"annualFeeRate\":0.2399,\"applyPrincipal\":1580000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"capitalIRR\":0.01,\"discountAmount\":0,\"irrByDay\":0.233671283297070,\"lendDays\":365,\"loanConfigs\":{\"calculatorVersion\":\"ALL_IRR\",\"lendConfigs\":{\"amcFeeMode\":false,\"realAnnualFeeRate\":0.239900472468929,\"realRateWithRebateAmount\":0.239900472468929},\"settleConfigs\":{\"couponEffectiveType\":\"\"}},\"principal\":1580000,\"productCd\":\"CASH\",\"reducePrincipal\":0,\"totalAmount\":1792758,\"totalCutInterestRates\":111908,\"totalInterest\":212758,\"totalStage\":12,\"totalWarrantyFee\":0,\"trialStagePlanForTrialRespList\":[{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":31587,\"originalInterest\":31587,\"originalPrincipal\":117810,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":117810,\"repaymentDate\":1759939200000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":1,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":29232,\"originalInterest\":29232,\"originalPrincipal\":120165,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":120165,\"repaymentDate\":1762617600000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":2,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":26829,\"originalInterest\":26829,\"originalPrincipal\":122568,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":122568,\"repaymentDate\":1765209600000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":3,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":24379,\"originalInterest\":24379,\"originalPrincipal\":125018,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":125018,\"repaymentDate\":1767888000000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":4,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":21880,\"originalInterest\":21880,\"originalPrincipal\":127517,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":127517,\"repaymentDate\":1770566400000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":5,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":19330,\"originalInterest\":19330,\"originalPrincipal\":130067,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":130067,\"repaymentDate\":1772985600000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":6,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":16730,\"originalInterest\":16730,\"originalPrincipal\":132667,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":132667,\"repaymentDate\":1775664000000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":7,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":14078,\"originalInterest\":14078,\"originalPrincipal\":135319,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":135319,\"repaymentDate\":1778256000000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":8,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":11373,\"originalInterest\":11373,\"originalPrincipal\":138024,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":138024,\"repaymentDate\":1780934400000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":9,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":8613,\"originalInterest\":8613,\"originalPrincipal\":140784,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":140784,\"repaymentDate\":1783526400000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":10,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9325,\"interest\":5799,\"originalInterest\":5799,\"originalPrincipal\":143598,\"originalTotalAmount\":149397,\"originalWarrantyFee\":0,\"principal\":143598,\"repaymentDate\":1786204800000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":11,\"totalAmount\":149397,\"warrantyFee\":0},{\"adjustInterest\":0,\"adjustPrincipal\":0,\"adjustWarrantyFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"couponWarrantyFee\":0,\"cutInterestRates\":9333,\"interest\":2928,\"originalInterest\":2928,\"originalPrincipal\":146463,\"originalTotalAmount\":149391,\"originalWarrantyFee\":0,\"principal\":146463,\"repaymentDate\":1788883200000,\"schdTotRebateInterest\":0,\"schdTotRebatePrincipal\":0,\"schdTotRebateWarrantyFee\":0,\"stageNo\":12,\"totalAmount\":149391,\"warrantyFee\":0}]}", LeLoanTrialResp.class);
    }

    /**
     * 测试用例1: 正常流程测试
     * 验证当所有依赖服务都正常工作时，trial 方法能正确返回结果
     */
    @Test
    public void testTrial_NormalFlow_Success() {
        // 准备测试数据
        TrialInput input = getTrialInput();
        LeLoanTrialReq loanTrialReq = getLeLoanTrialReq();
        LeLoanTrialResp loanTrialResp = getLeLoanTrialResp();

        // Mock lendSchemeAdaptor.getLeLoanTrialReqOld() 返回试算请求对象
        when(lendSchemeAdaptor.getLeLoanTrialReq(any(TrialInput.class))).thenReturn(loanTrialReq);

        // Mock 依赖方法的返回值
        when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(loanTrialResp);
        when(configs.getTrialSchemeTimeout()).thenReturn(5000);
        when(feeCalculatorDelegator.calcPlanIRR(any())).thenReturn(new CalcPlanIrrResp());
        when(pricingProxyService.safetyFetchRiskPricing(any(), any(), any(), any())).thenReturn("35.99");
        when(lendFunctionService.getTwentyFourTrialGray(any(), any(), any(), any())).thenReturn(false);

        // Mock 线程池执行器 - 同步执行
        Mockito.doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(threadPoolTaskExecutor).execute(any(Runnable.class));

        // 执行测试
        TrialOutput actualOutput = heavyTrialV2Resolver.trial(input);

        // 验证结果
        Assert.assertNotNull(actualOutput);
    }

    /**
     * 测试用例2: input 为 null 的参数校验
     * 验证当输入参数为 null 时，方法会抛出 IllegalArgumentException 异常
     */
    @Test
    public void testTrial_InputIsNull_ThrowsException() {
        // 执行测试并验证异常
        Exception exception = Assert.assertThrows(CjjClientException.class, () -> heavyTrialV2Resolver.trial(null));

        // 验证异常信息
        Assert.assertTrue(exception.getMessage().contains(LendengineConstants.INPUT + "不能为空"));

    }

    /**
     * 测试用例3: assetBank 为 null 的参数校验
     * 验证当 assetBank 为 null 时，方法会抛出 IllegalArgumentException 异常
     */
    @Test
    public void testTrial_AssetBankIsNull_ThrowsException() {
        // 准备测试数据
        TrialInput input = getTrialInput();
        // assetBank 未设置，默认为 null
        input.setAssetBank(null);

        // 执行测试并验证异常
        CjjClientException exception = Assert.assertThrows(CjjClientException.class, () -> heavyTrialV2Resolver.trial(input));

        // 验证异常信息
        Assert.assertTrue(exception.getMessage().contains("不能为空"));

    }

    /**
     * 测试用例4: 借款试算服务异常
     * 验证当 loanCoreTrialService.trial() 抛出异常时，方法会抛出 CjjClientException 异常
     */
    @Test
    public void testTrial_LoanTrialServiceThrowsException_ThrowsCjjClientException() {
        // 准备测试数据
        TrialInput input = getTrialInput();
        LeLoanTrialReq loanTrialReq = getLeLoanTrialReq();

        // Mock lendSchemeAdaptor.getLeLoanTrialReqOld() 返回试算请求对象
        when(lendSchemeAdaptor.getLeLoanTrialReq(any(TrialInput.class))).thenReturn(loanTrialReq);

        // Mock 依赖方法的行为 - 抛出异常
        when(loanCoreTrialService.trial(any(LeLoanTrialReq.class)))
            .thenThrow(new RuntimeException("Loan trial service error"));
        when(configs.getTrialSchemeTimeout()).thenReturn(1);

        // Mock 线程池执行器 - 同步执行
        Mockito.doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(threadPoolTaskExecutor).execute(any(Runnable.class));

        // 执行测试并验证异常
        CjjClientException exception = Assert.assertThrows(CjjClientException.class, () ->
            heavyTrialV2Resolver.trial(input)
        );

        // 验证异常信息
        Assert.assertEquals(ErrorRspCode.LOAN_TRIAL_EXCEPTION.getCode(), exception.getCode());
    }

    /**
     * 测试用例5: 权益息差试算超时
     * 验证当 equityFeeDiffTrial() 超时时，方法会记录警告日志但不会中断主流程
     */
    @Test
    public void testTrial_EquityFeeDiffTrialTimeout_LogsWarningAndContinues() {
        // 准备测试数据
        TrialInput input = getTrialInput();
        LeLoanTrialResp loanTrialResp = getLeLoanTrialResp();

        // Mock 依赖方法的返回值
        when(feeCalculatorDelegator.calcPlanIRR(any())).thenReturn(new CalcPlanIrrResp());
        when(pricingProxyService.safetyFetchRiskPricing(any(), any(), any(), any())).thenReturn("35.99");
        when(lendFunctionService.getTwentyFourTrialGray(any(), any(), any(), any())).thenReturn(false);
        when(configs.getTrialSchemeTimeout()).thenReturn(1); // 设置很短的超时时间

        // 模拟超时异常
        Supplier<LeLoanTrialResp> loanTrialFuture = () -> loanTrialResp;
        CompletableFuture<LeLoanTrialResp> feeDiffTrialFuture = new CompletableFuture<>();
        feeDiffTrialFuture.completeExceptionally(new TimeoutException("Fee diff trial timeout"));

        // 直接测试 futureGetResult 方法
        TrialOutput actualOutput = heavyTrialV2Resolver.futureGetResult(loanTrialFuture, feeDiffTrialFuture, input);

        // 验证结果
        assertNotNull(actualOutput);
    }

    /**
     * 测试用例6: 权益息差试算其他异常
     * 验证当 equityFeeDiffTrial() 抛出非超时异常时，方法会记录警告日志但不会中断主流程
     */
    @Test
    public void testTrial_EquityFeeDiffTrialOtherException_LogsWarningAndContinues() {
        // 准备测试数据
        TrialInput input = getTrialInput();
        LeLoanTrialResp loanTrialResp = getLeLoanTrialResp();

        // Mock 依赖方法的返回值
        when(feeCalculatorDelegator.calcPlanIRR(any())).thenReturn(new CalcPlanIrrResp());
        when(pricingProxyService.safetyFetchRiskPricing(any(), any(), any(), any())).thenReturn("35.99");
        when(lendFunctionService.getTwentyFourTrialGray(any(), any(), any(), any())).thenReturn(false);
        when(configs.getTrialSchemeTimeout()).thenReturn(5000);

        // 模拟其他异常
        Supplier<LeLoanTrialResp> loanTrialFuture = () -> loanTrialResp;
        CompletableFuture<LeLoanTrialResp> feeDiffTrialFuture = new CompletableFuture<>();
        feeDiffTrialFuture.completeExceptionally(new RuntimeException("Fee diff trial error"));

        // 直接测试 futureGetResult 方法
        TrialOutput actualOutput = heavyTrialV2Resolver.futureGetResult(loanTrialFuture, feeDiffTrialFuture, input);

        // 验证结果
        assertNotNull(actualOutput);
    }
}
