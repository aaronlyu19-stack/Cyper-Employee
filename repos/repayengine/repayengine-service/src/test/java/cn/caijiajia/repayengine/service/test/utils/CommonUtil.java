package cn.caijiajia.repayengine.service.test.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
public class CommonUtil {

    private CommonUtil() {
    }

    public static String concatUri(String first, String second) {
        first = StringUtils.removeEnd(first, "/");
        second = StringUtils.removeStart(second, "/");
        return first + "/" + second;
    }
}
