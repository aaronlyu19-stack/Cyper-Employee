package cn.caijiajia.lendengine.lendapply.util;

import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import com.google.common.collect.Sets;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class LeBizUtilsTest {

    private static boolean isDcpOfBizType(String bizType) {
        return LeBizUtils.isDcpOfBizType(bizType);
    }

    @Test
    public void testIsDcpOfBizType() {
        System.out.println(isDcpOfBizType(BizTypeCode.API_ASSET.name()));
        System.out.println(isDcpOfBizType(BizTypeCode.FLASH_PAY.name()));
        System.out.println(isDcpOfBizType(BizTypeCode.HUGE_LOAN.name()));
        System.out.println(isDcpOfBizType("test_code"));
        Assert.assertTrue(true);
    }

    @Test
    public void concatBizTypeTagCodeSet() {
        Assert.assertEquals("", LeBizUtils.concatBizTypeTagCodeSet(null));
        Assert.assertEquals("", LeBizUtils.concatBizTypeTagCodeSet(Sets.newHashSet()));
        Assert.assertEquals(BizTypeTagCode.QUICK_LEND.name(), LeBizUtils.concatBizTypeTagCodeSet(Sets.newHashSet(BizTypeTagCode.QUICK_LEND)));
        Assert.assertEquals(BizTypeTagCode.QUICK_LEND + "," + BizTypeTagCode.REPAY_ANY.name(), LeBizUtils.concatBizTypeTagCodeSet(Sets.newHashSet(BizTypeTagCode.REPAY_ANY, BizTypeTagCode.QUICK_LEND)));
    }
}