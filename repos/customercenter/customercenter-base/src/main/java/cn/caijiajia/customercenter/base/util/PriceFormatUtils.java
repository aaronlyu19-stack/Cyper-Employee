package cn.caijiajia.customercenter.base.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * 功能描述：金额转换工具
 *
 * @author 刘豪
 * @date 2024/5/24 15:47
 */
public class PriceFormatUtils {

    private static final String DECIMAL_FORMAT = "0.00";
    public static final String DECIMAL_FORMAT_V2 = ",##0.00";
    private static final BigDecimal PENNY_DIVIDE_UNIT = new BigDecimal("100");

    /**
     * 分 转换为 元
     *
     * @param value   金额
     * @param isPenny 是否为分
     * @return 金额(String)
     */
    public static String getStringFormatValue(Object value, boolean isPenny) {
        return getStringFormatValue(value, isPenny, DECIMAL_FORMAT);
    }

    /**
     * 分 转换为 元
     *
     * @param value   金额
     * @param isPenny 是否为分
     * @param pattern 格式
     * @return 金额(String)
     */
    public static String getStringFormatValue(Object value, boolean isPenny, String pattern) {
        if (value == null) {
            return null;
        }

        BigDecimal decimalValue = new BigDecimal(String.valueOf(value));
        if (isPenny) {
            decimalValue = decimalValue.divide(PENNY_DIVIDE_UNIT);
        }

        DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
        decimalFormat.applyPattern(pattern);

        return decimalFormat.format(decimalValue);
    }

    /**
     * 元 转换为 分
     *
     * @param value   金额
     * @param isPenny 是否为分
     * @return 金额(Integer)
     */
    public static Integer getIntegerFormatValue(Object value, boolean isPenny) {
        Integer formatValue = null;
        if (value != null) {
            String amount = StringUtils.trim(String.valueOf(value));
            BigDecimal decimalValue = new BigDecimal(amount);

            if (!isPenny) {
                decimalValue = decimalValue.multiply(PENNY_DIVIDE_UNIT);
            }
            formatValue = decimalValue.intValue();
        }

        return formatValue;
    }

    /**
     * 加法
     *
     * @param source 原数据
     * @param target 目标数据
     * @return 新数据
     */
    public static Integer add(Integer source, Integer target) {
        if (source == null && target == null) {
            return null;
        }

        if (source != null && target == null) {
            return source;
        }

        if (source == null) {
            return target;
        }

        source += target;
        return source;
    }
}
