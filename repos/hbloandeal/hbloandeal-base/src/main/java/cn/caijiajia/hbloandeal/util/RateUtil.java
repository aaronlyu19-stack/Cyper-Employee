package cn.caijiajia.hbloandeal.util;

import java.math.BigDecimal;

/**
 * @ClassName RateUtil
 * @Author wangzhenbin
 * @Date 2019/3/18 5:48 PM
 * @Version 1.0
 **/
public class RateUtil {

    /**
     * @Description: 日利率 万分之 X.X
     * @Param: [rate]
     * @return: java.lang.String
     * @Author: chenxinxin
     * @Date: 2018/4/29
     */
    public static String formatDailyRate(BigDecimal rate) {
        if (null == rate && rate.compareTo(BigDecimal.ZERO) == 0) {
            return "0.00";
        }
        String rateStr = rate.multiply(new BigDecimal(10000))
                .setScale(2, BigDecimal.ROUND_HALF_UP)
                .toPlainString();
        return formatRateStr(rateStr);
    }

    /**
     * @Description: 月利率 百分之 X.X
     * @Param: [rate]
     * @return: java.lang.String
     * @Author: chenxinxin
     * @Date: 2018/4/29
     */
    public static String formatMonthRate(BigDecimal rate) {
        if (null == rate && rate.compareTo(BigDecimal.ZERO) == 0) {
            return "0.000";
        }
        rate = rate.setScale(6, BigDecimal.ROUND_HALF_UP);
        String rateStr = rate.multiply(new BigDecimal(100)).toString();
        return formatRateStr(rateStr);
    }

    public static String formatRateStr(String rateStr) {
        String[] rateStrList = rateStr.split("\\.");
        if (rateStrList.length == 2) {
            String decimalFraction = rateStrList[1];
            if (decimalFraction.length() > 3) {
                int index = 3;
                for (int i = decimalFraction.length() - 1; i > 2; --i) {
                    if (!"0".equals(String.valueOf(decimalFraction.charAt(i)))) {
                        index = i + 1;
                        break;
                    }
                }
                decimalFraction = decimalFraction.substring(0, index);
            }
            rateStr = rateStrList[0] + "." + decimalFraction;
        }
        return rateStr;
    }
}
