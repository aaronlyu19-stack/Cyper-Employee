package cn.caijiajia.payment.util;



import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * 数字处理的工具类
 * 提供数字验证、转换等功能
 */
public class NumberUtil {

    /**
     * 验证Integer类型的数字不为空且大于0
     *
     * @param value 要验证的Integer值
     * @return 验证结果，数字不为空且大于0返回true，否则返回false
     */
    public static boolean isNotNullAndPositive(Integer value) {
        return value != null && value > 0;
    }

    /**
     * 分转元，且转换为千分位
     * 例如："123456789
     * 返回："1,234,567.89"
     * @param number 要转换的数字
     * @return 转换后的字符串
     */
    public static String convertToThousandth(Long number) {
        if (number == null) {
            return "0.00";
        }
        // 使用BigDecimal避免精度损失：先转为BigDecimal，再除以100
        BigDecimal yuan = BigDecimal.valueOf(number)
                .divide(BigDecimal.valueOf(100));
        // 格式化：千分位 + 两位小数
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return df.format(yuan);

    }

}