package cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.util;

import cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.constants.LendDescPrefixEnum;
import org.apache.commons.lang3.StringUtils;

/**
 * @author limingliang
 */
public class LendDescUtils {

    private LendDescUtils() {
    }

    public static String bgPrefix() {
        return wrapPrefix(LendDescPrefixEnum.BG);
    }

    public static String rpcPrefix() {
        return wrapPrefix(LendDescPrefixEnum.RPC);
    }

    public static String systemPrefix() {
        return wrapPrefix(LendDescPrefixEnum.SYSTEM);
    }

    public static boolean isBgFailReason(String failReason) {
        return StringUtils.startsWith(failReason, wrapPrefix(LendDescPrefixEnum.BG));
    }

    public static String wrapPrefix(LendDescPrefixEnum prefixEnum) {
        return "「" + prefixEnum.getPrefix() + "」";
    }

}
