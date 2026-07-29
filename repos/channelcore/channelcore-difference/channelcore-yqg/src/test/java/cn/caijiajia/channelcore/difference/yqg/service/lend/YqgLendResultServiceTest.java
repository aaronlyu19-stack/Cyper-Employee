package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.yqg.constants.lend.StageStatus;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.anyString;

/**
 * @author wuxiaoxing
 * @date 2023/5/30 18:32
 */
public class YqgLendResultServiceTest {

    @InjectMocks
    private YqgLendResultService yqgLendResultService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private YqgNotifyService yqgNotifyService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"accessConfig\":{\"accessFactor\":\"MD5_MOBILE_CERTIFICATE_NO\",\"accessStrategy\":false,\"accessTimeOut\":1500,\"accessTypeList\":[\"AUDIT_CORE\"],\"accessWhiteList\":{},\"checkAccessReject\":false,\"checkAccessRejectDays\":10},\"cardConfig\":{\"cardFunction\":\"YQG\",\"lendBindCardImmediately\":true,\"repayBindCardImmediately\":false,\"signAndLendSubmit\":true,\"signAndRepaySubmit\":false,\"signedAndSendCode\":true},\"channel\":\"YQG\",\"channelBaseConfig\":{\"appBindCardShow\":false,\"appContractShow\":false,\"appId\":\"3020089\",\"appOrderInfoShow\":false,\"businessType\":\"API_ASSET\",\"channelName\":\"洋钱罐\",\"egressAlias\":\"egress_api_yqg\",\"productId\":\"yqgchannel\",\"publicKey\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQ6Ur4me0rj9c0PF0SAeDmze8f4X2a1M2BTZM8DzaFVUPCEnktmM8v27D9oMhlE3XZPx1njnMtlfLM702M1viQNGTZ9aVg2AikrETnD45VhxBtf2FIeUYG84nXqJB62p4Mgypn/1JKOga6Io8WzIK5QYJNXiz36KLWEb1R0INjqwIDAQAB\"},\"contractConfig\":{\"bindCard\":\"b\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"a\",\"filterBindCardCode\":\"e\",\"filterCreditApplyCode\":\"d\",\"filterLendCode\":\"f\",\"forcePopupContractList\":{},\"lend\":\"c\",\"sceneCodes\":[\"APPLY_STEP\",\"BINDCARD_STEP\",\"LOAN_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"},\"creditConfig\":{\"apiAssetLightWhiteList\":[],\"applyChannel\":\"YQG\",\"availableQuotaChangeNotify\":\"/yqg/api/v2/credit/limit/feedBack\",\"creditAccessFeatures\":[],\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"creditResultNotify\":\"/yqg/api/v2/credit/result/feedBack\",\"creditStrategy\":false,\"creditTemplate\":\"YQG_APPLY\",\"fileDownloadNotify\":\"/yqg/api/v2/credit/image/fetch\",\"newContract\":true,\"supplier\":\"TC\"},\"lendConfig\":{\"againRoute\":false,\"lendAgainSubmit\":false,\"lendProduct\":\"API_ASSET_SELF\",\"lendResultNotify\":\"/yqg/api/v2/loan/confirm/feedBack\",\"lendSource\":\"API_YQG\",\"stageList\":[3,6,12]},\"repayConfig\":{\"canPrepay\":1,\"repayPlanNotify\":\"/yqg/api/v1/repayment/updatePlan\",\"repayResultNotify\":\"/yqg/api/v2/repay/result/feedBack\"}}";
                    return JSON.parseObject(param, ChannelConfig.class);
                });

        Mockito.when(yqgNotifyService.notify(Mockito.anyString(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString()))
                .thenAnswer(e-> null);

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer(e->{
                    String param = "{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}";
                    return JSON.parseObject(param, OrderInfoResp.class);
                });
    }

    @Test
    public void notifyTest() {
        String param = "{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
        yqgLendResultService.notify(JSON.parseObject(param, LendOrder.class));

        // 验证 yqgNotifyService.notify 被调用了2次（一次是放款结果通知，一次是还款计划通知）
        Mockito.verify(yqgNotifyService, Mockito.times(2)).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试正常的还款计划通知转换
     */
    @Test
    public void testConvertRepayPlanNotify_NormalCase() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证 yqgNotifyService.notify 被调用
        ArgumentCaptor<String> notifyDataCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        // 验证通知数据
        String notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);

        // 验证JSON字符串中包含预期的字段和值
        assertTrue(notifyData.contains("\"order_no\":\"SERIAL-001\""));
        assertTrue(notifyData.contains("\"can_prepay\":1"));
        assertTrue(notifyData.contains("\"detail_plans\""));
        assertTrue(notifyData.contains("\"period_no\":1"));
        assertTrue(notifyData.contains("\"amount\":\"1033.33\""));
        assertTrue(notifyData.contains("\"principal\":\"1000.00\""));
        assertTrue(notifyData.contains("\"interest\":\"16.67\""));
        assertTrue(notifyData.contains("\"service_fee\":\"16.66\""));
    }

    /**
     * 测试包含已还款金额的还款计划通知
     */
    @Test
    public void testConvertRepayPlanNotify_WithPaidAmount() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoRespWithPaidAmount();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证通知数据
        ArgumentCaptor<String> notifyDataCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        String notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);

        // 验证已还款金额
        assertTrue(notifyData.contains("\"paid_amount\":\"1033.33\""));
        assertTrue(notifyData.contains("\"paid_principal\":\"1000.00\""));
        assertTrue(notifyData.contains("\"paid_interest\":\"16.67\""));
        assertTrue(notifyData.contains("\"paid_service_fee\":\"16.66\""));
        assertTrue(notifyData.contains("\"paid_other_fee\":\"3.33\"")); // amcFee(333) - leftAmcFee(0)
    }

    /**
     * 测试包含逾期费用的还款计划通知
     */
    @Test
    public void testConvertRepayPlanNotify_WithOverdueFee() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoRespWithOverdueFee();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证通知数据
        ArgumentCaptor<String> notifyDataCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        String notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);

        // 验证逾期费用
        assertTrue(notifyData.contains("\"overdue_interest\":\"5.00\""));  // 罚息 500
        assertTrue(notifyData.contains("\"other_fee\":\"13.33\""));  // lateFee(1000) + prepaymentFee(0) + amcFee(333)
    }

    /**
     * 测试包含提前还款违约金的还款计划通知
     */
    @Test
    public void testConvertRepayPlanNotify_WithPrepaymentFee() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoRespWithPrepaymentFee();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证通知数据
        ArgumentCaptor<String> notifyDataCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        String notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);

        // 验证提前还款违约金
        assertTrue(notifyData.contains("\"other_fee\":\"8.33\""));  // lateFee(0) + prepaymentFee(500) + amcFee(333)
    }

    /**
     * 测试 amcFee 为 null 的情况
     */
    @Test
    public void testConvertRepayPlanNotify_WithNullAmcFee() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoRespWithNullAmcFee();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证通知数据
        ArgumentCaptor<String> notifyDataCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        String notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);

        // 验证 amcFee 为 null 时使用默认值 0
        assertTrue(notifyData.contains("\"other_fee\":\"0.00\""));  // lateFee(0) + prepaymentFee(0) + amcFee(0)
    }

    /**
     * 测试 canPrepay 配置
     */
    @Test
    public void testConvertRepayPlanNotify_CanPrepayConfig() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();
        channelConfig.getRepayConfig().setCanPrepay(1); // 设置为可提前还款

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证通知数据
        ArgumentCaptor<String> notifyDataCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        String notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);
        assertTrue(notifyData.contains("\"can_prepay\":0"));  // 1 -> 0

        // 测试不可提前还款的情况
        Mockito.reset(yqgNotifyService);
        channelConfig.getRepayConfig().setCanPrepay(0);
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        Mockito.verify(yqgNotifyService).notify(
                anyString(),
                anyString(),
                anyString(),
                notifyDataCaptor.capture()
        );

        notifyData = notifyDataCaptor.getValue();
        assertNotNull(notifyData);
        assertTrue(notifyData.contains("\"can_prepay\":1"));  // 0 -> 1
    }

    /**
     * 测试 CREATED 状态的订单不发送通知
     */
    @Test
    public void testConvertRepayPlanNotify_CreatedStatus() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.CREATED);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证不发送通知
        Mockito.verify(yqgNotifyService, Mockito.never()).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试 SUBMIT_FAIL 状态的订单不发送通知
     */
    @Test
    public void testConvertRepayPlanNotify_SubmitFailStatus() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.SUBMIT_FAIL);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证不发送通知
        Mockito.verify(yqgNotifyService, Mockito.never()).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试 PROCESSING 状态的订单不发送通知
     */
    @Test
    public void testConvertRepayPlanNotify_ProcessingStatus() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.PROCESSING);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证不发送通知
        Mockito.verify(yqgNotifyService, Mockito.never()).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试 LEND_FAIL 状态的订单不发送通知
     */
    @Test
    public void testConvertRepayPlanNotify_LendFailStatus() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_FAIL);
        ChannelConfig channelConfig = createMockChannelConfig();

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 验证不发送通知
        Mockito.verify(yqgNotifyService, Mockito.never()).notify(
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试 convertBillStatus 方法 - PAY_OFF 状态
     */
    @Test
    public void testConvertBillStatus_PayOff() {
        Integer result = yqgLendResultService.convertBillStatus(StagePlanStatus.PAY_OFF.name(), "M0");
        assertEquals(StageStatus.PAY_OFF.getCode(), result);
    }

    /**
     * 测试 convertBillStatus 方法 - THIRD_PAYING 状态
     */
    @Test
    public void testConvertBillStatus_ThirdPaying() {
        Integer result = yqgLendResultService.convertBillStatus(StagePlanStatus.THIRD_PAYING.name(), "M0");
        assertEquals(StageStatus.PAYING.getCode(), result);
    }

    /**
     * 测试 convertBillStatus 方法 - 逾期状态
     */
    @Test
    public void testConvertBillStatus_Exceed() {
        Integer result = yqgLendResultService.convertBillStatus(StagePlanStatus.LENDING.name(), "M1");
        assertEquals(Integer.valueOf(2), result);
    }

    /**
     * 测试 convertBillStatus 方法 - 正常借款中状态
     */
    @Test
    public void testConvertBillStatus_Lending() {
        Integer result = yqgLendResultService.convertBillStatus(StagePlanStatus.LENDING.name(), "M0");
        assertEquals(StageStatus.LENDING.getCode(), result);
    }

    /**
     * 测试 yqgNotifyService.notify 参数正确性
     */
    @Test
    public void testConvertRepayPlanNotify_VerifyNotifyParams() {
        // 准备测试数据
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder(LendOrderStatusEnum.LEND_SUCCESS);
        ChannelConfig channelConfig = createMockChannelConfig();
        channelConfig.getChannelBaseConfig().setEgressAlias("TEST-ALIAS");
        channelConfig.getChannelBaseConfig().setAppId("TEST-APP-ID");
        channelConfig.getRepayConfig().setRepayPlanNotify("TEST-REPAY-PLAN-NOTIFY");

        // 执行测试
        yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);

        // 捕获传递给 yqgNotifyService.notify 的参数
        ArgumentCaptor<String> egressAliasCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> repayPlanNotifyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> appIdCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> dataCaptor = ArgumentCaptor.forClass(String.class);

        Mockito.verify(yqgNotifyService).notify(
                egressAliasCaptor.capture(),
                repayPlanNotifyCaptor.capture(),
                appIdCaptor.capture(),
                dataCaptor.capture()
        );

        // 验证参数正确性
        assertEquals("TEST-ALIAS", egressAliasCaptor.getValue());
        assertEquals("TEST-REPAY-PLAN-NOTIFY", repayPlanNotifyCaptor.getValue());
        assertEquals("TEST-APP-ID", appIdCaptor.getValue());
        assertNotNull(dataCaptor.getValue());
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoResp() {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> plans = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            OrderPlanResp plan = new OrderPlanResp();
            plan.setStageNo(i);
            plan.setRepaymentDate(new Date(System.currentTimeMillis() + i * 30L * 24 * 60 * 60 * 1000));
            plan.setAmount(103333);
            plan.setPrincipal(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            plan.setInterest(0);
            plan.setLateFee(0);
            plan.setPrepaymentFee(0);
            plan.setAmcFee(333);
            plan.setLeftAmount(103333);
            plan.setLeftPrincipal(100000);
            plan.setLeftFee(1667);
            plan.setLeftWarrantyFee(1666);
            plan.setLeftInterest(0);
            plan.setLeftLateFee(0);
            plan.setLeftPrepaymentFee(0);
            plan.setLeftAmcFee(333);
            plan.setLendStatus(StagePlanStatus.LENDING.name());
            plan.setExceedStatus("M0");
            plan.setRepaidAt(null);
            plans.add(plan);
        }

        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建包含已还款金额的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoRespWithPaidAmount() {
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        OrderPlanResp plan1 = orderInfoResp.getPlans().get(0);
        // 第一期已完全还款
        plan1.setLeftAmount(0);
        plan1.setLeftPrincipal(0);
        plan1.setLeftFee(0);
        plan1.setLeftWarrantyFee(0);
        plan1.setLeftLateFee(0);
        plan1.setLeftPrepaymentFee(0);
        plan1.setLeftAmcFee(0);
        plan1.setLendStatus(StagePlanStatus.PAY_OFF.name());
        plan1.setRepaidAt(new Date());
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建包含逾期费用的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoRespWithOverdueFee() {
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        OrderPlanResp plan1 = orderInfoResp.getPlans().get(0);
        // 第一期逾期
        plan1.setInterest(500); // 罚息
        plan1.setLateFee(1000); // 滞纳金
        plan1.setLeftInterest(500);
        plan1.setLeftLateFee(1000);
        plan1.setExceedStatus("M1");
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建包含提前还款违约金的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoRespWithPrepaymentFee() {
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        OrderPlanResp plan1 = orderInfoResp.getPlans().get(0);
        // 第一期包含提前还款违约金
        plan1.setPrepaymentFee(500);
        plan1.setLeftPrepaymentFee(500);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 amcFee 为 null 的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoRespWithNullAmcFee() {
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            plan.setAmcFee(null);
            plan.setLeftAmcFee(null);
        }
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 LendOrder
     */
    private LendOrder createMockLendOrder(LendOrderStatusEnum status) {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("SERIAL-001");
        lendOrder.setLoanStatus(status.name());
        lendOrder.setUpdatedAt(new Date());
        return lendOrder;
    }

    /**
     * 辅助方法：创建 Mock 的 ChannelConfig
     */
    private ChannelConfig createMockChannelConfig() {
        ChannelConfig channelConfig = new ChannelConfig();
        ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
        channelBaseConfig.setEgressAlias("EGRESS-ALIAS");
        channelBaseConfig.setAppId("APP-ID-001");
        channelConfig.setChannelBaseConfig(channelBaseConfig);

        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(0);
        repayConfig.setRepayPlanNotify("REPAY-PLAN-NOTIFY");
        channelConfig.setRepayConfig(repayConfig);

        return channelConfig;
    }
}