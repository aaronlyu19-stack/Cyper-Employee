package cn.caijiajia.loancore.function.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;


public class BigDecimalUtil {
    private static final String ZERO = "0";
    //默认小数点位数
    public static final int DEFAULT_SCALE = 15;
    public static final int INT_SCALE = 0;
    //丢弃位处理方式，参考DecimalFormat API
    public static final RoundingMode DEFAULT_ROUNDINGMODE = RoundingMode.HALF_UP;

    public static BigDecimal scale(BigDecimal value) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return value.setScale(DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    /**
     * 设置小数点位数
     *
     * @param value BigDecimal
     * @param scale 小数点位数
     * @return BigDecimal
     */
    public static BigDecimal scale(BigDecimal value, int scale) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return value.setScale(scale, DEFAULT_ROUNDINGMODE);
    }

    public static boolean equals(BigDecimal v1, BigDecimal v2){
        return v1.compareTo(v2) == 0;
    }

    public static BigDecimal intScale(BigDecimal value) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return value.setScale(INT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    public static BigDecimal null2Zero(BigDecimal val) {
        return val == null ? buildZero() : val;
    }

    public static BigDecimal buildZero() {
        return new BigDecimal(ZERO).setScale(DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    public static BigDecimal build(String value) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return new BigDecimal(value).setScale(DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    public static BigDecimal build(BigDecimal value) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return value.setScale(DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    public static BigDecimal build(Integer value) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return new BigDecimal(value).setScale(DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    /**
     * BigDecimal转int(四舍五入)
     * @param value BigDecimal
     * @return      int
     */
    public static int intValue(BigDecimal value) {
        ExceptionUtils.checkNotNull(value, "value should not be null");
        return value.setScale(BigDecimalUtil.INT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE).intValue();
    }

    public static BigDecimal sum(List<BigDecimal> values) {
        BigDecimal result = BigDecimal.ZERO;
        for(BigDecimal item : values){
            result = add(result,item);
        }
        return result;
    }


    public static BigDecimal add(BigDecimal v1, BigDecimal v2) {
        return BigDecimalUtil.scale(null2Zero(v1).add(null2Zero(v2)));
    }

    public static BigDecimal subtract(BigDecimal v1, BigDecimal v2) {
        return BigDecimalUtil.scale(null2Zero(v1).subtract(null2Zero(v2)));
    }

    public static BigDecimal multiply(BigDecimal v1, BigDecimal v2) {
        return BigDecimalUtil.scale(null2Zero(v1).multiply(null2Zero(v2)));
    }


    /**
     * @param v1 被除数
     * @param v2 除数
     * @return v1/v2
     */
    public static BigDecimal divide(BigDecimal v1, BigDecimal v2) {
        v2 = (v2 == null ? new BigDecimal(1) : v2);
        ExceptionUtils.checkArgument(v2.compareTo(buildZero()) != 0, "divide v2 should  not be 0");
        return null2Zero(v1).divide(v2, DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
    }

    /**
     * 求平均值
     * @param v1 v1
     * @param v2 v2
     * @return v1+v2/2
     */
    public static BigDecimal avg(BigDecimal v1, BigDecimal v2) {
        return divide(add(v1, v2), new BigDecimal(2));
    }

    /**
     * 求平均值
     * @param values v1.v2.v3.v4........
     * @return v1+v2+v3+v4......../size
     */
    public static BigDecimal avg(List<BigDecimal> values) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal val : values) {
            sum = sum.add(val);
        }
        return divide(sum, BigDecimal.valueOf(values.size()));
    }

    public static BigDecimal pow(BigDecimal base, int exponent) {
        if (exponent == 0) {
            throw new ArithmeticException("Divide by zero");
        }
        if (exponent < 0) {
            // 转换为正指数的pow操作
            BigDecimal inverse = base.pow(-exponent);
            return BigDecimal.ONE.divide(inverse, DEFAULT_SCALE, DEFAULT_ROUNDINGMODE);
        } else {
            // 正指数的pow操作
            return base.pow(exponent);
        }
    }

}
