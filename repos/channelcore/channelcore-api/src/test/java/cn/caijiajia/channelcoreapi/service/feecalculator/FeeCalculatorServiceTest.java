package cn.caijiajia.channelcoreapi.service.feecalculator;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendScene;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductGroupMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductSubMappingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.feecalculator.IFeeCalculatorDelegator;
import cn.caijiajia.channelcoreapi.integration.productconfig.IProductConfigDelegator;
import cn.caijiajia.channelcoreapi.service.FeeCalculatorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    /**
     * 测试正常流程，所有参数有效，试算成功
     */
    @Test
    void testGetLoanTrial_Success() {
        // 准备测试数据
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setAmount(10000);
        lendTrialApplyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        lendTrialApplyBO.setChannel("testChannel");
        lendTrialApplyBO.setChannelLendTrialSerial("serial123");
        lendTrialApplyBO.setUid("user123");
        lendTrialApplyBO.setStage(12);
        lendTrialApplyBO.setLendScene(LendScene.LEND);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("product123");

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);
        when(delegatorFactory.getDelegator(IProductConfigDelegator.class)).thenReturn(productConfigDelegator);

        // Mock ProductConfigDelegator
        ProductGroupMappingBO productGroupMapping = new ProductGroupMappingBO();
        productGroupMapping.setProductGroup("group123");
        ProductMappingBO productMapping = new ProductMappingBO();
        productMapping.setProductCd("product123");
        ProductSubMappingBO subMapping = new ProductSubMappingBO();
        subMapping.setStage(12);
        subMapping.setProductSubCd("sub123");
        productMapping.setSubMappings(Arrays.asList(subMapping));
        productGroupMapping.setProductMappings(Arrays.asList(productMapping));
        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(productGroupMapping);

        // Mock FeeCalculatorDelegator
        FeeCalculatorLoanTrialResultBO loanTrialResultBO = new FeeCalculatorLoanTrialResultBO();
        loanTrialResultBO.setAnnualFeeRate(new BigDecimal("0.12"));
        loanTrialResultBO.setTotalAmount(11200);
        loanTrialResultBO.setPrincipal(10000);
        loanTrialResultBO.setTotalInterest(1200);
        loanTrialResultBO.setTotalWarrantyFee(0);
        loanTrialResultBO.setTotalStage(12);
        loanTrialResultBO.setUid("user123");

        FeeCalculatorLoanTrialResultBO.TrialStagePlan plan1 = new FeeCalculatorLoanTrialResultBO.TrialStagePlan();
        plan1.setStageNo(1);
        plan1.setRepaymentDate(new Date());
        plan1.setTotalAmount(1000);
        plan1.setPrincipal(800);
        plan1.setInterest(200);
        plan1.setWarrantyFee(0);

        FeeCalculatorLoanTrialResultBO.TrialStagePlan plan2 = new FeeCalculatorLoanTrialResultBO.TrialStagePlan();
        plan2.setStageNo(2);
        plan2.setRepaymentDate(new Date());
        plan2.setTotalAmount(1000);
        plan2.setPrincipal(800);
        plan2.setInterest(200);
        plan2.setWarrantyFee(0);

        loanTrialResultBO.setTrialStagePlans(Arrays.asList(plan1, plan2));

        when(feeCalculatorDelegator.getLoanTrial(any())).thenReturn(loanTrialResultBO);

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendTrialStatus.SUCCESS, result.getLendTrialStatus());
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), result.getMsg());
        assertEquals(12, result.getTotalStage());
        assertEquals(new BigDecimal("0.12"), result.getInterestRate());
        assertEquals(11200, result.getAmount());
        assertEquals(10000, result.getPrincipal());
        assertEquals(1200, result.getFee());
        assertEquals(0, result.getWarrantyFee());
        assertNotNull(result.getRepayPlanList());
        assertEquals(2, result.getRepayPlanList().size());
    }

    /**
     * 测试lendScene为null，使用默认值
     */
    @Test
    void testGetLoanTrial_LendSceneIsNull() {
        // 准备测试数据
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setAmount(10000);
        lendTrialApplyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        lendTrialApplyBO.setChannel("testChannel");
        lendTrialApplyBO.setChannelLendTrialSerial("serial123");
        lendTrialApplyBO.setUid("user123");
        lendTrialApplyBO.setStage(12);
        lendTrialApplyBO.setLendScene(null); // 设置为null

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("product123");

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);
        when(delegatorFactory.getDelegator(IProductConfigDelegator.class)).thenReturn(productConfigDelegator);

        // Mock ProductConfigDelegator
        ProductGroupMappingBO productGroupMapping = new ProductGroupMappingBO();
        productGroupMapping.setProductGroup("group123");
        ProductMappingBO productMapping = new ProductMappingBO();
        productMapping.setProductCd("product123");
        ProductSubMappingBO subMapping = new ProductSubMappingBO();
        subMapping.setStage(12);
        subMapping.setProductSubCd("sub123");
        productMapping.setSubMappings(Arrays.asList(subMapping));
        productGroupMapping.setProductMappings(Arrays.asList(productMapping));
        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(productGroupMapping);

        // Mock FeeCalculatorDelegator
        FeeCalculatorLoanTrialResultBO loanTrialResultBO = new FeeCalculatorLoanTrialResultBO();
        loanTrialResultBO.setAnnualFeeRate(new BigDecimal("0.12"));
        loanTrialResultBO.setTotalAmount(11200);
        loanTrialResultBO.setPrincipal(10000);
        loanTrialResultBO.setTotalInterest(1200);
        loanTrialResultBO.setTotalWarrantyFee(0);
        loanTrialResultBO.setTotalStage(12);

        FeeCalculatorLoanTrialResultBO.TrialStagePlan plan = new FeeCalculatorLoanTrialResultBO.TrialStagePlan();
        plan.setStageNo(1);
        plan.setRepaymentDate(new Date());
        plan.setTotalAmount(1000);
        plan.setPrincipal(800);
        plan.setInterest(200);
        plan.setWarrantyFee(0);
        loanTrialResultBO.setTrialStagePlans(Arrays.asList(plan));

        when(feeCalculatorDelegator.getLoanTrial(any())).thenReturn(loanTrialResultBO);

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendScene.LEND, result.getLendScene());
    }

    /**
     * 测试uid为空，使用默认UUID
     */
    @Test
    void testGetLoanTrial_UidIsEmpty() {
        // 准备测试数据
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setAmount(10000);
        lendTrialApplyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        lendTrialApplyBO.setChannel("testChannel");
        lendTrialApplyBO.setChannelLendTrialSerial("serial123");
        lendTrialApplyBO.setUid(null); // 设置为null
        lendTrialApplyBO.setStage(12);
        lendTrialApplyBO.setLendScene(LendScene.LEND);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("product123");

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);
        when(delegatorFactory.getDelegator(IProductConfigDelegator.class)).thenReturn(productConfigDelegator);

        // Mock ProductConfigDelegator
        ProductGroupMappingBO productGroupMapping = new ProductGroupMappingBO();
        productGroupMapping.setProductGroup("group123");
        ProductMappingBO productMapping = new ProductMappingBO();
        productMapping.setProductCd("product123");
        ProductSubMappingBO subMapping = new ProductSubMappingBO();
        subMapping.setStage(12);
        subMapping.setProductSubCd("sub123");
        productMapping.setSubMappings(Arrays.asList(subMapping));
        productGroupMapping.setProductMappings(Arrays.asList(productMapping));
        when(productConfigDelegator.mapApiAssetProductGroup()).thenReturn(productGroupMapping);

        // Mock FeeCalculatorDelegator
        FeeCalculatorLoanTrialResultBO loanTrialResultBO = new FeeCalculatorLoanTrialResultBO();
        loanTrialResultBO.setAnnualFeeRate(new BigDecimal("0.12"));
        loanTrialResultBO.setTotalAmount(11200);
        loanTrialResultBO.setPrincipal(10000);
        loanTrialResultBO.setTotalInterest(1200);
        loanTrialResultBO.setTotalWarrantyFee(0);
        loanTrialResultBO.setTotalStage(12);
        // 不设置uid，模拟返回null

        FeeCalculatorLoanTrialResultBO.TrialStagePlan plan = new FeeCalculatorLoanTrialResultBO.TrialStagePlan();
        plan.setStageNo(1);
        plan.setRepaymentDate(new Date());
        plan.setTotalAmount(1000);
        plan.setPrincipal(800);
        plan.setInterest(200);
        plan.setWarrantyFee(0);
        // 不设置uid，模拟返回null
        loanTrialResultBO.setTrialStagePlans(Arrays.asList(plan));

        when(feeCalculatorDelegator.getLoanTrial(any())).thenReturn(loanTrialResultBO);

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试feeCalculatorDelegator.getLoanTrial()返回null
     */
    @Test
    void testGetLoanTrial_FeeCalculatorReturnsNull() {
        // 准备测试数据
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setAmount(10000);
        lendTrialApplyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        lendTrialApplyBO.setChannel("testChannel");
        lendTrialApplyBO.setChannelLendTrialSerial("serial123");
        lendTrialApplyBO.setUid("user123");
        lendTrialApplyBO.setStage(12);
        lendTrialApplyBO.setLendScene(LendScene.LEND);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("product123");

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);

        // Mock FeeCalculatorDelegator返回null
        when(feeCalculatorDelegator.getLoanTrial(any())).thenReturn(null);

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR, result.getCode());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR.getMsg(), result.getMsg());
    }

    /**
     * 测试feeCalculatorDelegator.getLoanTrial()返回对象但trialStagePlans为空
     */
    @Test
    void testGetLoanTrial_FeeCalculatorReturnsEmptyPlans() {
        // 准备测试数据
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setAmount(10000);
        lendTrialApplyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        lendTrialApplyBO.setChannel("testChannel");
        lendTrialApplyBO.setChannelLendTrialSerial("serial123");
        lendTrialApplyBO.setUid("user123");
        lendTrialApplyBO.setStage(12);
        lendTrialApplyBO.setLendScene(LendScene.LEND);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("product123");

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);

        // Mock FeeCalculatorDelegator返回空计划
        FeeCalculatorLoanTrialResultBO loanTrialResultBO = new FeeCalculatorLoanTrialResultBO();
        loanTrialResultBO.setTrialStagePlans(null); // 设置为null
        when(feeCalculatorDelegator.getLoanTrial(any())).thenReturn(loanTrialResultBO);

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR, result.getCode());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR.getMsg(), result.getMsg());
    }

    /**
     * 测试feeCalculatorDelegator.getLoanTrial()抛出ApiBizException
     */
    @Test
    void testGetLoanTrial_FeeCalculatorThrowsApiBizException() {
        // 准备测试数据
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setAmount(10000);
        lendTrialApplyBO.setAnnualFeeRate(new BigDecimal("0.12"));
        lendTrialApplyBO.setChannel("testChannel");
        lendTrialApplyBO.setChannelLendTrialSerial("serial123");
        lendTrialApplyBO.setUid("user123");
        lendTrialApplyBO.setStage(12);
        lendTrialApplyBO.setLendScene(LendScene.LEND);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setProductCode("product123");

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IFeeCalculatorDelegator.class)).thenReturn(feeCalculatorDelegator);

        // Mock FeeCalculatorDelegator抛出异常
        when(feeCalculatorDelegator.getLoanTrial(any()))
                .thenThrow(new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "系统异常"));

        // 执行测试
        LendTrialResultBO result = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendConfig);

        // 验证结果
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(ResponseEnum.LEND_TRIAL_ERROR, result.getCode());
        assertTrue(result.getMsg().contains("系统异常"));
    }
}