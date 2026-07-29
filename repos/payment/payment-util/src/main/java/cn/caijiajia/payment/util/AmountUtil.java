package cn.caijiajia.payment.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 金额操作工具类
 *
 * @date 2021-09-22 16:06
 */
public class AmountUtil {

    /**
     * 分转元
     *
     * @param fenAmt
     * @return
     */
    public static BigDecimal fenStr2Yuan(String fenAmt) {

        BigDecimal fenBigDecimal = new BigDecimal(fenAmt);
        BigDecimal yuanAmt = fenBigDecimal.divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        return yuanAmt;
    }

    /**
     * 元转成分类型
     * "10.00" 转成 1000分
     * "10" 转成 1000分
     */
    public static Long yuanStr2FenLong(String yuan) {
        if (yuan == null) {
            return null;
        }
        if (yuan.contains(".")) {
            BigDecimal dy = new BigDecimal(yuan);
            return dy.multiply(new BigDecimal(100)).longValue();
        }
        return Long.parseLong(yuan) * 100;
    }

}
