package cn.caijiajia.channelcore.enums.repay;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PayType 枚举类单元测试
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
public class PayTypeTest {

    @Test
    public void testEnumValues() {
        // 验证枚举值存在
        assertEquals(20, PayType.values().length);
        assertNotNull(PayType.ZA_PAY);
        assertNotNull(PayType.AO_OFFLINE_PAY);
        assertNotNull(PayType.ALIPAY_API);
        assertNotNull(PayType.OVER_PAY);
        assertNotNull(PayType.BALANCE_PAY);
        assertNotNull(PayType.DEBIT_CARD);
        assertNotNull(PayType.HAIER_PAY);
    }

    @Test
    public void testEnumCaption() {
        // 验证枚举描述
        assertEquals("银行卡支付", PayType.DEBIT_CARD.getCaption());
        assertEquals("溢缴款支付", PayType.OVER_PAY.getCaption());
        assertEquals("溢缴款支付", PayType.BALANCE_PAY.getCaption());
    }

    @Test
    public void testEnumValueOf() {
        // 测试valueOf方法
        assertEquals(PayType.OVER_PAY, PayType.valueOf("OVER_PAY"));
    }

    @Test
    public void testDeprecatedEnum() {
        // 测试已废弃的枚举
        assertNotNull(PayType.BALANCE_PAY);
        assertEquals("溢缴款支付", PayType.BALANCE_PAY.getCaption());

        // BALANCE_PAY应该与OVER_PAY有相同的caption
        assertEquals(PayType.OVER_PAY.getCaption(), PayType.BALANCE_PAY.getCaption());
    }

    @Test
    public void testEnumEquality() {
        // 测试枚举相等性
        PayType type1 = PayType.OVER_PAY;
        PayType type2 = PayType.valueOf("OVER_PAY");
        assertSame(type1, type2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnumValueOfInvalid() {
        // 测试无效的枚举名称
        PayType.valueOf("INVALID_PAY_TYPE");
    }
}