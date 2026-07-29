package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import com.google.common.collect.Sets;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import java.util.Optional;
import java.util.Set;

/**
 * @author limingliang
 */
public class LeBizTypeTagUtilsTest {

    @Test
    public void testFixBizTypeTag() {
        String tagRes = LeBizTypeTagUtils.fixBizTypeTag(BizTypeTagCode.TIMED_LEND.getTag() + " , " + RepaymentEnum.ANY_REPAY);
        Assert.assertEquals(BizTypeTagCode.TIMED_LEND.getTag() + "," + BizTypeTagCode.REPAY_ANY, tagRes);

        tagRes = LeBizTypeTagUtils.fixBizTypeTag(",");
        Assert.assertEquals("", tagRes);
        tagRes = LeBizTypeTagUtils.fixBizTypeTag("");
        Assert.assertEquals("", tagRes);
        tagRes = LeBizTypeTagUtils.fixBizTypeTag(null);
        Assert.assertNull(tagRes);
    }

    @Test
    public void testIntersectionAny() {
        Optional<BizTypeTagCode> optional = LeBizTypeTagUtils.intersectionAny(Sets.newHashSet(BizTypeTagCode.TIMED_LEND, BizTypeTagCode.REPAY_ANY, BizTypeTagCode.QUICK_LEND), LeBizTypeTagUtils.PROTOCOL_PAYMENT_SUPPORTED_TAG);
        Assert.assertTrue(LeBizTypeTagUtils.PROTOCOL_PAYMENT_SUPPORTED_TAG.contains(optional.get()));

        optional = LeBizTypeTagUtils.intersectionAny(Sets.newHashSet(BizTypeTagCode.REPAY_ANY), Sets.newHashSet(BizTypeTagCode.TIMED_LEND, BizTypeTagCode.REPAY_ANY, BizTypeTagCode.QUICK_LEND));
        Assert.assertSame(BizTypeTagCode.REPAY_ANY, optional.get());

        optional = LeBizTypeTagUtils.intersectionAny(Sets.newHashSet(BizTypeTagCode.TIMED_LEND, BizTypeTagCode.QUICK_LEND), Sets.newHashSet(BizTypeTagCode.QUICK_LEND));
        Assert.assertSame(BizTypeTagCode.QUICK_LEND, optional.get());

        optional = LeBizTypeTagUtils.intersectionAny(LeBizTypeTagUtils.PROTOCOL_PAYMENT_SUPPORTED_TAG, Sets.newHashSet());
        Assert.assertFalse(optional.isPresent());
        optional = LeBizTypeTagUtils.intersectionAny(Sets.newHashSet(), LeBizTypeTagUtils.PROTOCOL_PAYMENT_SUPPORTED_TAG);
        Assert.assertFalse(optional.isPresent());
        optional = LeBizTypeTagUtils.intersectionAny(Sets.newHashSet(), Sets.newHashSet());
        Assert.assertFalse(optional.isPresent());
    }

    @Test
    public void testParseBizTypeTag() {
        String rawTag = BizTypeTagCode.TIMED_LEND.getTag() + ", 单元测试TEST：, REPAY_ANY , ANY_REPAY , " + BizTypeTagCode.QUICK_LEND.getTag();
        Set<BizTypeTagCode> resTag = LeBizTypeTagUtils.parseBizTypeTag(rawTag);
        Assert.assertEquals(3, resTag.size());
        Assert.assertEquals(resTag, Sets.newHashSet(BizTypeTagCode.TIMED_LEND, BizTypeTagCode.QUICK_LEND, BizTypeTagCode.REPAY_ANY));

        rawTag = ", , ";
        resTag = LeBizTypeTagUtils.parseBizTypeTag(rawTag);
        Assert.assertTrue(resTag.isEmpty());

        resTag = LeBizTypeTagUtils.parseBizTypeTag(null);
        Assert.assertTrue(resTag.isEmpty());

        rawTag = "REPAY_ANY , ANY_REPAY ";
        resTag = LeBizTypeTagUtils.parseBizTypeTag(rawTag);
        Assert.assertEquals(1, resTag.size());
        Assert.assertTrue(resTag.contains(BizTypeTagCode.REPAY_ANY));
    }
}
