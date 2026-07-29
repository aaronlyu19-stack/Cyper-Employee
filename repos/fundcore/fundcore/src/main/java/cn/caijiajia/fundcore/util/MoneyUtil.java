package cn.caijiajia.fundcore.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * 金额转换工具类
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 17:11
 * @Version 1.0
 **/
public abstract class MoneyUtil {
    private static final BigDecimal DEC_HUNDRED = new BigDecimal(100);

    public static BigDecimal fen2Yuan(Integer fen) {
        if (fen == null || 0 == fen) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(fen).divide(DEC_HUNDRED, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal fen2Yuan(BigDecimal fen) {
        if (fen == null || BigDecimal.ZERO.equals(fen)) {
            return BigDecimal.ZERO;
        }
        return fen.divide(DEC_HUNDRED, 2, RoundingMode.HALF_UP);
    }


    public static String fen2YuanString(Integer fen) {
        return fen2Yuan(fen).toString();
    }

    public static Integer yuan2Fen(BigDecimal yuan) {
        if (yuan == null) {
            return 0;
        }
        return yuan2FenDecimal(yuan).intValue();
    }

    public static BigDecimal yuan2FenDecimal(BigDecimal yuan) {
        if (yuan == null) {
            return BigDecimal.ZERO;
        }
        return yuan.multiply(DEC_HUNDRED);
    }

    public static BigDecimal yuan2FenDecimal(String yuan) {
        if (StringUtils.isEmpty(yuan)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(yuan).multiply(DEC_HUNDRED);
    }

    public static Integer yuan2Fen(String yuan) {
        if (StringUtils.isEmpty(yuan)) {
            return 0;
        }
        return new BigDecimal(yuan).multiply(DEC_HUNDRED).intValue();
    }

    public static String yuan2FenString(BigDecimal yuan) {
        return String.valueOf(yuan2Fen(yuan));
    }

    public static BigDecimal fen2YuanDecimal(String yuan) {
        if (StringUtils.isEmpty(yuan)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(yuan).divide(DEC_HUNDRED, 2, RoundingMode.HALF_UP);
    }

    /**
     * 默认值0
     *
     * @param val
     * @return
     */
    public static Integer defaultInt(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

    public static Integer fen2YuanDecimal(BigDecimal... money) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal bigDecimal : money) {
            sum  = sum.add(bigDecimal);
        }
        return sum.intValue();
    }
}
