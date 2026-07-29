package cn.caijiajia.lendengine.util;

import com.google.common.base.Optional;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @program loan
 * @description:
 * @author: moruihai
 * @create: 2020/05/08 23:06
 */
public class NumberArithmeticUtils {
    public static final BigDecimal ONE_HUNDRED = new BigDecimal(100);

    /**
     * Integer加法运算的封装
     *
     * @param b1 第一个数
     * @param bn 需要加的加法数组
     * @return
     * @注 ： Optional  是属于com.google.common.base.Optional<T> 下面的class
     */
    public static Integer safeAdd(Integer b1, Integer... bn) {
        if (null == b1) {
            b1 = 0;
        }
        Integer r = b1;
        if (null != bn) {
            for (Integer b : bn) {
                r += Optional.fromNullable(b).or(0);
            }
        }
        return r > 0 ? r : 0;
    }

    /**
     * BigDecimal的安全减法运算
     *
     * @param isZero 减法结果为负数时是否返回0，true是返回0（金额计算时使用），false是返回负数结果
     * @param b1     被减数
     * @param bn     需要减的减数数组
     * @return
     */
    public static BigDecimal safeSubtract(Boolean isZero, BigDecimal b1, BigDecimal... bn) {
        if (null == b1) {
            b1 = BigDecimal.ZERO;
        }
        BigDecimal r = b1;
        if (null != bn) {
            for (BigDecimal b : bn) {
                r = r.subtract((null == b ? BigDecimal.ZERO : b));
            }
        }
        return isZero ? (r.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : r) : r;
    }

    /**
     * BigDecimal的除法运算封装，如果除数或者被除数为0，返回默认值
     * 默认返回小数位后2位，用于金额计算
     *
     * @param b1
     * @param b2
     * @param defaultValue
     * @return
     */
    public static <T extends Number> BigDecimal safeDivide(T b1, T b2, BigDecimal defaultValue) {
        if (null == b1 || null == b2) {
            return defaultValue;
        }
        try {
            return BigDecimal.valueOf(b1.doubleValue()).divide(BigDecimal.valueOf(b2.doubleValue()), 2, BigDecimal.ROUND_HALF_UP);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * BigDecimal的乘法运算封装
     *
     * @param b1
     * @param b2
     * @return
     */
    public static <T extends Number> BigDecimal safeMultiply(T b1, T b2) {
        if (null == b1 || null == b2) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(b1.doubleValue()).multiply(BigDecimal.valueOf(b2.doubleValue()));
    }

    /**
     * Integer的取小逻辑
     *
     * @param a
     * @param b
     * @return
     */
    public static Integer minAmount(Integer a, Integer b) {
        if (a.equals(b)) {
            return a;
        }
        if (a > b) {
            return b;
        }
        return a;
    }

    /**
     * Integer的取大逻辑
     *
     * @param a
     * @param b
     * @return
     */
    public static Integer maxAmount(Integer a, Integer b) {
        if (a.equals(b)) {
            return a;
        }
        if (a > b) {
            return a;
        }
        return b;
    }

    /**
     * 根据指定的新规模调整费率的精度
     * <p>此方法将传入的费率字符串转换为BigDecimal类型，并根据指定的新规模调整其精度。
     * 如果输入的费率字符串为空，则返回0。
     * <p>使用RoundingMode.DOWN模式，确保不进行四舍五入，精确地设置小数位数。
     *
     * @param feeRate  费率字符串，要进行精度调整的原始费率。
     * @param newScale 新的小数位数，用于调整费率的精度。
     * @return 调整精度后的费率BigDecimal对象。如果输入为空，则返回0
     */
    public static BigDecimal feeRateByScaleDown(String feeRate, Integer newScale) {
        // 检查费率字符串是否为空，若为空则直接返回0
        if (StringUtils.isEmpty(feeRate)) {
            return BigDecimal.ZERO;
        }
        // 将费率字符串转换为BigDecimal类型
        BigDecimal bigDecimal = new BigDecimal(feeRate);
        // 调整精度，使用向下取整的模式
        return bigDecimal.setScale(newScale, RoundingMode.DOWN);
    }


}
