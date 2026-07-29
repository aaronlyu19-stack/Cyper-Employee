package cn.caijiajia.channelcoreapi.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * <pre>
 * 数字相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/9/16
 */
public class NumberUtil {

    /**
     * 默认除法精度（保留小数点后2位）
     */
    public static final int DEFAULT_SCALE = 2;

    /**
     * 默认舍入模式（四舍五入）
     */
    public static final RoundingMode DEFAULT_ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * 两个BigDecimal相乘（使用默认精度和舍入模式）
     *
     * @param a 乘数1
     * @param b 乘数2
     * @return 乘积结果
     */
    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return multiply(a, b, DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    /**
     * 两个BigDecimal相乘（自定义精度，使用默认舍入模式）
     *
     * @param a     乘数1
     * @param b     乘数2
     * @param scale 保留的小数位数
     * @return 乘积结果
     */
    public static BigDecimal multiply(BigDecimal a, BigDecimal b, int scale) {
        return multiply(a, b, scale, DEFAULT_ROUNDING_MODE);
    }

    /**
     * 两个BigDecimal相乘（完全自定义参数）
     *
     * @param a            乘数1
     * @param b            乘数2
     * @param scale        保留的小数位数
     * @param roundingMode 舍入模式
     * @return 乘积结果
     * @throws IllegalArgumentException 当精度为负数或舍入模式为空时抛出
     */
    public static BigDecimal multiply(BigDecimal a, BigDecimal b, int scale, RoundingMode roundingMode) {
        // 处理空值（将null视为0）
        BigDecimal num1 = a != null ? a : BigDecimal.ZERO;
        BigDecimal num2 = b != null ? b : BigDecimal.ZERO;

        // 参数校验
        validateParameters(scale, roundingMode);

        // 执行乘法并设置精度
        return num1.multiply(num2).setScale(scale, roundingMode);
    }

    /**
     * 多个BigDecimal相乘（使用默认精度和舍入模式）
     *
     * @param numbers 多个乘数（可变参数）
     * @return 乘积结果
     */
    public static BigDecimal multiplyAll(BigDecimal... numbers) {
        return multiplyAll(DEFAULT_SCALE, DEFAULT_ROUNDING_MODE, numbers);
    }

    /**
     * 多个BigDecimal相乘（自定义精度和舍入模式）
     *
     * @param scale        保留的小数位数
     * @param roundingMode 舍入模式
     * @param numbers      多个乘数（可变参数）
     * @return 乘积结果
     */
    public static BigDecimal multiplyAll(int scale, RoundingMode roundingMode, BigDecimal... numbers) {
        // 校验输入数组
        if (numbers == null || numbers.length == 0) {
            throw new IllegalArgumentException("乘数数组不能为null或空");
        }

        // 校验精度和舍入模式
        validateParameters(scale, roundingMode);

        // 初始值为1（乘法的单位元）
        BigDecimal result = BigDecimal.ONE;

        for (BigDecimal num : numbers) {
            // 空值视为0，任何数乘以0都为0
            if (num == null) {
                return BigDecimal.ZERO.setScale(scale, roundingMode);
            }
            result = result.multiply(num);
        }

        // 设置最终精度
        return result.setScale(scale, roundingMode);
    }

    /**
     * 安全乘法（处理null值为0，使用默认参数）
     * 等价于multiply()方法，强调空值安全处理
     * @param a 乘数
     * @param b 被乘数
     * @return 乘积结果
     */
    public static BigDecimal safeMultiply(BigDecimal a, BigDecimal b) {
        return multiply(a, b);
    }

    /**
     * 参数校验
     * @param scale 保留的小数位数
     * @param roundingMode 舍入模式
     */
    private static void validateParameters(int scale, RoundingMode roundingMode) {
        if (scale < 0) {
            throw new IllegalArgumentException("精度不能为负数: " + scale);
        }
        if (roundingMode == null) {
            throw new IllegalArgumentException("舍入模式不能为null");
        }
    }


    /**
     * 执行BigDecimal除法运算（使用默认精度和舍入模式）
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @return 除法结果
     * @throws ArithmeticException 当除数为0时抛出
     */
    public static BigDecimal divide(BigDecimal dividend, BigDecimal divisor) {
        return divide(dividend, divisor, DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
    }

    /**
     * 执行BigDecimal除法运算（自定义精度，使用默认舍入模式）
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @param scale    保留的小数位数
     * @return 除法结果
     * @throws ArithmeticException 当除数为0时抛出
     */
    public static BigDecimal divide(BigDecimal dividend, BigDecimal divisor, int scale) {
        return divide(dividend, divisor, scale, DEFAULT_ROUNDING_MODE);
    }

    /**
     * 执行BigDecimal除法运算（完全自定义参数）
     *
     * @param dividend      被除数
     * @param divisor       除数
     * @param scale         保留的小数位数
     * @param roundingMode  舍入模式
     * @return 除法结果
     * @throws ArithmeticException 当除数为0时抛出
     * @throws IllegalArgumentException 当精度为负数或舍入模式为空时抛出
     */
    public static BigDecimal divide(BigDecimal dividend, BigDecimal divisor, int scale, RoundingMode roundingMode) {
        // 参数校验
        validateParameters(dividend, divisor, scale, roundingMode);

        // 执行除法运算
        return dividend.divide(divisor, scale, roundingMode);
    }

    /**
     * 安全除法（当除数为0时返回0，避免抛出异常）
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @return 除法结果（除数为0时返回0）
     */
    public static BigDecimal safeDivide(BigDecimal dividend, BigDecimal divisor) {
        return safeDivide(dividend, divisor, DEFAULT_SCALE, DEFAULT_ROUNDING_MODE, BigDecimal.ZERO);
    }

    /**
     * 安全除法（当除数为0时返回指定默认值）
     *
     * @param dividend      被除数
     * @param divisor       除数
     * @param scale         保留的小数位数
     * @param roundingMode  舍入模式
     * @param defaultValue  除数为0时的返回值
     * @return 除法结果（除数为0时返回默认值）
     */
    public static BigDecimal safeDivide(BigDecimal dividend, BigDecimal divisor, int scale,
                                        RoundingMode roundingMode, BigDecimal defaultValue) {
        try {
            // 先校验参数（除了除数为0的情况）
            validateParametersExceptDivisor(dividend, scale, roundingMode);

            // 检查除数是否为0
            if (isZero(divisor)) {
                return val(defaultValue);
            }
            return dividend.divide(divisor, scale, roundingMode);
        } catch (Exception e) {
            // 发生其他异常时返回默认值
            return val(defaultValue);
        }
    }

    /**
     * 检查BigDecimal是否为0
     *
     * @param number 待检查的数字
     * @return 若为0则返回true，否则返回false
     */
    public static boolean isZero(BigDecimal number) {
        return number != null && BigDecimal.ZERO.compareTo(number) == 0;
    }

    /**
     * 完整参数校验
     */
    private static void validateParameters(BigDecimal dividend, BigDecimal divisor, int scale, RoundingMode roundingMode) {
        // 校验被除数和除数是否为null
        if (dividend == null || divisor == null) {
            throw new IllegalArgumentException("被除数和除数不能为null");
        }
        // 校验除数是否为0
        if (isZero(divisor)) {
            throw new ArithmeticException("除数不能为0");
        }
        // 校验精度是否合法
        if (scale < 0) {
            throw new IllegalArgumentException("精度不能为负数: " + scale);
        }
        // 校验舍入模式是否为null
        if (roundingMode == null) {
            throw new IllegalArgumentException("舍入模式不能为null");
        }
    }

    /**
     * 除了除数之外的参数校验（用于安全除法）
     */
    private static void validateParametersExceptDivisor(BigDecimal dividend, int scale, RoundingMode roundingMode) {
        if (dividend == null) {
            throw new IllegalArgumentException("被除数不能为null");
        }
        if (scale < 0) {
            throw new IllegalArgumentException("精度不能为负数: " + scale);
        }
        if (roundingMode == null) {
            throw new IllegalArgumentException("舍入模式不能为null");
        }
    }

    /**
     * 创建BigDecimal对象
     *
     * @param value 待创建的数值字符串
     * @return BigDecimal对象
     */
    public static BigDecimal val(String value) {
        return StringUtils.isNotBlank(value) ? new BigDecimal(value) : BigDecimal.ZERO;
    }

    /**
     * 创建BigDecimal对象
     *
     * @param value 待创建的数值对象
     * @return BigDecimal对象
     */
    public static BigDecimal val(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * 获取两个BigDecimal中的最小值
     *
     * @param a 待比较的数值1
     * @param b 待比较的数值2
     * @return 最小的数值
     */
    public static BigDecimal min(BigDecimal a, BigDecimal b) {
        return val(a).compareTo(val(b)) < 0 ? val(a) : val(b);
    }
}
