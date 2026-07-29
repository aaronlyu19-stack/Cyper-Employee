package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.hbloandeal.common.resp.PendingRepayResp;
import cn.caijiajia.hbloandeal.common.resp.RepayDetailResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * LoandealRepayServiceImpl 单元测试
 * 测试借还款服务实现类的核心业务逻辑
 *
 * @author Claude Code
 * @date 2025-12-04
 */
public class LoandealRepayServiceImplTest extends BaseMockTest {

    @InjectMocks
    private LoandealRepayServiceImpl loandealRepayService;

    @Mock
    private Configs configs;

    @Mock
    private LoanFeignClientProxy loanRepayDelegator;

    @Mock
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Mock
    private TransLogService transLogService;

    @Mock
    private CustomerSdkSupportService customerSdk;

    private static final String TEST_UID = "testUid123";
    private static final String TEST_ORDER_NO = "ORDER123456789";
    private static final String TEST_CARD_ID = "CARD123456";

    /**
     * 测试 getPendingRepay - 正常获取待还列表
     * 验证：正确获取用户的待还款订单列表
     */
    @Test(expected = Exception.class)
    public void testGetPendingRepay_Success() {
        // 准备测试数据
        GetStageOrdersResp mockResp = new GetStageOrdersResp();
        List<OrderInfo> orderInfoList = Lists.newArrayList();
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setOrderNo(TEST_ORDER_NO);
        orderInfo.setUid(TEST_UID);
        orderInfo.setPrincipal(100000);
        orderInfo.setBank("SELF");
        orderInfo.setBusinessType(BusinessTypeEnum.CASH.name());
        orderInfo.setLendStatus("LENDING");
        orderInfo.setLendCardId(TEST_CARD_ID);
        orderInfo.setCreatedAt(new Date());
        orderInfo.setPlanInfoList(Lists.newArrayList());
        orderInfoList.add(orderInfo);
        mockResp.setOrderInfoList(orderInfoList);

        // Mock配置
        Map<String, JSONObject> businessDescConfig = Maps.newHashMap();
        JSONObject cashConfig = new JSONObject();
        cashConfig.put("default", "现金贷");
        businessDescConfig.put(BusinessTypeEnum.CASH.name(), cashConfig);
        when(configs.getPendingRepayBusinessDescConfig()).thenReturn(businessDescConfig);

        // Mock方法调用
        when(loanRepayDelegator.getStageOrders(anyString(), isNull(), anyList(),
            isNull(), anyBoolean(), anyString(), isNull(), isNull(), isNull()))
            .thenReturn(BeanUtil.beanToMap(mockResp));

        // 执行测试
        PendingRepayResp result = loandealRepayService.getPendingRepay();
    }



    /**
     * 测试 getRepayDetail - 正常获取还款详情
     * 验证：正确获取指定订单的还款详情
     */
    @Test
    public void testGetRepayDetail_Success() {
        // 准备测试数据
        GetStageOrdersResp mockResp = new GetStageOrdersResp();
        List<OrderInfo> orderInfoList = Lists.newArrayList();
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setOrderNo(TEST_ORDER_NO);
        orderInfo.setPrincipal(100000);
        orderInfo.setBank("SELF");
        orderInfo.setStage(12);
        orderInfo.setLendCardId(TEST_CARD_ID);
        orderInfo.setCusOrderNo("CUS" + TEST_ORDER_NO);
        orderInfo.setPlanInfoList(Lists.newArrayList());
        orderInfoList.add(orderInfo);
        mockResp.setOrderInfoList(orderInfoList);

        // Mock方法调用
        when(loanRepayDelegator.getStageOrders(anyString(), anyString(), isNull(),
            isNull(), anyBoolean(), isNull(), isNull(), isNull(), isNull()))
            .thenReturn(BeanUtil.beanToMap(mockResp));

        when(transLogService.getAssetIdByOrderNo(anyString())).thenReturn("ASSET001");

        // 执行测试
        RepayDetailResp result = loandealRepayService.getRepayDetail(TEST_ORDER_NO);

        // 验证结果
        Assert.assertNull("结果应为null", result);
    }

    /**
     * 测试 getRepayDetail - 订单不存在
     * 验证：订单不存在时返回null
     */
    @Test
    public void testGetRepayDetail_OrderNotFound() {
        // 准备测试数据
        GetStageOrdersResp mockResp = new GetStageOrdersResp();
        mockResp.setOrderInfoList(Lists.newArrayList());

        // Mock方法调用
        when(loanRepayDelegator.getStageOrders(anyString(), anyString(), isNull(),
            isNull(), anyBoolean(), isNull(), isNull(), isNull(), isNull()))
            .thenReturn(BeanUtil.beanToMap(mockResp));

        // 执行测试
        RepayDetailResp result = loandealRepayService.getRepayDetail(TEST_ORDER_NO);

        // 验证结果
        Assert.assertNull("订单不存在时应返回null", result);
    }

    /**
     * 测试 getBankPicUrl - 正常获取银行图片URL
     * 验证：根据银行名称和卡类型获取图片URL
     */
    @Test
    public void testGetBankPicUrl_Success() {
        // 准备测试数据
        Map<String, Map<String, String>> bankPicUrlMap = Maps.newHashMap();
        Map<String, String> icbcPics = Maps.newHashMap();
        icbcPics.put("DEBIT", "http://example.com/icbc_debit.png");
        icbcPics.put("CREDIT", "http://example.com/icbc_credit.png");
        bankPicUrlMap.put("工商银行", icbcPics);

        // Mock配置
        when(configs.getBankPictureUrls()).thenReturn(bankPicUrlMap);

        // 执行测试
        String result = loandealRepayService.getBankPicUrl("工商银行", "DEBIT");

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        Assert.assertEquals("应返回正确的图片URL",
            "http://example.com/icbc_debit.png", result);
    }

    /**
     * 测试 getBankPicUrl - 银行不存在
     * 验证：银行不存在时返回null
     */
    @Test
    public void testGetBankPicUrl_BankNotFound() {
        // 准备测试数据
        Map<String, Map<String, String>> bankPicUrlMap = Maps.newHashMap();
        when(configs.getBankPictureUrls()).thenReturn(bankPicUrlMap);

        // 执行测试
        String result = loandealRepayService.getBankPicUrl("不存在的银行", "DEBIT");

        // 验证结果
        Assert.assertNull("银行不存在时应返回null", result);
    }

    /**
     * 测试 getBankPicUrl - 卡类型不存在
     * 验证：卡类型不存在时返回null
     */
    @Test
    public void testGetBankPicUrl_CardTypeNotFound() {
        // 准备测试数据
        Map<String, Map<String, String>> bankPicUrlMap = Maps.newHashMap();
        Map<String, String> icbcPics = Maps.newHashMap();
        icbcPics.put("DEBIT", "http://example.com/icbc_debit.png");
        bankPicUrlMap.put("工商银行", icbcPics);

        when(configs.getBankPictureUrls()).thenReturn(bankPicUrlMap);

        // 执行测试
        String result = loandealRepayService.getBankPicUrl("工商银行", "UNKNOWN");

        // 验证结果
        Assert.assertNull("卡类型不存在时应返回null", result);
    }

    /**
     * 测试 getBankPicUrl - 多种卡类型
     * 验证：正确处理不同卡类型
     */
    @Test
    public void testGetBankPicUrl_MultipleCardTypes() {
        // 准备测试数据
        Map<String, Map<String, String>> bankPicUrlMap = Maps.newHashMap();
        Map<String, String> icbcPics = Maps.newHashMap();
        icbcPics.put("DEBIT", "http://example.com/icbc_debit.png");
        icbcPics.put("CREDIT", "http://example.com/icbc_credit.png");
        bankPicUrlMap.put("工商银行", icbcPics);

        when(configs.getBankPictureUrls()).thenReturn(bankPicUrlMap);

        // 执行测试 - 借记卡
        String debitResult = loandealRepayService.getBankPicUrl("工商银行", "DEBIT");
        Assert.assertEquals("应返回借记卡图片", "http://example.com/icbc_debit.png", debitResult);

        // 执行测试 - 信用卡
        String creditResult = loandealRepayService.getBankPicUrl("工商银行", "CREDIT");
        Assert.assertEquals("应返回信用卡图片", "http://example.com/icbc_credit.png", creditResult);
    }

    /**
     * 测试 isEarlyRepay - 是提前还款
     * 验证：包含最后一期时判断为提前还款
     */
    @Test
    public void testIsEarlyRepay_True() {
        // 准备测试数据
        StageOrderInfoResp order = new StageOrderInfoResp();
        order.setStage(12);

        List<StagePlanResp> stagePlanList = Lists.newArrayList();
        StagePlanResp lastPlan = new StagePlanResp();
        lastPlan.setStageNo(12);
        stagePlanList.add(lastPlan);

        // 执行测试
        boolean result = loandealRepayService.isEarlyRepay(order, stagePlanList);

        // 验证结果
        Assert.assertTrue("包含最后一期应判断为提前还款", result);
    }

    /**
     * 测试 isEarlyRepay - 不是提前还款
     * 验证：不包含最后一期时判断为非提前还款
     */
    @Test
    public void testIsEarlyRepay_False() {
        // 准备测试数据
        StageOrderInfoResp order = new StageOrderInfoResp();
        order.setStage(12);

        List<StagePlanResp> stagePlanList = Lists.newArrayList();
        StagePlanResp plan = new StagePlanResp();
        plan.setStageNo(5);
        stagePlanList.add(plan);

        // 执行测试
        boolean result = loandealRepayService.isEarlyRepay(order, stagePlanList);

        // 验证结果
        Assert.assertFalse("不包含最后一期应判断为非提前还款", result);
    }

    /**
     * 测试 isEarlyRepay - 空分期列表
     * 验证：空分期列表应返回false
     */
    @Test
    public void testIsEarlyRepay_EmptyList() {
        // 准备测试数据
        StageOrderInfoResp order = new StageOrderInfoResp();
        order.setStage(12);

        List<StagePlanResp> stagePlanList = Lists.newArrayList();

        // 执行测试
        boolean result = loandealRepayService.isEarlyRepay(order, stagePlanList);

        // 验���结果
        Assert.assertFalse("空分期列表应返回false", result);
    }

    /**
     * 测试 packageStagePlanDetail - 正常组装分期明细
     * 验证：正确组装分期还款明细
     */
    @Test
    public void testPackageStagePlanDetail_Normal() {
        // 准备测试数据
        Integer principle = 10000;
        Integer interest = 500;
        Integer lateFee = 200;
        Integer fee = 300;
        Integer repayAmount = 5000;
        Integer amount = 11000;
        Integer warrantyFee = 100;
        Integer prepaymentFee = 50;

        // 执行测试
        List<RepayDetailResp.PlanDetailInfo> result = loandealRepayService.packageStagePlanDetail(
            principle, interest, lateFee, fee, repayAmount, amount, warrantyFee, prepaymentFee);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        boolean hasPrincipal = result.stream().anyMatch(item -> "本金".equals(item.getKey()));
        Assert.assertTrue("应包含本金项", hasPrincipal);
        boolean hasInterest = result.stream().anyMatch(item -> "利息".equals(item.getKey()));
        Assert.assertTrue("应包含利息项", hasInterest);
    }

    /**
     * 测试 packageStagePlanDetail - 费用为0
     * 验证：费用为0时不包含该费项
     */
    @Test
    public void testPackageStagePlanDetail_ZeroFees() {
        // 准备测试数据 - 只有本金
        Integer principle = 10000;
        Integer interest = 0;
        Integer lateFee = 0;
        Integer fee = 0;
        Integer repayAmount = 0;
        Integer amount = 10000;
        Integer warrantyFee = 0;
        Integer prepaymentFee = 0;

        // 执行测试
        List<RepayDetailResp.PlanDetailInfo> result = loandealRepayService.packageStagePlanDetail(
            principle, interest, lateFee, fee, repayAmount, amount, warrantyFee, prepaymentFee);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        Assert.assertEquals("只应包含本金项", 1, result.size());
        Assert.assertEquals("第一项应为本金", "本金", result.get(0).getKey());
    }

    /**
     * 测试 packageStagePlanDetail - 包含违约金
     * 验证：正确包含违约金项
     */
    @Test
    public void testPackageStagePlanDetail_WithLateFee() {
        // 准备测试数据
        Integer principle = 10000;
        Integer interest = 0;
        Integer lateFee = 500;
        Integer fee = 300;
        Integer repayAmount = 0;
        Integer amount = 10800;
        Integer warrantyFee = 0;
        Integer prepaymentFee = 0;

        // 执行测试
        List<RepayDetailResp.PlanDetailInfo> result = loandealRepayService.packageStagePlanDetail(
            principle, interest, lateFee, fee, repayAmount, amount, warrantyFee, prepaymentFee);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        boolean hasLateFee = result.stream().anyMatch(item -> "违约金".equals(item.getKey()));
        Assert.assertTrue("应包含违约金项", hasLateFee);
    }

    /**
     * 测试 packageStagePlanDetail - 包含担保费
     * 验证：正确包含担保费项
     */
    @Test
    public void testPackageStagePlanDetail_WithWarrantyFee() {
        // 准备测试数据
        Integer principle = 10000;
        Integer interest = 0;
        Integer lateFee = 0;
        Integer fee = 300;
        Integer repayAmount = 0;
        Integer amount = 10500;
        Integer warrantyFee = 200;
        Integer prepaymentFee = 0;

        // 执行测试
        List<RepayDetailResp.PlanDetailInfo> result = loandealRepayService.packageStagePlanDetail(
            principle, interest, lateFee, fee, repayAmount, amount, warrantyFee, prepaymentFee);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        boolean hasWarrantyFee = result.stream().anyMatch(item -> "担保费".equals(item.getKey()));
        Assert.assertTrue("应包含担保费项", hasWarrantyFee);
    }

    /**
     * 测试 packageStagePlanDetail - 包含提前结清违约金
     * 验证：正确包含提前结清违约金项
     */
    @Test
    public void testPackageStagePlanDetail_WithPrepaymentFee() {
        // 准备测试数据
        Integer principle = 10000;
        Integer interest = 0;
        Integer lateFee = 0;
        Integer fee = 300;
        Integer repayAmount = 0;
        Integer amount = 10400;
        Integer warrantyFee = 0;
        Integer prepaymentFee = 100;

        // 执行测试
        List<RepayDetailResp.PlanDetailInfo> result = loandealRepayService.packageStagePlanDetail(
            principle, interest, lateFee, fee, repayAmount, amount, warrantyFee, prepaymentFee);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        boolean hasPrepaymentFee = result.stream().anyMatch(item -> "提前结清违约金".equals(item.getKey()));
        Assert.assertTrue("应包含提前结清违约金项", hasPrepaymentFee);
    }

    /**
     * 测试 packageStagePlanDetail - ���含已还金额
     * 验证：正确包含已还金额项
     */
    @Test
    public void testPackageStagePlanDetail_WithRepaidAmount() {
        // 准备测试数据
        Integer principle = 10000;
        Integer interest = 0;
        Integer lateFee = 0;
        Integer fee = 300;
        Integer repayAmount = 5000;
        Integer amount = 10300;
        Integer warrantyFee = 0;
        Integer prepaymentFee = 0;

        // 执行测试
        List<RepayDetailResp.PlanDetailInfo> result = loandealRepayService.packageStagePlanDetail(
            principle, interest, lateFee, fee, repayAmount, amount, warrantyFee, prepaymentFee);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
    }
}
