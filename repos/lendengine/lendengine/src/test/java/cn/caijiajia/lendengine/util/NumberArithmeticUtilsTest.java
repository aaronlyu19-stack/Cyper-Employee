package cn.caijiajia.lendengine.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class NumberArithmeticUtilsTest {

    @Test
    public void testSafeAdd() {
        Assert.assertNotNull(NumberArithmeticUtils.safeAdd(null));
        NumberArithmeticUtils.safeAdd(CheckTypesEnum.CHECK_ARGUMENT.getCode());
        NumberArithmeticUtils.safeAdd(1, 2, 3);
    }

    @Test
    public void testSafeMultiply() {
        NumberArithmeticUtils.safeMultiply(null, null);
        Assert.assertNotNull(NumberArithmeticUtils.safeMultiply(0.1, 0.2));
    }
}
