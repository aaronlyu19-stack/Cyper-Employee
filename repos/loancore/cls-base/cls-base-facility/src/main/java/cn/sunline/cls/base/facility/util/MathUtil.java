package cn.sunline.cls.base.facility.util;

import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 数学计算工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/12/21
 */
public class MathUtil {

    /**
     * BigDecimal转Integer
     *
     * @param val
     * @return
     */
    public static Integer intValue(BigDecimal val) {
        return Optional.ofNullable(val).orElse(BigDecimal.ZERO).intValue();
    }

    /**
     * BigDecimal取绝对值后转Integer
     *
     * @param val
     * @return
     */
    public static Integer abs(BigDecimal val) {
        return Optional.ofNullable(val).map(BigDecimal::abs).orElse(BigDecimal.ZERO).intValue();
    }

    /**
     * Integer转BigDecimal
     * @param val
     * @return
     */
    public static BigDecimal bigDecimalValue(Integer val){
        return Optional.ofNullable(val).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
    }

    /**
     * BigDecimal带默认值
     *
     * @param value
     * @return
     */
    public static BigDecimal val(BigDecimal value) {
        return ObjectUtils.defaultIfNull(value, BigDecimal.ZERO);
    }

    /**
     * BigDecimal累加
     *
     * @param values
     * @return
     */
    public static BigDecimal add(BigDecimal... values) {
        BigDecimal result = BigDecimal.ZERO;
        if (values != null && values.length > 0) {
            for (BigDecimal value : values) {
                result = result.add(MathUtil.val(value));
            }
        }
        return result;
    }

    /**
     * BigDecimal相减
     *
     * @param source 原值
     * @return
     */
    public static BigDecimal subtract(BigDecimal source, BigDecimal target) {
        return MathUtil.val(source).subtract(MathUtil.val(target));
    }

    /**
     * 判断值是否大于0
     *
     * @param value
     * @return
     */
    public static boolean greaterThanZero(Integer value) {
        return value != null && value > 0;
    }

    /**
     * 判断值是否大于0
     *
     * @param value
     * @return
     */
    public static boolean greaterThanZero(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 判断值是否不等于0
     *
     * @param value
     * @return
     */
    public static boolean notEqualsZero(Integer value) {
        return value != null && value != 0;
    }

    /**
     * 判断值是否不等于0
     *
     * @param value
     * @return
     */
    public static boolean notEqualsZero(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) != 0;
    }

    /**
     * 判断值是否小于0
     *
     * @param value
     * @return
     */
    public static boolean lessThanZero(Integer value) {
        return value != null && value < 0;
    }

    /**
     * 判断值是否大于0
     *
     * @param values
     * @return
     */
    public static boolean anyGreaterThanZero(Integer... values) {
        if (values != null && values.length > 0) {
            return Arrays.stream(values).anyMatch(MathUtil::greaterThanZero);
        }
        return false;
    }

    /**
     * 判断值是否大于0
     *
     * @param values
     * @return
     */
    public static boolean anyGreaterThanZero(BigDecimal... values) {
        if (values != null && values.length > 0) {
            return Arrays.stream(values).anyMatch(MathUtil::greaterThanZero);
        }
        return false;
    }

    /**
     * 判断值是否小于0
     *
     * @param values
     * @return
     */
    public static boolean anyLessThanZero(Integer... values) {
        if (values != null && values.length > 0) {
            return Arrays.stream(values).anyMatch(MathUtil::lessThanZero);
        }
        return false;
    }

    /**
     * 判断值是不等于0
     *
     * @param values
     * @return
     */
    public static boolean anyNotEqualsZero(Integer... values) {
        if (values != null && values.length > 0) {
            return Arrays.stream(values).anyMatch(MathUtil::notEqualsZero);
        }
        return false;
    }

    /**
     * 判断值是不等于0
     *
     * @param values
     * @return
     */
    public static boolean anyNotEqualsZero(BigDecimal... values) {
        if (values != null && values.length > 0) {
            return Arrays.stream(values).anyMatch(MathUtil::notEqualsZero);
        }
        return false;
    }


    /**
     * Integer累加
     *
     * @param values
     * @return
     */
    public static Integer add(Integer... values) {
        Integer result = 0;
        if (values != null && values.length > 0) {
            for (Integer value : values) {
                result += ObjectUtils.defaultIfNull(value, 0);
            }
        }
        return result;
    }

    /**
     * Integer累加
     *
     * @param source 原值
     * @return
     */
    public static Integer subtract(Integer source, Integer target) {
        return ObjectUtils.defaultIfNull(source, 0) - ObjectUtils.defaultIfNull(target, 0);
    }
}
