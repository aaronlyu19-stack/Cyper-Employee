package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.config.service.handle.RepayFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.Lend.YqgLendTrialResponse;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;

/**
 * YqgLendTrialConvertServiceImpl 单元测试类
 * 测试方法：getCustomerIRR(BigDecimal customerIRR), convertToDto
 *
 * @author liuchenglong
 * @date 2025-10-30
 */
public class YqgLendTrialConvertServiceImplTest {

    @InjectMocks
    private YqgLendTrialConvertServiceImpl yqgLendTrialConvertService;

    @Mock
    private RepayFieldHandleService repayFieldHandleService;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    /**
     * 测试用例 TC001: 输入为 null，期望返回 null
     */
    @Test
    public void testGetCustomerIRR_WhenInputIsNull_ThenReturnNull() {
        // When
        BigDecimal result = yqgLendTrialConvertService.getCustomerIRR(null);

        // Then
        assertNull(result);
    }

    /**
     * 测试用例 TC002: 输入为 50，期望返回 0.5000
     */
    @Test
    public void testGetCustomerIRR_WhenInputIs50_ThenReturn0_5000() {
        // Given
        BigDecimal input = new BigDecimal("50");
        BigDecimal expected = new BigDecimal("0.5000");

        // When
        BigDecimal result = yqgLendTrialConvertService.getCustomerIRR(input);

        // Then
        assertNotNull("结果不应为 null", result);
        assertEquals("50 / 100 应等于 0.5000", expected, result);
    }

    /**
     * 测试用例 TC003: 输入为 33.33，期望返回 0.3333（四舍五入）
     */
    @Test
    public void testGetCustomerIRR_WhenInputIs33_33_ThenReturn0_3333() {
        // Given
        BigDecimal input = new BigDecimal("33.33");
        BigDecimal expected = new BigDecimal("0.3333");

        // When
        BigDecimal result = yqgLendTrialConvertService.getCustomerIRR(input);

        // Then
        assertNotNull("结果不应为 null", result);
        assertEquals("33.33 / 100 应等于 0.3333（保留4位小数）", expected, result);
    }

    /**
     * 测试正常借款试算（非权益借款）
     */
    @Test
    public void testConvertToDto_NormalLending() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        Object resp = createMockYqgLendTrialResponse();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertEquals(new BigDecimal("0.1200"), result.getRate());
        org.junit.Assert.assertEquals(300000, (int) result.getPrincipal());
        org.junit.Assert.assertEquals(5001, (int) result.getInterest());
        org.junit.Assert.assertEquals(4998, (int) result.getServiceFee());
        org.junit.Assert.assertEquals(999, (int) result.getOtherFee()); // 0 + 999 (totalAmcFee)
        org.junit.Assert.assertNotNull(result.getRemark());
        org.junit.Assert.assertTrue(result.getRemark().contains("债务管理费9.99元"));
        org.junit.Assert.assertEquals(3, result.getDetailPlans().size());
    }

    /**
     * 测试权益借款试算（完整权益信息）
     */
    @Test
    public void testConvertToDto_EquityLending_WithCompleteInfo() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithEquity();
        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // Mock 依赖服务
        Mockito.when(repayFieldHandleService.yqgCanPrepay(any(RepayFieldHandleVo.class)))
                .thenReturn(1);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertEquals(300000, (int) result.getActualAmount());
        org.junit.Assert.assertEquals(310000, (int) result.getAmount());
        org.junit.Assert.assertEquals(300000, (int) result.getPrincipal());
        org.junit.Assert.assertEquals(5000, (int) result.getInterest());
        org.junit.Assert.assertEquals(5000, (int) result.getServiceFee());
        org.junit.Assert.assertEquals(0, (int) result.getOtherFee());
        org.junit.Assert.assertEquals(1, (int) result.getCanPrepay());
        org.junit.Assert.assertEquals(new BigDecimal("0.1200"), result.getRate());

        // 验证权益信息
        org.junit.Assert.assertNotNull(result.getRightInfo());
        org.junit.Assert.assertEquals("http://equity.url", result.getRightInfo().getUrl());
        org.junit.Assert.assertEquals(10000, (int) result.getRightInfo().getAmount());
        org.junit.Assert.assertEquals(1, (int) result.getRightInfo().getType());
        org.junit.Assert.assertEquals("400-123-4567", result.getRightInfo().getPhone());
        org.junit.Assert.assertEquals(5, (int) result.getRightInfo().getFundCode());

        // 验证分期计划
        org.junit.Assert.assertNotNull(result.getDetailPlans());
        org.junit.Assert.assertEquals(3, result.getDetailPlans().size());
    }

    /**
     * 测试权益借款试算（权益信息不完整）
     */
    @Test
    public void testConvertToDto_EquityLending_WithIncompleteInfo() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithoutEquity();
        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, (int) result.getStatus()); // 不支持借款
        assertEquals(0, (int) result.getOtherFee()); // status=2时，otherFee应该为0
    }

    /**
     * 测试权益借款试算（equityLendTrialInfo为null）
     */
    @Test
    public void testConvertToDto_EquityLending_NullEquityInfo() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setEquityLendTrialInfo(null);
        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(2, (int) result.getStatus());
    }

    /**
     * 测试AMC费用计算和remark生成
     */
    @Test
    public void testConvertToDto_AmcFeeCalculation() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setTotalAmcFee(500); // 总AMC费用500分

        // 设置每期的AMC费用
        responseBody.getRepayPlans().get(0).setAmcFee(100);
        responseBody.getRepayPlans().get(1).setAmcFee(200);
        responseBody.getRepayPlans().get(2).setAmcFee(200);

        Object resp = createMockYqgLendTrialResponse();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertEquals(500, (int) result.getOtherFee()); // 0 + 500 (totalAmcFee)

        // 验证remark包含债务管理费
        org.junit.Assert.assertNotNull(result.getRemark());
        org.junit.Assert.assertTrue(result.getRemark().contains("债务管理费5.00元"));

        // 验证每期的otherFee和remark
        List<YqgLendTrialResponse.StagePlan> plans = result.getDetailPlans();
        org.junit.Assert.assertEquals(100, (int) plans.get(0).getOtherFee());
        org.junit.Assert.assertEquals(200, (int) plans.get(1).getOtherFee());
        org.junit.Assert.assertEquals(200, (int) plans.get(2).getOtherFee());

        org.junit.Assert.assertTrue(plans.get(0).getRemark().contains("债务管理费1.00元"));
        org.junit.Assert.assertTrue(plans.get(1).getRemark().contains("债务管理费2.00元"));
        org.junit.Assert.assertTrue(plans.get(2).getRemark().contains("债务管理费2.00元"));
    }

    /**
     * 测试AMC费用为null的情况
     */
    @Test
    public void testConvertToDto_NullAmcFee() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setTotalAmcFee(null);
        responseBody.getRepayPlans().forEach(plan -> plan.setAmcFee(null));

        Object resp = createMockYqgLendTrialResponse();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果 - null应该被转换为0
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertEquals(0, (int) result.getOtherFee()); // 0 + 0 (null转为0)

        // 验证每期的otherFee为0
        result.getDetailPlans().forEach(plan -> {
            org.junit.Assert.assertEquals(0, (int) plan.getOtherFee());
            org.junit.Assert.assertTrue(plan.getRemark().contains("债务管理费0.00元"));
        });
    }

    /**
     * 测试customerIRR为null的情况
     */
    @Test
    public void testConvertToDto_NullCustomerIRR() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setCustomerIRR(null);

        Object resp = createMockYqgLendTrialResponse();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertNull(result.getRate()); // customerIRR为null时，rate应该为null
    }

    /**
     * 测试repayPlans为空列表的情况
     */
    @Test
    public void testConvertToDto_EmptyRepayPlans() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setRepayPlans(Collections.emptyList());
        responseBody.setTotalAmcFee(0); // 空列表时，总AMC费用应该为0

        // 创建空的详细计划的响应
        Object resp = createMockYqgLendTrialResponseWithEmptyPlans();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果 - 不应该抛出异常
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertEquals(0, (int) result.getOtherFee()); // 空列表生成空Map，totalAmcFee为0
    }

    /**
     * 测试repayPlans为null的情况
     */
    @Test
    public void testConvertToDto_NullRepayPlans() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setRepayPlans(null);
        responseBody.setTotalAmcFee(0); // null时，总AMC费用应该为0

        // 创建空的详细计划的响应
        Object resp = createMockYqgLendTrialResponseWithEmptyPlans();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果 - 不应该抛出异常
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertEquals(0, (int) result.getOtherFee()); // null转为空列表，totalAmcFee为0
    }

    /**
     * 测试权益借款的利率计算
     */
    @Test
    public void testConvertToDto_EquityLending_RateCalculation() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithEquity();

        // 设置不同的利率
        responseBody.getEquityLendTrialInfo().getLendTrialInfo().setInterestRate(new BigDecimal("15.5")); // 15.5%

        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // Mock 依赖服务
        Mockito.when(repayFieldHandleService.yqgCanPrepay(any(RepayFieldHandleVo.class)))
                .thenReturn(1);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(new BigDecimal("0.1550"), result.getRate()); // 15.5 / 100 = 0.155
    }

    /**
     * 测试权益信息equityUrlList为空的情况
     */
    @Test
    public void testConvertToDto_EquityLending_EmptyEquityUrlList() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithEquity();
        responseBody.getEquityLendTrialInfo().getEquityInfo().setEquityUrlList(Collections.emptyList());

        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // Mock 依赖服务
        Mockito.when(repayFieldHandleService.yqgCanPrepay(any(RepayFieldHandleVo.class)))
                .thenReturn(1);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());
        org.junit.Assert.assertNotNull(result.getRightInfo());
        org.junit.Assert.assertNull(result.getRightInfo().getUrl()); // equityUrlList为空时，url应该为null
    }

    /**
     * 测试权益借款的repayPlanList为null
     * 注意：当repayPlanList为null时，detailPlans也为null，
     * 但在AMC费用计算时(line 149)会抛出NullPointerException
     */
    @Test(expected = NullPointerException.class)
    public void testConvertToDto_EquityLending_NullRepayPlanList() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithEquity();
        responseBody.getEquityLendTrialInfo().getLendTrialInfo().setRepayPlanList(null);

        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // Mock 依赖服务
        Mockito.when(repayFieldHandleService.yqgCanPrepay(any(RepayFieldHandleVo.class)))
                .thenReturn(1);

        // 执行测试 - 应该抛出 NullPointerException
        yqgLendTrialConvertService.convertToDto(responseBody, resp, request);
    }

    /**
     * 测试repayFieldHandleService.yqgCanPrepay的调用
     */
    @Test
    public void testConvertToDto_VerifyYqgCanPrepayCall() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithEquity();
        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // Mock 依赖服务
        Mockito.when(repayFieldHandleService.yqgCanPrepay(any(RepayFieldHandleVo.class)))
                .thenReturn(0); // 不支持提前还款

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证服务调用
        ArgumentCaptor<RepayFieldHandleVo> captor = ArgumentCaptor.forClass(RepayFieldHandleVo.class);
        Mockito.verify(repayFieldHandleService).yqgCanPrepay(captor.capture());

        // 验证参数
        RepayFieldHandleVo capturedVo = captor.getValue();
        org.junit.Assert.assertEquals(SystemConstant.YQG_ROUTENAME, capturedVo.getChannel());

        // 验证结果
        org.junit.Assert.assertEquals(0, (int) result.getCanPrepay());
    }

    /**
     * 测试periodNo重复时的Map生成（取第一个值）
     */
    @Test
    public void testConvertToDto_DuplicatePeriodNo() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);

        // 添加重复的periodNo
        LendTrialPlanResponse duplicatePlan = new LendTrialPlanResponse();
        duplicatePlan.setPeriodNo(1);
        duplicatePlan.setAmcFee(999); // 这个值应该被忽略
        responseBody.getRepayPlans().add(duplicatePlan);

        Object resp = createMockYqgLendTrialResponse();

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果 - 不应该抛出异常
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(1, (int) result.getStatus());

        // 第一期的amcFee应该是333（第一个值），不是999
        org.junit.Assert.assertEquals(333, (int) result.getDetailPlans().get(0).getOtherFee());
    }

    /**
     * 测试固定利率开关关闭时，totalAmcFee > 0，利率不变
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_Off_WithAmcFee() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setCustomerIRR(new BigDecimal("15.0")); // 15%
        responseBody.setTotalAmcFee(1000); // 总AMC费用1000分

        Object resp = createMockYqgLendTrialResponse();

        // Mock 开关为关闭状态
        Mockito.when(configsUtil.getChannelCoreSwitch(eq(SystemConstant.YQG_ROUTENAME), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(false);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, (int) result.getStatus());
        // 验证利率保持原值，未被修改为固定值
        assertEquals(new BigDecimal("0.1500"), result.getRate());
        assertEquals(1000, (int) result.getOtherFee());
    }

    /**
     * 测试固定利率开关开启且totalAmcFee > 0时，利率被修改为0.2399
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_WithAmcFee() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setCustomerIRR(new BigDecimal("15.0")); // 原始15%
        responseBody.setTotalAmcFee(1000); // 总AMC费用1000分

        Object resp = createMockYqgLendTrialResponse();

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(eq(SystemConstant.YQG_ROUTENAME), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(true);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, (int) result.getStatus());
        // 验证利率被修改为固定值0.2399
        assertEquals(new BigDecimal("0.2399"), result.getRate());
        assertEquals(1000, (int) result.getOtherFee());

        // 验证开关被调用
        Mockito.verify(configsUtil).getChannelCoreSwitch(eq(SystemConstant.YQG_ROUTENAME), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE));
    }

    /**
     * 测试固定利率开关开启但totalAmcFee = 0时，利率不变
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_WithoutAmcFee() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setCustomerIRR(new BigDecimal("15.0")); // 15%
        responseBody.setTotalAmcFee(0); // 总AMC费用为0

        Object resp = createMockYqgLendTrialResponse();

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(eq(SystemConstant.YQG_ROUTENAME), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(true);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, (int) result.getStatus());
        // 验证利率保持原值，因为totalAmcFee = 0
        assertEquals(new BigDecimal("0.1500"), result.getRate());
        assertEquals(0, (int) result.getOtherFee());
    }

    /**
     * 测试固定利率开关开启但totalAmcFee为null时，利率不变
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_WithNullAmcFee() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.N);
        LendTrialResponse responseBody = createMockLendTrialResponse(false);
        responseBody.setCustomerIRR(new BigDecimal("15.0")); // 15%
        responseBody.setTotalAmcFee(null); // 总AMC费用为null

        Object resp = createMockYqgLendTrialResponse();

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(eq(SystemConstant.YQG_ROUTENAME), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(true);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, (int) result.getStatus());
        // 验证利率保持原值，因为totalAmcFee为null会被转为0
        assertEquals(new BigDecimal("0.1500"), result.getRate());
        assertEquals(0, (int) result.getOtherFee());
    }

    /**
     * 测试固定利率开关开启且status=2时，不应用固定利率
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_StatusNotSuccess() {
        // 准备测试数据
        LendTrialRequest request = createMockLendTrialRequest(Indicator.Y);
        LendTrialResponse responseBody = createMockLendTrialResponseWithoutEquity();
        responseBody.setTotalAmcFee(1000); // 总AMC费用1000分
        Object resp = JSON.parseObject(JSON.toJSONString(responseBody));

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(eq(SystemConstant.YQG_ROUTENAME), eq(SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE)))
                .thenReturn(true);

        // 执行测试
        YqgLendTrialResponse result = (YqgLendTrialResponse) yqgLendTrialConvertService.convertToDto(responseBody, resp, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, (int) result.getStatus()); // status=2，不支持借款
        // 由于status不是1，固定利率逻辑不应该执行
        assertEquals(0, (int) result.getOtherFee());
    }

    /**
     * 辅助方法：创建 Mock 的 LendTrialRequest
     */
    private LendTrialRequest createMockLendTrialRequest(Indicator channelSupportEquityLend) {
        LendTrialRequest request = new LendTrialRequest();
        request.setUserId("USER-001");
        request.setChannelSupportEquityLend(channelSupportEquityLend);
        return request;
    }

    /**
     * 辅助方法：创建 Mock 的 LendTrialResponse（普通借款）
     */
    private LendTrialResponse createMockLendTrialResponse(boolean withOtherFee) {
        LendTrialResponse response = new LendTrialResponse();
        response.setCustomerIRR(new BigDecimal("12.0")); // 12%
        response.setPrincipal(300000);
        response.setFee(5001);
        response.setWarrantyFee(4998);
        response.setTotalAmcFee(999);

        // 创建还款计划
        List<LendTrialPlanResponse> repayPlans = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            LendTrialPlanResponse plan = new LendTrialPlanResponse();
            plan.setPeriodNo(i);
            plan.setDueTime(System.currentTimeMillis() + i * 30L * 24 * 60 * 60 * 1000);
            plan.setAmount(103333);
            plan.setPrincipal(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            plan.setAmcFee(333);
            repayPlans.add(plan);
        }
        response.setRepayPlans(repayPlans);

        return response;
    }

    /**
     * 辅助方法：创建 Mock 的 YqgLendTrialResponse（作为resp参数）
     * 注意：这里使用Map来构造，避免MoneyParser序列化问题
     */
    private Object createMockYqgLendTrialResponse() {
        // 使用Map来构造对象，避免MoneyParser导致的序列化/反序列化问题
        String jsonStr = "{"
                + "\"loan_trial_status\":1,"
                + "\"principal\":300000,"
                + "\"interest\":5001,"
                + "\"service_fee\":4998,"
                + "\"other_fee\":0,"
                + "\"detail_plans\":["
                + "{\"period_no\":1,\"due_time\":" + (System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000) + ",\"amount\":103333,\"principal\":100000,\"interest\":1667,\"service_fee\":1666,\"other_fee\":0},"
                + "{\"period_no\":2,\"due_time\":" + (System.currentTimeMillis() + 60L * 24 * 60 * 60 * 1000) + ",\"amount\":103333,\"principal\":100000,\"interest\":1667,\"service_fee\":1666,\"other_fee\":0},"
                + "{\"period_no\":3,\"due_time\":" + (System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000) + ",\"amount\":103333,\"principal\":100000,\"interest\":1667,\"service_fee\":1666,\"other_fee\":0}"
                + "]"
                + "}";
        return JSON.parseObject(jsonStr);
    }

    /**
     * 辅助方法：创建 Mock 的 YqgLendTrialResponse（空detail_plans）
     * 用于测试空repayPlans的情况
     */
    private Object createMockYqgLendTrialResponseWithEmptyPlans() {
        // 使用Map来构造对象，避免MoneyParser导致的序列化/反序列化问题
        String jsonStr = "{"
                + "\"loan_trial_status\":1,"
                + "\"principal\":300000,"
                + "\"interest\":5001,"
                + "\"service_fee\":4998,"
                + "\"other_fee\":0,"
                + "\"detail_plans\":[]"
                + "}";
        return JSON.parseObject(jsonStr);
    }

    /**
     * 辅助方法：创建 Mock 的 LendTrialResponse（带权益信息）
     */
    private LendTrialResponse createMockLendTrialResponseWithEquity() {
        LendTrialResponse response = new LendTrialResponse();
        response.setTotalAmcFee(0);

        // 创建权益借款试算信息
        EquityLendTrialVO equityLendTrialVO = new EquityLendTrialVO();

        // 创建借款试算信息
        LendTrialVO lendTrialVO = new LendTrialVO();
        lendTrialVO.setPrincipal(300000);
        lendTrialVO.setAmount(310000);
        lendTrialVO.setFee(5000);
        lendTrialVO.setWarrantyFee(5000);
        lendTrialVO.setInterestRate(new BigDecimal("12.0")); // 12%

        // 创建还款计划
        List<LendTrialVO.RepayPlan> repayPlanList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            LendTrialVO.RepayPlan plan = new LendTrialVO.RepayPlan();
            plan.setStageNo(i);
            plan.setDueDate(System.currentTimeMillis() + i * 30L * 24 * 60 * 60 * 1000);
            plan.setAmount(103333);
            plan.setPrincipal(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            repayPlanList.add(plan);
        }
        lendTrialVO.setRepayPlanList(repayPlanList);

        // 创建权益信息
        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setAmount(10000);
        equityInfoVO.setEquityUrlList(Collections.singletonList("http://equity.url"));
        equityInfoVO.setEquityProviderContact("400-123-4567");

        equityLendTrialVO.setLendTrialInfo(lendTrialVO);
        equityLendTrialVO.setEquityInfo(equityInfoVO);

        response.setEquityLendTrialInfo(equityLendTrialVO);

        // 创建普通还款计划用于AMC费用计算
        List<LendTrialPlanResponse> repayPlans = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            LendTrialPlanResponse plan = new LendTrialPlanResponse();
            plan.setPeriodNo(i);
            plan.setAmcFee(0);
            repayPlans.add(plan);
        }
        response.setRepayPlans(repayPlans);

        return response;
    }

    /**
     * 辅助方法：创建 Mock 的 LendTrialResponse（权益信息不完整）
     */
    private LendTrialResponse createMockLendTrialResponseWithoutEquity() {
        LendTrialResponse response = new LendTrialResponse();

        // 创建权益借款试算信息，但缺少必要字段
        EquityLendTrialVO equityLendTrialVO = new EquityLendTrialVO();
        equityLendTrialVO.setLendTrialInfo(null); // 缺少借款试算信息

        response.setEquityLendTrialInfo(equityLendTrialVO);

        return response;
    }
}
