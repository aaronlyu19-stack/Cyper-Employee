package cn.caijiajia.channelcore.constants.enums;

/**
 * <pre>
 * 是否判断标记
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/14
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

    /**
     * 判断是否为Y
     *
     * @return boolean
     */
    public boolean isTrue() {
        return this.equals(Y);
    }

    /**
     * 判断是否为N
     *
     * @return boolean
     */
    public boolean isFalse() {
        return this.equals(N);
    }

    /**
     * 判断是否为Y
     *
     * @return boolean
     */
    public static boolean isTrue(Indicator indicator) {
        return Y.equals(indicator);
    }

    /**
     * 判断是否为N
     *
     * @return boolean
     */
    public static boolean isFalse(Indicator indicator) {
        return N.equals(indicator);
    }

    /**
     * 根据名称获取枚举
     *
     * @param name 枚举name
     * @return Indicator
     */
    public static Indicator getByName(String name) {
        for (Indicator indicator : Indicator.values()) {
            if (indicator.name().equals(name)) {
                return indicator;
            }
        }
        return null;
    }
}
