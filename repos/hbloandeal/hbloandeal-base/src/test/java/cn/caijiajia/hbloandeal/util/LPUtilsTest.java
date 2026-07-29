package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.tradeorder.common.resp.view.dom.AmountComp;
import org.junit.Assert;
import org.junit.Test;

/**
 * LPUtils 单元测试
 * 测试工具类的通用方法
 *
 * @author test
 * @date 2025-11-16
 */
public class LPUtilsTest extends BaseMockTest {

    /**
     * 测试 safeGetTotalAmount - AmountComp为null的情况
     * 验证：当AmountComp为null时，返回0
     */
    @Test
    public void testSafeGetTotalAmount_NullAmountComp() {
        // 执行方法
        int result = LPUtils.safeGetTotalAmount(null);

        // 验证结果
        Assert.assertEquals("AmountComp为null时应返回0", 0, result);
    }

    /**
     * 测试 safeGetTotalAmount - totalAmount为null的情况
     * 验证：当totalAmount()返回null时，返回0
     */
    @Test
    public void testSafeGetTotalAmount_NullTotalAmount() {
        // 准备测试数据 - totalAmount()为null的情况
        AmountComp amountComp = new AmountComp();
        // 不设置任何金额，totalAmount()应该返回null或0

        // 执行方法
        int result = LPUtils.safeGetTotalAmount(amountComp);

        // 验证结果
        Assert.assertEquals("totalAmount为null时应返回0", 0, result);
    }

    /**
     * 测试 safeGetTotalAmount - 正常金额的情况
     * 验证：正确返回totalAmount的值
     */
    @Test
    public void testSafeGetTotalAmount_ValidAmount() {
        // 准备测试数据
        AmountComp amountComp = new AmountComp();
        amountComp.setPrincipal(100000);  // 本金1000元
        amountComp.setInterest(5000);     // 利息50元
        amountComp.setFee(2000);          // 费用20元

        // 执行方法
        int result = LPUtils.safeGetTotalAmount(amountComp);

        // 验证结果 - totalAmount应该是所有费项之和
        int expectedTotal = amountComp.totalAmount();
        Assert.assertEquals("应返回totalAmount的值", expectedTotal, result);
        Assert.assertTrue("总金额应大于0", result > 0);
    }

    /**
     * 测试 safeGetTotalAmount - 金额为0的情况
     * 验证：当所有费项都为0时，返回0
     */
    @Test
    public void testSafeGetTotalAmount_ZeroAmount() {
        // 准备测试数据
        AmountComp amountComp = new AmountComp();
        amountComp.setPrincipal(0);
        amountComp.setInterest(0);
        amountComp.setFee(0);
        amountComp.setWarrantyFee(0);

        // 执行方法
        int result = LPUtils.safeGetTotalAmount(amountComp);

        // 验证结果
        Assert.assertEquals("所有费项为0时应返回0", 0, result);
    }

    /**
     * 测试 safeGetTotalAmount - 包含负数的情况
     * 验证：正确处理负数（如退款场景）
     */
    @Test
    public void testSafeGetTotalAmount_NegativeAmount() {
        // 准备测试数据 - 包含负数的情况（如优惠）
        AmountComp amountComp = new AmountComp();
        amountComp.setPrincipal(100000);  // 本金1000元
        amountComp.setInterest(-5000);    // 利息优惠-50元

        // 执行方法
        int result = LPUtils.safeGetTotalAmount(amountComp);

        // 验证结果
        int expectedTotal = amountComp.totalAmount();
        Assert.assertEquals("应正确处理负数", expectedTotal, result);
    }

    /**
     * 测试 safeGetTotalAmount - 大金额的情况
     * 验证：正确处理大金额
     */
    @Test
    public void testSafeGetTotalAmount_LargeAmount() {
        // 准备测试数据
        AmountComp amountComp = new AmountComp();
        amountComp.setPrincipal(50000000);  // 本金50万元
        amountComp.setInterest(2000000);    // 利息2万元
        amountComp.setFee(500000);          // 费用5000元

        // 执行方法
        int result = LPUtils.safeGetTotalAmount(amountComp);

        // 验证结果
        int expectedTotal = amountComp.totalAmount();
        Assert.assertEquals("应正确处理大金额", expectedTotal, result);
        Assert.assertTrue("大金额应正确计算", result > 50000000);
    }

    /**
     * 测试 nvl 方法 - String类型
     * 验证：String类型使用defaultIfEmpty逻辑
     */
    @Test
    public void testNvl_String() {
        // 测试null值
        Assert.assertEquals("null应返回默认值", "default", LPUtils.nvl(null, "default"));

        // 测试空字符串
        Assert.assertEquals("空字符串应返回默认值", "default", LPUtils.nvl("", "default"));

        // 测试非空值
        Assert.assertEquals("非空值应返回原值", "value", LPUtils.nvl("value", "default"));
    }

    /**
     * 测试 nvl 方法 - Integer类型
     * 验证：Integer类型使用null判断逻辑
     */
    @Test
    public void testNvl_Integer() {
        // 测试null值
        Assert.assertEquals("null应返回默认值", Integer.valueOf(100), LPUtils.nvl(null, 100));

        // 测试0值
        Assert.assertEquals("0值应返回0", Integer.valueOf(0), LPUtils.nvl(0, 100));

        // 测试非null值
        Assert.assertEquals("非null值应返回原值", Integer.valueOf(50), LPUtils.nvl(50, 100));
    }

    /**
     * 测试 nvl 方法 - 其他对象类型
     * 验证：其他类型使用null判断逻辑
     */
    @Test
    public void testNvl_Object() {
        // 测试null值
        Long defaultValue = 100L;
        Assert.assertEquals("null应返回默认值", defaultValue, LPUtils.nvl(null, defaultValue));

        // 测试非null值
        Long value = 50L;
        Assert.assertEquals("非null值应返回原值", value, LPUtils.nvl(value, defaultValue));
    }
}
