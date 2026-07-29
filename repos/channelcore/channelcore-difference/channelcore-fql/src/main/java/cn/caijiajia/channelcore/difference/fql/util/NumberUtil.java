package cn.caijiajia.channelcore.difference.fql.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Optional;

/**
 * @description: 数值工具
 * @author: xiajiyun
 * @createDate: 2023-03-30 2:05 下午
 */
public class NumberUtil {

    /**
     * 保留2位小数
     *
     * @return
     */
    public static String numberToStr(Integer num) {
        Integer creditQuota = Optional.ofNullable(num).orElse(0);
        BigDecimal bigDecimal = BigDecimal.valueOf(creditQuota);
        BigDecimal divide = bigDecimal.divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_DOWN);
        DecimalFormat df = new DecimalFormat("#0.00");
        return df.format(divide);
    }

    public static String numberToStr(BigDecimal num) {
        BigDecimal bigDecimal1 = Optional.ofNullable(num).orElse(BigDecimal.ZERO);
        return numberToStr(bigDecimal1.intValue());
    }


}
