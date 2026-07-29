package cn.caijiajia.repayengine.service.test.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class NumberUtil {

    private NumberUtil() {
    }

    public static String toStringWithLength(int stage, int length) {
        String s = "" + stage;
        return StringUtils.repeat('0', length - s.length()) + s;
    }
}
