package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.PreLendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductGroupMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductSubMappingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.feecalculator.IFeeCalculatorDelegator;
import cn.caijiajia.channelcoreapi.integration.productconfig.IProductConfigDelegator;
import cn.caijiajia.channelcoreapi.service.FeeCalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 算费服务调用测试
 *
 * @author liuchenglong
 * @date 2025-07-01 18:30
 */
@ExtendWith(MockitoExtension.class)
class FeeCalculatorServiceTest {
    @InjectMocks
    private FeeCalculatorService feeCalculatorService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private IFeeCalculatorDelegator feeCalculatorDelegator;

    @Mock
    private IProductConfigDelegator productConfigDelegator;

    @BeforeEach
    void setUp() {
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);
        when(delegatorFactory.getDelegator(IProductConfigDelegator.class)).thenReturn(productConfigDelegator);
    }

    /**
     * 测试正常流程：成功获取试算结果
     */
    @Test
    void testLoanTrial_Success() {
        // 准备测试数据
        PreLendTrialApplyBO applyBO = new PreLendTrialApplyBO();
        applyBO.setAmount(10000);
        applyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        applyBO.setChannel("CHANNEL_A");
        applyBO.setStage(12);
        applyBO.setUid("UID123");
        applyBO.setChannelLendTrialSerial("SERIAL_001");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("PRODUCT_X");

        // 模拟产品组映射
        ProductSubMappingBO subMapping = new ProductSubMappingBO();
        subMapping.setProductSubCd("SUB_CD_12");
        subMapping.setStage(12);

        ProductMappingBO productMapping = new ProductMappingBO();
        productMapping.setSubMappings(Collections.singletonList(subMapping));

        ProductGroupMappingBO groupMapping = new ProductGroupMappingBO();
        groupMapping.setProductGroup("GROUP_A");
        groupMapping.setProductMappings(Collections.singletonList(productMapping));
        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(groupMapping);

        // 模拟试算结果
        FeeCalculatorLoanTrialResultBO trialResult = new FeeCalculatorLoanTrialResultBO();
        trialResult.setTotalAmount(11200)
                .setPrincipal(10000)
                .setTotalInterest(1200)
                .setTotalWarrantyFee(0)
                .setAnnualFeeRate(new BigDecimal("0.12"));

        List<FeeCalculatorLoanTrialResultBO.TrialStagePlan> stagePlans = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            FeeCalculatorLoanTrialResultBO.TrialStagePlan plan = new FeeCalculatorLoanTrialResultBO.TrialStagePlan();
            plan.setStageNo(i)
                    .setPrincipal(833)
                    .setInterest(100)
                    .setWarrantyFee(0)
                    .setTotalAmount(933)
                    .setRepaymentDate(new Date());
            stagePlans.add(plan);
        }
        trialResult.setTrialStagePlans(stagePlans);

        when(feeCalculatorDelegator.getLoanTrial(any(FeeCalculatorLoanTrialBO.class))).thenReturn(trialResult);

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.loanTrial(applyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendTrialStatus.SUCCESS, result.getLendTrialStatus());
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals(Integer.valueOf(11200), result.getAmount());
        assertEquals(Integer.valueOf(12), result.getTotalStage());
        assertEquals(new BigDecimal("0.12"), result.getInterestRate());
        assertNotNull(result.getRepayPlanList());
        assertEquals(12, result.getRepayPlanList().size());
    }

    /**
     * 测试 getLoanTrial 返回 null 的情况
     */
    @Test
    void testLoanTrial_NullResult() {
        PreLendTrialApplyBO applyBO = new PreLendTrialApplyBO();
        applyBO.setAmount(10000);
        applyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        applyBO.setChannel("CHANNEL_A");
        applyBO.setStage(12);
        applyBO.setUid("UID123");
        applyBO.setChannelLendTrialSerial("SERIAL_001");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("PRODUCT_X");

        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(null);
        when(feeCalculatorDelegator.getLoanTrial(any(FeeCalculatorLoanTrialBO.class))).thenReturn(null);

        LendTrialResultBO result = feeCalculatorService.loanTrial(applyBO, lendConfig);

        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR, result.getCode());
        assertNull(result.getRepayPlanList());
    }

    /**
     * 测试 getLoanTrial 返回空的 trialStagePlans
     */
    @Test
    void testLoanTrial_EmptyStagePlans() {
        PreLendTrialApplyBO applyBO = new PreLendTrialApplyBO();
        applyBO.setAmount(10000);
        applyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        applyBO.setChannel("CHANNEL_A");
        applyBO.setStage(12);
        applyBO.setUid("UID123");
        applyBO.setChannelLendTrialSerial("SERIAL_001");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("PRODUCT_X");

        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(mock(ProductGroupMappingBO.class));

        FeeCalculatorLoanTrialResultBO trialResult = new FeeCalculatorLoanTrialResultBO();
        trialResult.setTrialStagePlans(Collections.emptyList());

        when(feeCalculatorDelegator.getLoanTrial(any(FeeCalculatorLoanTrialBO.class))).thenReturn(trialResult);

        LendTrialResultBO result = feeCalculatorService.loanTrial(applyBO, lendConfig);

        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR, result.getCode());
        assertNull(result.getRepayPlanList());
    }

    /**
     * 测试 getLoanTrial 抛出异常的情况
     */
    @Test
    void testLoanTrial_ExceptionThrown() {
        PreLendTrialApplyBO applyBO = new PreLendTrialApplyBO();
        applyBO.setAmount(10000);
        applyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        applyBO.setChannel("CHANNEL_A");
        applyBO.setStage(12);
        applyBO.setUid("UID123");
        applyBO.setChannelLendTrialSerial("SERIAL_001");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("PRODUCT_X");

        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(mock(ProductGroupMappingBO.class));
        when(feeCalculatorDelegator.getLoanTrial(any(FeeCalculatorLoanTrialBO.class)))
                .thenThrow(new ApiBizException(ResponseEnum.LEND_TRIAL_ERROR, "模拟异常"));

        LendTrialResultBO result = feeCalculatorService.loanTrial(applyBO, lendConfig);

        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR, result.getCode());
        assertTrue(result.getMsg() != null && result.getMsg().contains("模拟异常"));
        assertNull(result.getRepayPlanList());
    }
}
