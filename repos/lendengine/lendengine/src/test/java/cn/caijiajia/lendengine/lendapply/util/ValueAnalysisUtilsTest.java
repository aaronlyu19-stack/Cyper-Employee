package cn.caijiajia.lendengine.lendapply.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class ValueAnalysisUtilsTest {

    @Test
    public void testWarnForEmpty() {
        ValueAnalysisUtils.warnForEmpty(null, "单元测试用");
        ValueAnalysisUtils.warnForEmpty(1, "单元测试用");
        ValueAnalysisUtils.warnForEmpty("", "单元测试用");
        Assert.assertNotNull(ValueAnalysisUtils.warnForEmpty("1", "单元测试用"));
    }
}
