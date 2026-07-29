package cn.caijiajia.hbloandeal.service.lendv3;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * LendH5Manage 类中 buildFirstRepayAmount、getRepayAmountToShow 和 buildMethodTag 方法的单元测试
 */
public class LendH5ManageTest extends BaseMockTest {

    @InjectMocks
    private LendH5Manage lendH5Manage;

    @Mock
    private Logger log;

    @Mock
    private Configs configs;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试 buildFirstRepayAmount 方法在非灰度环境下正确返回金额
     */
    @Test
    public void testBuildFirstRepayAmount_NotInGrayScale_ReturnCorrectValue() {
        // Given
        LendSchemeTrailResp resp = new LendSchemeTrailResp();
        List<RepayPlanBo> plans = new ArrayList<>();
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元
        plans.add(plan);
        resp.setRepayPlans(plans);
        resp.setTwentyFourTrialGray(false);

        // When
        String result = lendH5Manage.buildFirstRepayAmount(resp);

        // Then
        assertEquals("100.00", result);
    }

    /**
     * 测试 buildFirstRepayAmount 方法在灰度环境下且存在额外费用时返回正确的金额
     */
    @Test
    public void testBuildFirstRepayAmount_InGrayScale_WithExtraFee_ReturnCorrectValue() {
        // Given
        LendSchemeTrailResp resp = new LendSchemeTrailResp();
        List<RepayPlanBo> plans = new ArrayList<>();
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元
        plan.setExtraFee(1000); // 扣除10元
        plans.add(plan);
        resp.setRepayPlans(plans);
        resp.setTwentyFourTrialGray(true);

        // When
        String result = lendH5Manage.buildFirstRepayAmount(resp);

        // Then
        assertEquals("90.00", result);
    }

    /**
     * 测试 buildFirstRepayAmount 方法在灰度环境下但无额外费用而有担保费和AMC费时返回正确的金额
     */
    @Test
    public void testBuildFirstRepayAmount_InGrayScale_NoExtraFeeButHasOtherFees_ReturnCorrectValue() {
        // Given
        LendSchemeTrailResp resp = new LendSchemeTrailResp();
        List<RepayPlanBo> plans = new ArrayList<>();
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元
        plan.setSchdTotalGuarFeeOut(500); // 担保费5元
        plan.setAmcFee(500); // AMC费5元
        plans.add(plan);
        resp.setRepayPlans(plans);
        resp.setTwentyFourTrialGray(true);

        // When
        String result = lendH5Manage.buildFirstRepayAmount(resp);

        // Then
        assertEquals("90.00", result);
    }

    /**
     * 测试 getRepayAmountToShow 方法在非灰度环境下直接返回还款金额
     */
    @Test
    public void testGetRepayAmountToShow_NotInGrayScale_ReturnOriginalAmount() {
        // Given
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元

        // When
        int result = lendH5Manage.getRepayAmountToShow(plan, false);

        // Then
        assertEquals(10000, result);
    }

    /**
     * 测试 getRepayAmountToShow 方法在灰度环境下且存在额外费用时扣除该费用
     */
    @Test
    public void testGetRepayAmountToShow_InGrayScale_WithExtraFee_SubtractIt() {
        // Given
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元
        plan.setExtraFee(1000); // 扣除10元

        // When
        int result = lendH5Manage.getRepayAmountToShow(plan, true);

        // Then
        assertEquals(9000, result);
    }

    /**
     * 测试 getRepayAmountToShow 方法在灰度环境下但无额外费用而有担保费和AMC费时扣除这些费用
     */
    @Test
    public void testGetRepayAmountToShow_InGrayScale_NoExtraFeeButHasOtherFees_SubtractThem() {
        // Given
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元
        plan.setSchdTotalGuarFeeOut(500); // 担保费5元
        plan.setAmcFee(500); // AMC费5元

        // When
        int result = lendH5Manage.getRepayAmountToShow(plan, true);

        // Then
        assertEquals(9000, result);
    }

    /**
     * 测试 getRepayAmountToShow 方法在灰度环境下所有费用都为null或0时仍返回原金额
     */
    @Test
    public void testGetRepayAmountToShow_InGrayScale_AllFeesZeroOrNull_ReturnOriginalAmount() {
        // Given
        RepayPlanBo plan = new RepayPlanBo();
        plan.setRepayAmount(10000); // 100元

        // When
        int result = lendH5Manage.getRepayAmountToShow(plan, true);

        // Then
        assertEquals(10000, result);
    }

    /**
     * 测试 getRepayAmountToShow 方法在还款金额为null时返回0
     */
    @Test
    public void testGetRepayAmountToShow_RepayAmountIsNull_ReturnZero() {
        // Given
        RepayPlanBo plan = new RepayPlanBo();

        // When
        int result = lendH5Manage.getRepayAmountToShow(plan, true);

        // Then
        assertEquals(0, result);
    }

    /**
     * 测试 buildMethodTag - 无其他服务费场景
     */
    @Test
    public void testBuildMethodTag_NoExtraFee() throws Exception {
        // Given
        LendSchemeTrailResp resp = toObject("mockData/lendv3/buildMethodTag_noExtraFee.json", LendSchemeTrailResp.class);
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        when(configs.getOtherFeeShowStyle()).thenReturn(1);

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, resp, methodInfo);

        // Then - 无其他服务费，tag应该为null
        assertNull(methodInfo.getTag());
    }

    /**
     * 测试 buildMethodTag - 无优惠场景
     */
    @Test
    public void testBuildMethodTag_NoDiscount() throws Exception {
        // Given
        LendSchemeTrailResp resp = toObject("mockData/lendv3/buildMethodTag_noDiscount.json", LendSchemeTrailResp.class);
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        when(configs.getOtherFeeShowStyle()).thenReturn(1);

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, resp, methodInfo);

        // Then - 无优惠，应该展示首期金额
        assertNotNull(methodInfo.getTag());
        assertEquals("服务费首期¥59.01", methodInfo.getTag());
    }

    /**
     * 测试 buildMethodTag - 全部优惠场景
     */
    @Test
    public void testBuildMethodTag_FullDiscount() throws Exception {
        // Given
        LendSchemeTrailResp resp = toObject("mockData/lendv3/buildMethodTag_fullDiscount.json", LendSchemeTrailResp.class);
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        when(configs.getOtherFeeShowStyle()).thenReturn(1);

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, resp, methodInfo);

        // Then - 全部优惠
        assertNotNull(methodInfo.getTag());
        assertEquals("服务费全部减免", methodInfo.getTag());
    }

    /**
     * 测试 buildMethodTag - 前N期优惠后为0
     */
    @Test
    public void testBuildMethodTag_FrontDiscount() throws Exception {
        // Given
        LendSchemeTrailResp resp = toObject("mockData/lendv3/buildMethodTag_frontDiscount.json", LendSchemeTrailResp.class);
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        when(configs.getOtherFeeShowStyle()).thenReturn(1);

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, resp, methodInfo);

        // Then - 前2期优惠
        assertNotNull(methodInfo.getTag());
        assertEquals("服务费首期¥0，已优惠2期数", methodInfo.getTag());
    }

    /**
     * 测试 buildMethodTag - 后N期优惠后为0
     */
    @Test
    public void testBuildMethodTag_BackDiscount() throws Exception {
        // Given
        LendSchemeTrailResp resp = toObject("mockData/lendv3/buildMethodTag_backDiscount.json", LendSchemeTrailResp.class);
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        when(configs.getOtherFeeShowStyle()).thenReturn(1);

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, resp, methodInfo);

        // Then - 后2期优惠
        assertNotNull(methodInfo.getTag());
        assertEquals("服务费首期¥59.01，已优惠2期数", methodInfo.getTag());
    }

    /**
     * 测试 buildMethodTag - otherFeeShowStyle为0时不处理
     */
    @Test
    public void testBuildMethodTag_ShowStyleDisabled() throws Exception {
        // Given
        LendSchemeTrailResp resp = toObject("mockData/lendv3/buildMethodTag_noDiscount.json", LendSchemeTrailResp.class);
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        when(configs.getOtherFeeShowStyle()).thenReturn(0);

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, resp, methodInfo);

        // Then - showStyle为0时不设置tag
        assertNull(methodInfo.getTag());
    }

    /**
     * 测试 buildMethodTag - 空参数处理
     */
    @Test
    public void testBuildMethodTag_NullParameters() throws Exception {
        // Given
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();

        // When
        Method method = LendH5Manage.class.getDeclaredMethod("buildMethodTag", LendSchemeTrailResp.class, H5RepaymentMethodInfo.class);
        method.setAccessible(true);
        method.invoke(lendH5Manage, null, methodInfo);

        // Then - 空参数不设置tag
        assertNull(methodInfo.getTag());
    }
}
