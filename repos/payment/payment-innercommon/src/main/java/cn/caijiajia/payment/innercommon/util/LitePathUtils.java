package cn.caijiajia.payment.innercommon.util;

import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/11/4
 */
public class LitePathUtils {

    private LitePathUtils() {
    }

    public static String urlJoint(String domain, String path) {
        domain = StringUtils.removeEnd(domain, "/");
        path = StringUtils.removeStart(path, "/");
        return domain + "/" + path;
    }
}
