package cn.caijiajia.payment.innercommon.util;

import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
public class LitePayUtils {

    private LitePayUtils() {
    }

    public static boolean isProduction(String env) {
        if (StringUtils.equals("local", env) || StringUtils.equals("dev", env) || StringUtils.equals("sit", env)) {
            return false;
        }
        return true;
    }
}
