package cn.caijiajia.repayengine.service.impl.repay.function;

import com.alibaba.fastjson.JSON;
import org.apache.curator.shaded.com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/4/9
 */
public class RepaymentHelperTest {

    @Test
    public void doSplitAmount() {
        assertEqualDoSplit(Lists.newArrayList(5000), "have", 2000, 5000);
        assertEqualDoSplit(Lists.newArrayList(6745645), "have", 4567, 6745645);
        assertEqualDoSplit(Lists.newArrayList(5200, 10), "none", 5200, 5210);
        assertEqualDoSplit(Lists.newArrayList(200, 200, 120), "none", 200, 520);
        assertEqualDoSplit(Lists.newArrayList(520), "error", 200, 520);
        assertEqualDoSplit(Lists.newArrayList(18000, 18000, 18000, 18000, 18000, 18000, 4568), "none", 18000, 112568);
        assertEqualDoSplit(Lists.newArrayList(34567), "none", 67890, 34567);
        assertEqualDoSplit(Lists.newArrayList(34567), "none", null, 34567);
        assertEqualDoSplit(Lists.newArrayList(180), "none", null, 180);
        assertEqualDoSplit(Lists.newArrayList(234), null, null, 234);
        assertEqualDoSplit(Lists.newArrayList(3456789), null, null, 3456789);
        assertEqualDoSplit(Lists.newArrayList(635), null, 34567, 635);
        assertEqualDoSplit(Lists.newArrayList(74666), null, 65432, 74666);

        assertNotEqualDoSplit(Lists.newArrayList(2100, 2100, 100), "have", 2100, 4300);
        assertNotEqualDoSplit(Lists.newArrayList(3456789), "none", 2100, 3456789);
    }

    private void assertEqualDoSplit(List<Integer> expected, String code, Integer maxAmount, int amount) {
        List<Integer> actual = RepaymentHelper.doSplitAmount(code, maxAmount, amount);
        Assert.assertEquals(JSON.toJSONString(expected), JSON.toJSONString(actual));
    }

    private void assertNotEqualDoSplit(List<Integer> expected, String code, Integer maxAmount, int amount) {
        List<Integer> actual = RepaymentHelper.doSplitAmount(code, maxAmount, amount);
        Assert.assertNotEquals(JSON.toJSONString(expected), JSON.toJSONString(actual));
    }
}
