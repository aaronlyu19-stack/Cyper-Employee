package cn.caijiajia.hbloandeal.util;

import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;
import java.util.List;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-12 14:15
 * @Description:
 */
public class IntegerUtils {
    /**
     * 转成int数组
     *
     * @param args1 list参数1
     * @param args2 可变列表参数2
     * @return
     */
    public static int[] mapToIntArray(final List<Integer> args1, Integer... args2) {
        List<Integer> args = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(args1)) {
            args.addAll(args1);
        }
        if (ArrayUtils.isNotEmpty(args2)) {
            args.addAll(Arrays.asList(args2));
        }
        return args.stream().mapToInt(Integer::valueOf).toArray();
    }

}
