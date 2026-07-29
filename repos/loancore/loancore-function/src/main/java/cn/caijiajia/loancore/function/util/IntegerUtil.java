package cn.caijiajia.loancore.function.util;

import java.math.BigDecimal;
import java.util.Arrays;

public class IntegerUtil {
    public static final int ZERO =0;
    public static final int ONE =1;
    public static final int TEN = 10;
    public static final int HUNDRED = 100;
    public static int null2Zero(Integer val) {
        return val == null ? ZERO : val;
    }

    public static int null2Zero(BigDecimal val) {
        return val == null ? ZERO : val.intValue();
    }

    public static int sum(Integer... values) {
        return Arrays.stream(values).mapToInt(IntegerUtil::null2Zero).sum();
    }

    /**
     * 计算负值
     * @param val 待计算值
     * @return 对应负值，入参为null时返0
     */
    public static int negative(Integer val) {
        if (val == null) {
            return 0;
        }
        return -val;
    }

    /**
     * 判断给定的Integer值是否不小于零。
     *
     * @param value 要比较的Integer对象。
     * @return 如果value小于零，则返回true；否则返回false。
     * 如果value为null，则视为不小于零，返回true。
     */
    public static boolean notLessThanZero(Integer value) {
        if (value == null) {
            return true;
        }
        return value >= 0;
    }

    public static int minus(Integer v1,Integer v2){
        return null2Zero(v1) - null2Zero(v2);
    }

    public static int plus(Integer v1,Integer v2){
        return null2Zero(v1) + null2Zero(v2);
    }

    public static int min(Integer v1, Integer v2) {
        return Integer.min(null2Zero(v1), null2Zero(v2));
    }
    public static int max(Integer v1, Integer v2) {
        return Integer.max(null2Zero(v1), null2Zero(v2));
    }
    public static int multiply(Integer v1,Integer v2){
        return null2Zero(v1) * null2Zero(v2);
    }

    public static BigDecimal divide(Integer v1,Integer v2){
        if (v1 == null || v1 == 0 || v2 == null || v2 == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(v1).divide(new BigDecimal(v2), BigDecimalUtil.DEFAULT_SCALE,
            BigDecimalUtil.DEFAULT_ROUNDINGMODE);
    }

    public static int compare(Integer x, Integer y) {
        return Integer.compare(null2Zero(x), null2Zero(y));
    }
}
