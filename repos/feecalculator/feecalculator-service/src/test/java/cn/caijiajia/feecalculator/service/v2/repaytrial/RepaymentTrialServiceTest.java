package cn.caijiajia.feecalculator.service.v2.repaytrial;

import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.Map;

public class RepaymentTrialServiceTest {

    @Test
    public void transferMapListToList() {
        Map<String, List<Integer>> stringListMap = Maps.newHashMap();

        stringListMap.put("a", Lists.newArrayList(1, 2, 3));
        stringListMap.put("b", Lists.newArrayList(4,5,6));
        stringListMap.put("c", Lists.newArrayList(5,6,7));

        List<Integer> result = RepaymentTrialService.transferMapListByList(stringListMap);

        System.out.println(result);
        Assert.assertTrue(result.contains(1));
        Assert.assertTrue(result.contains(2));
        Assert.assertTrue(result.contains(3));
        Assert.assertTrue(result.contains(4));
        Assert.assertTrue(result.contains(5));
        Assert.assertTrue(result.contains(6));
        Assert.assertTrue(result.contains(7));
        Assert.assertEquals(9, result.size());

    }
}