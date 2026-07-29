
package cn.caijiajia.loancore.common.type;

import org.springframework.util.StringUtils;

/**
 * 是否标记
 *
 * @author wangtaotao
 */
public enum Indicator {
    /**
     * 是
     */
    Y,
    /**
     * 否
     */
    N;

    public static Boolean isTrue(Indicator indicator) {
        return Y.equals(indicator);
    }

    public static Boolean isTrue(String indicator) {
        return Y.name().equals(indicator);
    }

    public static Boolean isFalse(Indicator indicator) {
        return !Y.equals(indicator);
    }

    /**
     * 获取枚举值
     *
     * @param indicator 枚举
     * @return indicator
     */
    public static Indicator valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return Indicator.valueOf(indicator);
    }

    /**
     * 获取枚举值
     *
     * @param indicator 枚举
     * @return indicator
     */
    public static String valueFrom(Indicator indicator) {
        if (indicator == null) {
            return null;
        }
        return indicator.name();
    }

}
