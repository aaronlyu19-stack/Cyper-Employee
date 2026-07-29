package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class EnumUtilsTest {

    @Test
    public void testGetIfPresent() {
        EnumUtils.safetyConvert(BizTypeCode.class, BizTypeCode.CASH.name());
        EnumUtils.convertToString(BizTypeCode.CASH);
        EnumUtils.convertToString(null);
        EnumUtils.getValue((BizTypeCode) null, it -> it.name());
        Assert.assertEquals(BizTypeCode.CASH.name(), EnumUtils.getValue(BizTypeCode.CASH, it -> it.name()).orElse(null));
    }
}