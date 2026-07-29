package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.xykd.LoanFundMode;
import cn.caijiajia.channelcore.openapi.entity.xykd.Response;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendTrialData;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * LendTrialConvertServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class XYKDLendTrialConvertServiceImplTest {

    @Spy
    @InjectMocks
    private LendTrialConvertServiceImpl lendTrialConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试正常的试算响应转换 - 包含完整的还款计划
     */
    @Test
    public void testConvertToDto_WithCompleteRepayPlans() {
        // 准备测试数据
        LendTrialResponse response = new LendTrialResponse();
        response.setRepayAmount(106057);
        response.setPrincipal(100000);
        response.setFee(1102);
        response.setWarrantyFee(4955);
        response.setTotalAmcFee(0);
        response.setRequestNo("test-request-no-001");

        // 设置还款计划
        List<LendTrialPlanResponse> repayPlans = new ArrayList<>();
        LendTrialPlanResponse plan1 = new LendTrialPlanResponse();
        plan1.setPeriodNo(1);
        plan1.setDueTime(1687968000000L);
        plan1.setAmount(35352);
        plan1.setPrincipal(33151);
        plan1.setFee(550);
        plan1.setWarrantyFee(1651);
        plan1.setAmcFee(0);
        repayPlans.add(plan1);

        LendTrialPlanResponse plan2 = new LendTrialPlanResponse();
        plan2.setPeriodNo(2);
        plan2.setDueTime(1690646400000L);
        plan2.setAmount(35352);
        plan2.setPrincipal(33333);
        plan2.setFee(368);
        plan2.setWarrantyFee(1651);
        plan2.setAmcFee(0);
        repayPlans.add(plan2);

        response.setRepayPlans(repayPlans);

        // 执行转换
        Object result = lendTrialConvertService.convertToDto(response, null, null);

        // 验证结果
        assertNotNull(result);
        assertTrue(result instanceof Response);

        Response responseBody = (Response) result;
        assertNotNull(responseBody.getContent());

        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();
        assertNotNull(data);

        // 验证基本金额信息
        assertEquals(Integer.valueOf(106057), data.getShouldRepayAmount());
        assertEquals(Integer.valueOf(100000), data.getShouldRepayPrincipal());
        assertEquals(Integer.valueOf(1102), data.getShouldRepayInterest());
        assertEquals(Integer.valueOf(4955), data.getShouldRepayOtherFee());

        // 验证还款计划
        assertNotNull(data.getRepayPlanItems());
        assertEquals(2, data.getRepayPlanItems().size());

        XykdLendTrialData.RepayPlan firstPlan = data.getRepayPlanItems().get(0);
        assertEquals(Integer.valueOf(1), firstPlan.getPeriod());
        assertEquals("20230629", firstPlan.getRepayDate());
        assertEquals(Integer.valueOf(35352), firstPlan.getPlanRepayAmount());
        assertEquals(Integer.valueOf(33151), firstPlan.getPlanRepayPrincipal());
        assertEquals(Integer.valueOf(550), firstPlan.getPlanRepayInterest());
        assertEquals(Integer.valueOf(1651), firstPlan.getPlanRepayOtherFeeTotal());
        assertEquals(Integer.valueOf(0), firstPlan.getPlanRepayAmcServiceFee());

        // 验证 loanFundMode 未设置（totalAmcFee = 0）
        assertNull(data.getLoanFundMode());

        System.out.println("测试结果: " + JSON.toJSONString(result));
    }

    /**
     * 测试包含AMC费用的场景
     */
    @Test
    public void testConvertToDto_WithAmcFee() {
        // 准备测试数据
        LendTrialResponse response = new LendTrialResponse();
        response.setRepayAmount(110000);
        response.setPrincipal(100000);
        response.setFee(1500);
        response.setWarrantyFee(5000);
        response.setTotalAmcFee(3500); // 设置AMC费用
        response.setRequestNo("test-request-no-002");

        List<LendTrialPlanResponse> repayPlans = new ArrayList<>();
        LendTrialPlanResponse plan = new LendTrialPlanResponse();
        plan.setPeriodNo(1);
        plan.setDueTime(1687968000000L);
        plan.setAmount(110000);
        plan.setPrincipal(100000);
        plan.setFee(1500);
        plan.setWarrantyFee(5000);
        plan.setAmcFee(3500);
        repayPlans.add(plan);

        response.setRepayPlans(repayPlans);

        // 执行转换
        Object result = lendTrialConvertService.convertToDto(response, null, null);

        // 验证结果
        Response responseBody = (Response) result;
        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();

        // 验证 loanFundMode 已设置为 AMC
        assertNotNull(data.getLoanFundMode());
        assertEquals(LoanFundMode.AMC.name(), data.getLoanFundMode());

        // 验证还款计划中包含AMC费用
        assertEquals(Integer.valueOf(3500), data.getRepayPlanItems().get(0).getPlanRepayAmcServiceFee());

        System.out.println("测试结果（含AMC）: " + JSON.toJSONString(result));
    }

    /**
     * 测试空的还款计划
     */
    @Test
    public void testConvertToDto_WithEmptyRepayPlans() {
        // 准备测试数据
        LendTrialResponse response = new LendTrialResponse();
        response.setRepayAmount(100000);
        response.setPrincipal(100000);
        response.setFee(0);
        response.setWarrantyFee(0);
        response.setTotalAmcFee(0);
        response.setRepayPlans(new ArrayList<>()); // 空列表

        // 执行转换
        Object result = lendTrialConvertService.convertToDto(response, null, null);

        // 验证结果
        Response responseBody = (Response) result;
        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();

        assertNotNull(data.getRepayPlanItems());
        assertTrue(data.getRepayPlanItems().isEmpty());

        System.out.println("测试结果（空还款计划）: " + JSON.toJSONString(result));
    }

    /**
     * 测试包含权益信息的场景
     */
    @Test
    public void testConvertToDto_WithBenefitInfo() {
        // 准备测试数据
        LendTrialResponse response = new LendTrialResponse();
        response.setRepayAmount(100000);
        response.setPrincipal(100000);
        response.setFee(0);
        response.setWarrantyFee(0);
        response.setTotalAmcFee(0);
        response.setRequestNo("benefit-request-001");

        // 设置权益信息
        EquityLendTrialVO equityLendTrialVO = new EquityLendTrialVO();

        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setProductName("测试权益产品");
        equityInfoVO.setAmount(9900);
        equityInfoVO.setProductAmount(10000);
        equityInfoVO.setSavingAmount(100);
        equityInfoVO.setEquityUrlList(Arrays.asList("http://example.com/equity1", "http://example.com/equity2"));

        equityLendTrialVO.setEquityInfo(equityInfoVO);

        // 设置权益还款计划
        LendTrialVO lendTrialVO = new LendTrialVO();
        List<cn.caijiajia.channelcore.entity.entity.LendTrialVO.RepayPlan> benefitPlans = new ArrayList<>();
        cn.caijiajia.channelcore.entity.entity.LendTrialVO.RepayPlan benefitPlan =
                new cn.caijiajia.channelcore.entity.entity.LendTrialVO.RepayPlan();
        benefitPlan.setStageNo(1);
        benefitPlan.setDueDate(1687968000000L);
        benefitPlan.setAmount(9900);
        benefitPlan.setPrincipal(9800);
        benefitPlan.setFee(100);
        benefitPlan.setWarrantyFee(0);
        benefitPlans.add(benefitPlan);
        lendTrialVO.setRepayPlanList(benefitPlans);

        equityLendTrialVO.setLendTrialInfo(lendTrialVO);
        response.setEquityLendTrialInfo(equityLendTrialVO);

        // 执行转换
        Object result = lendTrialConvertService.convertToDto(response, null, null);

        // 验证结果
        Response responseBody = (Response) result;
        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();

        // 验证权益信息
        assertNotNull(data.getBenefitInfo());
        assertEquals("benefit-request-001", data.getBenefitInfo().getBenefitId());
        assertEquals("测试权益产品", data.getBenefitInfo().getBenefitName());
        assertEquals(Long.valueOf(9900L), data.getBenefitInfo().getBenefitPrice());
        assertEquals(Long.valueOf(10000L), data.getBenefitInfo().getBenefitFaceValue());
        assertEquals(Long.valueOf(100L), data.getBenefitInfo().getBenefitSaveAmount());
        assertEquals("http://example.com/equity1", data.getBenefitInfo().getBenefitExplainPage());

        // 验证权益还款计划
        assertNotNull(data.getBenefitRepayPlanList());
        assertEquals(1, data.getBenefitRepayPlanList().size());

        XykdLendTrialData.RepayPlan benefitRepayPlan = data.getBenefitRepayPlanList().get(0);
        assertEquals(Integer.valueOf(1), benefitRepayPlan.getPeriod());
        assertEquals("20230629", benefitRepayPlan.getRepayDate());
        assertEquals(Integer.valueOf(9900), benefitRepayPlan.getPlanRepayAmount());
        assertEquals(Integer.valueOf(9800), benefitRepayPlan.getPlanRepayPrincipal());
        assertEquals(Integer.valueOf(100), benefitRepayPlan.getPlanRepayInterest());
        assertEquals(Integer.valueOf(0), benefitRepayPlan.getPlanRepayOtherFeeTotal());
        assertEquals(Integer.valueOf(0), benefitRepayPlan.getPlanRepayAmcServiceFee());

        System.out.println("测试结果（含权益信息）: " + JSON.toJSONString(result));
    }

    /**
     * 测试权益信息为null的场景
     */
    @Test
    public void testConvertToDto_WithNullBenefitInfo() {
        // 准备测试数据
        LendTrialResponse response = new LendTrialResponse();
        response.setRepayAmount(100000);
        response.setPrincipal(100000);
        response.setFee(0);
        response.setWarrantyFee(0);
        response.setTotalAmcFee(0);
        response.setRequestNo("no-benefit-request");

        // equityLendTrialInfo 为 null
        response.setEquityLendTrialInfo(null);

        // 执行转换
        Object result = lendTrialConvertService.convertToDto(response, null, null);

        // 验证结果
        Response responseBody = (Response) result;
        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();

        // 验证权益信息为null
        assertNull(data.getBenefitInfo());

        // 验证权益还款计划为空
        assertNotNull(data.getBenefitRepayPlanList());
        assertTrue(data.getBenefitRepayPlanList().isEmpty());

        System.out.println("测试结果（无权益信息）: " + JSON.toJSONString(result));
    }

    /**
     * 测试 responseBody 为 null 的场景
     */
    @Test
    public void testConvertToDto_WithNullResponse() {
        // 执行转换
        Object result = lendTrialConvertService.convertToDto(null, null, null);

        // 验证结果 - 所有Optional.ofNullable会返回默认值
        Response responseBody = (Response) result;
        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();

        assertNull(data.getShouldRepayAmount());
        assertNull(data.getShouldRepayPrincipal());
        assertNull(data.getShouldRepayInterest());
        assertNull(data.getShouldRepayOtherFee());
        assertNotNull(data.getRepayPlanItems());
        assertTrue(data.getRepayPlanItems().isEmpty());
        assertNull(data.getBenefitInfo());
        assertNotNull(data.getBenefitRepayPlanList());
        assertTrue(data.getBenefitRepayPlanList().isEmpty());

        System.out.println("测试结果（null响应）: " + JSON.toJSONString(result));
    }

    /**
     * 测试权益URL列表为空的场景
     */
    @Test
    public void testConvertToDto_WithEmptyEquityUrlList() {
        // 准备测试数据
        LendTrialResponse response = new LendTrialResponse();
        response.setRequestNo("empty-url-request");

        EquityLendTrialVO equityLendTrialVO = new EquityLendTrialVO();
        EquityInfoVO equityInfoVO = new EquityInfoVO();
        equityInfoVO.setProductName("无URL权益");
        equityInfoVO.setAmount(1000);
        equityInfoVO.setProductAmount(1000);
        equityInfoVO.setSavingAmount(0);
        equityInfoVO.setEquityUrlList(new ArrayList<>()); // 空URL列表

        equityLendTrialVO.setEquityInfo(equityInfoVO);
        response.setEquityLendTrialInfo(equityLendTrialVO);

        // 执行转换
        Object result = lendTrialConvertService.convertToDto(response, null, null);

        // 验证结果
        Response responseBody = (Response) result;
        XykdLendTrialData data = (XykdLendTrialData) responseBody.getContent().getData();

        assertNotNull(data.getBenefitInfo());
        assertNull(data.getBenefitInfo().getBenefitExplainPage()); // URL应该为null

        System.out.println("测试结果（空URL列表）: " + JSON.toJSONString(result));
    }

    /**
     * 测试 channel() 方法
     */
    @Test
    public void testChannel() {
        String channel = lendTrialConvertService.channel();
        assertEquals("XYKD", channel);
    }

    /**
     * 测试 scene() 方法
     */
    @Test
    public void testScene() {
        String scene = lendTrialConvertService.scene();
        assertEquals("lendTrial", scene);
    }

    /**
     * 测试 convertorToRequest() 方法
     */
    @Test
    public void testConvertorToRequest() {
        // 由于convertorToRequest只是简单返回requestBody，我们只需要验证返回值即可
        Object req = new Object();
        cn.caijiajia.channelcore.entity.RestFulRequestBody requestBody =
                org.mockito.Mockito.mock(cn.caijiajia.channelcore.entity.RestFulRequestBody.class);

        Request result = lendTrialConvertService.convertorToRequest(req, requestBody);

        // 验证返回的就是传入的requestBody
        assertSame(requestBody, result);
    }
}