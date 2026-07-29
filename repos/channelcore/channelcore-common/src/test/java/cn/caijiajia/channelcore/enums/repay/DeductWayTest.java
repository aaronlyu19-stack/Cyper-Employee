package cn.caijiajia.channelcore.enums.repay;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * DeductWay 枚举类单元测试
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
public class DeductWayTest {

    @Test
    public void testEnumValues() {
        // 验证枚举值存在
        assertEquals(4, DeductWay.values().length);
        assertNotNull(DeductWay.THIRD_PAY_DEDUCT);
        assertNotNull(DeductWay.XD_DEDUCT);
        assertNotNull(DeductWay.PARTNER_DEDUCT);
        assertNotNull(DeductWay.OFFLINE_PAY);
    }

    @Test
    public void testEnumCaption() {
        // 验证枚举描述
        assertEquals("三方支付扣款", DeductWay.THIRD_PAY_DEDUCT.getCaption());
        assertEquals("小贷扣款", DeductWay.XD_DEDUCT.getCaption());
        assertEquals("合作方扣款", DeductWay.PARTNER_DEDUCT.getCaption());
        assertEquals("线下还款", DeductWay.OFFLINE_PAY.getCaption());
    }

    @Test
    public void testEnumValueOf() {
        // 测试valueOf方法
        assertEquals(DeductWay.THIRD_PAY_DEDUCT, DeductWay.valueOf("THIRD_PAY_DEDUCT"));
        assertEquals(DeductWay.XD_DEDUCT, DeductWay.valueOf("XD_DEDUCT"));
        assertEquals(DeductWay.PARTNER_DEDUCT, DeductWay.valueOf("PARTNER_DEDUCT"));
        assertEquals(DeductWay.OFFLINE_PAY, DeductWay.valueOf("OFFLINE_PAY"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnumValueOfInvalid() {
        // 测试无效的枚举名称
        DeductWay.valueOf("INVALID_DEDUCT");
    }

    @Test
    public void testEnumEquality() {
        // 测试枚举相等性
        DeductWay way1 = DeductWay.THIRD_PAY_DEDUCT;
        DeductWay way2 = DeductWay.valueOf("THIRD_PAY_DEDUCT");
        assertSame(way1, way2);
    }

    @Test
    public void testOfflinePayProperties() {
        // 专门测试 OFFLINE_PAY 属性
        assertEquals("OFFLINE_PAY", DeductWay.OFFLINE_PAY.name());
        assertEquals("线下还款", DeductWay.OFFLINE_PAY.getCaption());
        assertEquals(3, DeductWay.OFFLINE_PAY.ordinal()); // 第四个枚举值，索引为3
    }
}