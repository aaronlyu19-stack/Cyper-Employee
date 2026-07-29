package cn.caijiajia.feecalculator.common.util;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/7/25 11:45 AM
 */
public class IntegerUtilTest {

    @Test
    public void subtract() {
        assertEquals(IntegerUtil.subtract(1, null), -1);
        assertEquals(IntegerUtil.subtractAll(8,1,2),5);
        assertEquals(IntegerUtil.subtractAll(null,1,2),-3);
        assertEquals(IntegerUtil.subtractAll(null,null,2),-2);
        assertEquals(IntegerUtil.subtractAll(1,null,2),-1);
        assertEquals(IntegerUtil.subtractAll(1,null,null),1);
        assertEquals(IntegerUtil.subtractAll(1), 1);
        assertEquals(IntegerUtil.subtractAll(null,null,null), 0);
        assertEquals(IntegerUtil.subtractAll(null), 0);
        assertEquals(IntegerUtil.subtractAll(null, null), 0);
    }


    /**
     * 获取一个Integer对象的取值，过滤null,默认为0
     */
    @Test
    public void testNullToZeroInt() {
        assertEquals("IntegerUtil.nullToZeroInt() test failed.", 9, IntegerUtil.nullToZeroInt(9));
        assertEquals("IntegerUtil.nullToZeroInt() test failed.", 0, IntegerUtil.nullToZeroInt(null));
    }

    /**
     * Integer加法计算，支持多个加数连续相加
     */
    @Test
    public void testAdd() {
        assertEquals("IntegerUtil.add() test failed.", new Integer(9), IntegerUtil.add(9));
        assertEquals("IntegerUtil.add() test failed.", new Integer(9), IntegerUtil.add(9,null));
        assertEquals("IntegerUtil.add() test failed.", new Integer(9), IntegerUtil.add(null,9));
        assertEquals("IntegerUtil.add() test failed.", new Integer(10), IntegerUtil.add(1,9));
        assertEquals("IntegerUtil.add() test failed.", new Integer(20), IntegerUtil.add(9, 1, -2, 12));
        assertEquals("IntegerUtil.add() test failed.", new Integer(20), IntegerUtil.add(9, 1, null, -2, 12));
    }



    /**
     * Integer加法计算，支持多个加数连续相加
     */
    @Test
    public void testCompare() {
        assertEquals("IntegerUtil.compare() test failed.", 0, IntegerUtil.compare(9, 9));
        assertEquals("IntegerUtil.compare() test failed.", -1, IntegerUtil.compare(8, 9));
        assertEquals("IntegerUtil.compare() test failed.", 1, IntegerUtil.compare(9, 8));
        assertEquals("IntegerUtil.compare() test failed.", 1, IntegerUtil.compare(9, null));
        assertEquals("IntegerUtil.compare() test failed.", -1, IntegerUtil.compare(null, 9));
        assertEquals("IntegerUtil.compare() test failed.", 0, IntegerUtil.compare(null, 0));
        assertEquals("IntegerUtil.compare() test failed.", 0, IntegerUtil.compare(null, null));
    }
}