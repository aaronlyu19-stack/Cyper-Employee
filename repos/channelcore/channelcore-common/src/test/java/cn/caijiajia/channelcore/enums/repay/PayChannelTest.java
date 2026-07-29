package cn.caijiajia.channelcore.enums.repay;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PayChannel 枚举类单元测试
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
public class PayChannelTest {

    @Test
    public void testEnumValues() {
        // 验证枚举值存在
        assertEquals(10, PayChannel.values().length);
        assertNotNull(PayChannel.PAYMENT);
        assertNotNull(PayChannel.PARTNER);
    }

    @Test
    public void testEnumCaption() {
        // 验证枚举描述
        assertEquals("数禾支付", PayChannel.PAYMENT.getCaption());
        assertEquals("合作方渠道", PayChannel.PARTNER.getCaption());
    }

    @Test
    public void testEnumValueOf() {
        // 测试valueOf方法
        assertEquals(PayChannel.PAYMENT, PayChannel.valueOf("PAYMENT"));
        assertEquals(PayChannel.PARTNER, PayChannel.valueOf("PARTNER"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnumValueOfInvalid() {
        // 测试无效的枚举名称
        PayChannel.valueOf("INVALID_CHANNEL");
    }

    @Test
    public void testEnumEquality() {
        // 测试枚举相等性
        PayChannel channel1 = PayChannel.PAYMENT;
        PayChannel channel2 = PayChannel.valueOf("PAYMENT");
        assertSame(channel1, channel2);
    }
}