package cn.caijiajia.lendengine.service.loantrial;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.v2.bo.ExtraTrialPlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanExtraFeeTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanExtraFeeTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.feecalculator.FeeCalculatorTrailService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.model.tnq.TNQBillDayRespFeign;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.lendengine.service.loantrial.TrialRespAssert.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LoanCoreTrialService 测试类
 * <p>
 * 测试覆盖范围：
 * 1. trial() 方法：标准借款试算流程
 * 2. extraFeeTrial() 方法：额外费用试算（基于切点的重新试算）
 * 3. 边界条件和异常场景
 *
 * @author Claude Code
 */
@RunWith(MockitoJUnitRunner.Silent.class)
@ActiveProfiles("local")
@Slf4j
public class LoanCoreTrialServiceTest {

    @Mock
    private LoanTrialFeignClient loanTrialFeignClient;

    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Mock
    private LendPropertyValidator validator;

    @Mock
    private FeeCalculatorTrailService feeCalculatorTrailService;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private LoanCoreTrialService loanCoreTrialService;

    private TestDataBuilder dataBuilder;

    @Before
    public void setUp() {
        dataBuilder = new TestDataBuilder();
    }

    // ========================================
    // trial() 方法测试
    // ========================================

    @Test
    public void testTrial_StandardScenario_Success() {
        // Given: 标准借款试算请求
        LeLoanTrialReq request = dataBuilder.buildStandardLeLoanTrialReq();
        ProductSubCdInfo productSubCdInfo = dataBuilder.buildProductSubCdInfo();
        LoanTrialResp mockFeignResp = dataBuilder.buildLoanTrialResp(12);

        // Mock 依赖服务
        doNothing().when(validator).validate(any());
        when(lendBizCacheProxyService.safetyProductSubCdInfo(
            isNull(), eq("PRODUCT_001"), eq(12),
            eq(LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE),
            isNull(), isNull()
        )).thenReturn(productSubCdInfo);
        when(loanTrialFeignClient.getLoanTrial(any(LoanTrialReq.class))).thenReturn(mockFeignResp);

        // When: 调用试算方法
        LeLoanTrialResp result = loanCoreTrialService.trial(request);

        // Then: 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getProductCd()).isEqualTo("PRODUCT_001");
        assertThat(result.getTotalStage()).isEqualTo(12);
        assertThat(result.getPrincipal()).isEqualTo(12000);

        // 验证交互
        verify(validator, times(1)).validate(request);
        verify(loanTrialFeignClient, times(1)).getLoanTrial(any(LoanTrialReq.class));
    }

    @Test
    public void testTrial_DcpAccountType_AssemblesAccountConfig() {
        // Given: DCP账户类型的借款试算
        LeLoanTrialReq request = dataBuilder.buildDcpLeLoanTrialReq();
        ProductSubCdInfo productSubCdInfo = dataBuilder.buildProductSubCdInfo();
        TNQBillDayRespFeign billDayResp = dataBuilder.buildTnqBillDayResp();
        LoanTrialResp mockFeignResp = dataBuilder.buildLoanTrialResp(12);

        // Mock 依赖服务
        doNothing().when(validator).validate(any());
        when(lendBizCacheProxyService.safetyProductSubCdInfo(any(), any(), anyInt(), any(), any(), any()))
            .thenReturn(productSubCdInfo);
        when(feeCalculatorTrailService.getTNQBillDay(anyString(), anyString())).thenReturn(billDayResp);
        when(loanTrialFeignClient.getLoanTrial(any(LoanTrialReq.class))).thenReturn(mockFeignResp);

        // When: 调用试算方法
        LeLoanTrialResp result = loanCoreTrialService.trial(request);

        // Then: 验证DCP特殊处理
        assertThat(result).isNotNull();
        verify(feeCalculatorTrailService, times(1)).getTNQBillDay(eq("user123"), anyString());

        // 验证传递给FeignClient的请求包含AccountConfig
        ArgumentCaptor<LoanTrialReq> captor = ArgumentCaptor.forClass(LoanTrialReq.class);
        verify(loanTrialFeignClient).getLoanTrial(captor.capture());
        LoanTrialReq capturedReq = captor.getValue();
        assertThat(capturedReq.getAccountConfig()).isNotNull();
    }

    @Test(expected = CjjClientException.class)
    public void testTrial_FeignClientFails_ThrowsException() {
        // Given: FeignClient 调用失败
        LeLoanTrialReq request = dataBuilder.buildStandardLeLoanTrialReq();
        ProductSubCdInfo productSubCdInfo = dataBuilder.buildProductSubCdInfo();

        doNothing().when(validator).validate(any());
        when(lendBizCacheProxyService.safetyProductSubCdInfo(any(), any(), anyInt(), any(), any(), any()))
            .thenReturn(productSubCdInfo);
        when(loanTrialFeignClient.getLoanTrial(any())).thenThrow(new RuntimeException("Network timeout"));

        // When: 调用试算方法
        loanCoreTrialService.trial(request);

        // Then: 应抛出 CjjClientException（在 @Test 注解中验证）
    }

    // ========================================
    // extraFeeTrial() 方法测试 - 核心场景
    // ========================================

    @Test
    public void testExtraFeeTrial_StandardScenario_Success() {
        // Given: 标准额外费用试算场景
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("8000");

        // Mock 返回的额外费用试算结果
        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);

        // Mock ModelMapper 行为
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any(LoanExtraFeeTrialReq.class)))
            .thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getTotalInterest()).isEqualTo(mockExtraFeeResp.getTotalInterest());
        assertThat(result.getTotalWarrantyFee()).isEqualTo(mockExtraFeeResp.getTotalWarrantyFee());
        assertThat(result.getTotalAmount()).isEqualTo(mockExtraFeeResp.getTotalAmount());
        assertThat(result.getTotalExtraFee()).isEqualTo(mockExtraFeeResp.getTotalExtraFee());

        // 验证分期计划数量
        assertThat(result.getTrialStagePlanForTrialRespList()).hasSize(12);

        // 验证FeignClient调用参数
        ArgumentCaptor<LoanExtraFeeTrialReq> captor = ArgumentCaptor.forClass(LoanExtraFeeTrialReq.class);
        verify(loanTrialFeignClient).loanExtraFeeTrial(captor.capture());
        LoanExtraFeeTrialReq capturedReq = captor.getValue();
        assertThat(capturedReq.getUid()).isEqualTo(uid);
        assertThat(capturedReq.getCutPoint()).isEqualTo(cutPoint);
        assertThat(capturedReq.getOrigTrialResult()).isNotNull();
    }

    @Test
    public void testExtraFeeTrial_CutPointEqualsZero_AllAmountChargedWithExtraFee() {
        // Given: 切点为0，全部金额按额外费率计费
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = BigDecimal.ZERO;

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);
        mockExtraFeeResp.setTotalExtraFee(500); // 全部额外费用

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 验证额外费用
        assertThat(result.getTotalExtraFee()).isEqualTo(500);

        // 验证切点为0
        ArgumentCaptor<LoanExtraFeeTrialReq> captor = ArgumentCaptor.forClass(LoanExtraFeeTrialReq.class);
        verify(loanTrialFeignClient).loanExtraFeeTrial(captor.capture());
        assertThat(captor.getValue().getCutPoint()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    public void testExtraFeeTrial_CutPointEqualsPrincipal_NoExtraFee() {
        // Given: 切点等于借款金额，无额外费用
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("12000");

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);
        mockExtraFeeResp.setTotalExtraFee(0); // 无额外费用

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 验证无额外费用
        assertThat(result.getTotalExtraFee()).isEqualTo(0);
    }

    @Test
    public void testExtraFeeTrial_PreservesRepaymentDate() {
        // Given: 验证还款日期保持不变
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        Date originalRepaymentDate = origTrialResp.getTrialStagePlanForTrialRespList().get(0).getRepaymentDate();

        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("8000");

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 验证还款日期不变
        assertThat(result.getTrialStagePlanForTrialRespList()).isNotEmpty();
        Date resultRepaymentDate = result.getTrialStagePlanForTrialRespList().get(0).getRepaymentDate();
        assertThat(resultRepaymentDate).isEqualTo(originalRepaymentDate);
    }

    @Test(expected = CjjClientException.class)
    public void testExtraFeeTrial_FeignClientFails_ThrowsException() {
        // Given: FeignClient 调用失败
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("8000");

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });

        when(loanTrialFeignClient.loanExtraFeeTrial(any()))
            .thenThrow(new RuntimeException("Service unavailable"));

        // When: 调用额外费用试算
        loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 应抛出 CjjClientException（在 @Test 注解中验证）
    }

    @Test
    public void testExtraFeeTrial_LargeStages_PerformanceTest() {
        // Given: 36期的大分期数场景（性能测试）
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(36, 36000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("20000");

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(36);

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(36));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(36, 36000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        long startTime = System.currentTimeMillis();
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);
        long duration = System.currentTimeMillis() - startTime;

        // Then: 验证结果和性能
        assertThat(result).isNotNull();
        assertThat(result.getTrialStagePlanForTrialRespList()).hasSize(36);

        // 验证性能（排除网络调用的情况下，应该在合理范围内）
        log.info("Extra fee trial for 36 stages completed in {} ms", duration);
        assertThat(duration).isLessThan(1000L); // 应在1秒内完成
    }

    @Test
    public void testExtraFeeTrial_VerifiesTotalAmountConsistency() {
        // Given: 验证费用汇总的一致性
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("8000");

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);
        // 设置明确的费用值用于验证
        mockExtraFeeResp.setTotalInterest(720);
        mockExtraFeeResp.setTotalWarrantyFee(150);
        mockExtraFeeResp.setTotalExtraFee(130);
        mockExtraFeeResp.setTotalAmount(13000);

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 验证费用汇总
        assertThat(result.getTotalInterest()).isEqualTo(720);
        assertThat(result.getTotalWarrantyFee()).isEqualTo(150);
        assertThat(result.getTotalExtraFee()).isEqualTo(130);
        assertThat(result.getTotalAmount()).isEqualTo(13000);
    }

    // ========================================
    // 使用断言工具类的综合测试
    // ========================================

    @Test
    public void testTrial_CompleteValidation_UsingAssertUtils() {
        // Given: 标准借款试算
        LeLoanTrialReq request = dataBuilder.buildStandardLeLoanTrialReq();
        ProductSubCdInfo productSubCdInfo = dataBuilder.buildProductSubCdInfo();
        LoanTrialResp mockFeignResp = dataBuilder.buildLoanTrialResp(12);

        doNothing().when(validator).validate(any());
        when(lendBizCacheProxyService.safetyProductSubCdInfo(any(), any(), anyInt(), any(), any(), any()))
            .thenReturn(productSubCdInfo);
        when(loanTrialFeignClient.getLoanTrial(any())).thenReturn(mockFeignResp);

        // When: 调用试算
        LeLoanTrialResp result = loanCoreTrialService.trial(request);

        // Then: 使用断言工具进行完整验证
        assertCompleteTrialResp(result, 12);
    }

    @Test
    public void testExtraFeeTrial_CompleteValidation_UsingAssertUtils() {
        // Given: 额外费用试算场景
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("8000");

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 使用断言工具验证
        assertTrialRespValid(result, 12);
        assertStageNoSequential(result.getTrialStagePlanForTrialRespList());
        assertAmountsNonNegative(result.getTrialStagePlanForTrialRespList());
        assertExtraFeeTrialUpdate(origTrialResp, result);
    }

    @Test
    public void testExtraFeeTrial_StageAmountSum_MatchesTotalAmount() {
        // Given: 验证各期总金额之和等于总应还金额
        LeLoanTrialResp origTrialResp = dataBuilder.buildLeLoanTrialResp(12, 12000);
        String uid = "user123";
        BigDecimal cutPoint = new BigDecimal("8000");

        LoanExtraFeeTrialResp mockExtraFeeResp = dataBuilder.buildLoanExtraFeeTrialResp(12);

        // Mock ModelMapper
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLoanTrialResp(12));
        when(modelMapper.map(any(TrialStagePlanForTrialResp.class), eq(TrialStagePlan.class)))
            .thenAnswer(invocation -> {
                TrialStagePlanForTrialResp source = invocation.getArgument(0);
                return dataBuilder.convertToTrialStagePlan(source);
            });
        when(modelMapper.map(any(LeLoanTrialResp.class), eq(LeLoanTrialResp.class)))
            .thenReturn(dataBuilder.buildLeLoanTrialResp(12, 12000));

        when(loanTrialFeignClient.loanExtraFeeTrial(any())).thenReturn(mockExtraFeeResp);

        // When: 调用额外费用试算
        LeLoanTrialResp result = loanCoreTrialService.extraFeeTrial(origTrialResp, uid, cutPoint);

        // Then: 验证各期总金额之和
        assertStageTotalAmountSum(result);
        assertPrincipalSum(result);
    }

    // ========================================
    // 测试数据构建器（遵循 DRY 原则）
    // ========================================

    /**
     * 测试数据构建器
     * 提供统一的测试数据创建方法，避免重复代码
     */
    static class TestDataBuilder {

        /**
         * 构建标准借款试算请求
         */
        public LeLoanTrialReq buildStandardLeLoanTrialReq() {
            LeLoanTrialReq req = new LeLoanTrialReq();
            req.setUid("user123");
            req.setBizSerial("BIZ_SERIAL_123");
            req.setTotalStage(12);
            req.setPrincipal(12000);
            req.setAccountType("STANDARD");
            req.setProductCd("PRODUCT_001");
            req.setLendDate(new Date());
            req.setAnnualFeeRate("0.36");
            req.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
            req.setBank("BANK_001");
            req.setAssetId("ASSET_001");
            return req;
        }

        /**
         * 构建DCP账户类型的借款试算请求
         */
        public LeLoanTrialReq buildDcpLeLoanTrialReq() {
            LeLoanTrialReq req = buildStandardLeLoanTrialReq();
            req.setAccountType("DCP");
            req.setBank("FOCUS_LOAN");
            return req;
        }

        /**
         * 构建产品配置信息
         */
        public ProductSubCdInfo buildProductSubCdInfo() {
            ProductSubCdInfo info = new ProductSubCdInfo();
            info.setProductCd("PRODUCT_001");
            info.setProductSubCd("PRODUCT_SUB_001");
            info.setProductGroupCd("GROUP_001");
            return info;
        }

        /**
         * 构建账单日信息
         */
        public TNQBillDayRespFeign buildTnqBillDayResp() {
            TNQBillDayRespFeign resp = new TNQBillDayRespFeign();
            resp.setStmtDay(25);
            resp.setPmtDay(5);
            return resp;
        }

        /**
         * 构建 LoanTrialResp（算费系统返回）
         */
        public LoanTrialResp buildLoanTrialResp(int stages) {
            LoanTrialResp resp = new LoanTrialResp();
            resp.setProductCd("PRODUCT_001");
            resp.setAnnualFeeRate(new BigDecimal("0.36"));
            resp.setTotalStage(stages);
            resp.setPrincipal(stages * 1000);
            resp.setTotalInterest(stages * 50);
            resp.setTotalWarrantyFee(stages * 10);
            resp.setTotalAmount(stages * 1060);
            resp.setDiscountAmount(0);

            List<TrialStagePlan> stagePlans = new ArrayList<>();
            for (int i = 1; i <= stages; i++) {
                TrialStagePlan plan = new TrialStagePlan();
                plan.setStageNo(i);
                plan.setPrincipal(1000);
                plan.setInterest(50);
                plan.setWarrantyFee(10);
                plan.setTotalAmount(1060);
                plan.setRepaymentDate(getRepaymentDate(i));
                stagePlans.add(plan);
            }
            resp.setTrialStagePlans(stagePlans);

            return resp;
        }

        /**
         * 构建 LeLoanTrialResp
         */
        public LeLoanTrialResp buildLeLoanTrialResp(int stages, int principal) {
            LeLoanTrialResp resp = new LeLoanTrialResp();
            resp.setProductCd("PRODUCT_001");
            resp.setAnnualFeeRate(new BigDecimal("0.36"));
            resp.setTotalStage(stages);
            resp.setPrincipal(principal);
            resp.setTotalInterest(stages * 50);
            resp.setTotalWarrantyFee(stages * 10);
            resp.setTotalAmount(principal + stages * 60);
            resp.setDiscountAmount(0);

            List<TrialStagePlanForTrialResp> stagePlans = new ArrayList<>();
            int principalPerStage = principal / stages;
            for (int i = 1; i <= stages; i++) {
                TrialStagePlanForTrialResp plan = TrialStagePlanForTrialResp.builder()
                    .stageNo(i)
                    .principal(principalPerStage)
                    .interest(50)
                    .warrantyFee(10)
                    .totalAmount(principalPerStage + 60)
                    .repaymentDate(getRepaymentDate(i))
                    .build();
                stagePlans.add(plan);
            }
            resp.setTrialStagePlanForTrialRespList(stagePlans);

            return resp;
        }

        /**
         * 构建额外费用试算响应
         */
        public LoanExtraFeeTrialResp buildLoanExtraFeeTrialResp(int stages) {
            LoanExtraFeeTrialResp resp = new LoanExtraFeeTrialResp();
            resp.setTotalInterest(stages * 60); // 增加的利息
            resp.setTotalWarrantyFee(stages * 12); // 增加的担保费
            resp.setTotalAmount(stages * 1000 + stages * 72);
            resp.setTotalExtraFee(stages * 10); // 额外费用
            resp.setDiscountAmount(0);

            List<ExtraTrialPlan> extraPlans = new ArrayList<>();
            for (int i = 1; i <= stages; i++) {
                ExtraTrialPlan plan = new ExtraTrialPlan();
                plan.setStageNo(i);
                plan.setPrincipal(1000);
                plan.setInterest(60);
                plan.setOriginalInterest(60);
                plan.setCouponInterest(0);
                plan.setWarrantyFee(12);
                plan.setOriginalWarrantyFee(12);
                plan.setCouponWarrantyFee(0);
                plan.setExtraFee(10);
                plan.setOriginalExtraFee(10);
                plan.setCouponExtraFee(0);
                plan.setTotalAmount(1072);
                plan.setOriginalTotalAmount(1072);
                extraPlans.add(plan);
            }
            resp.setTrialStagePlans(extraPlans);

            return resp;
        }

        /**
         * 转换 TrialStagePlanForTrialResp 到 TrialStagePlan
         */
        public TrialStagePlan convertToTrialStagePlan(TrialStagePlanForTrialResp source) {
            TrialStagePlan target = new TrialStagePlan();
            target.setStageNo(source.getStageNo());
            target.setPrincipal(source.getPrincipal());
            target.setInterest(source.getInterest());
            target.setWarrantyFee(source.getWarrantyFee());
            target.setTotalAmount(source.getTotalAmount());
            target.setRepaymentDate(source.getRepaymentDate());
            return target;
        }

        /**
         * 获取还款日期（当前日期 + 期数个月）
         */
        private Date getRepaymentDate(int stageNo) {
            long currentTime = System.currentTimeMillis();
            long monthInMillis = 30L * 24 * 60 * 60 * 1000; // 30天
            return new Date(currentTime + stageNo * monthInMillis);
        }
    }
}