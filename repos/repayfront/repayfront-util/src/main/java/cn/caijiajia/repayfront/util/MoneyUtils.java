package cn.caijiajia.repayfront.util;

import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author limingliang
 */
public class MoneyUtils {

    private MoneyUtils() {
    }

    public static BigDecimal fen2YuanBigDecimal(Integer fen) {
        if (fen == null) {
            return null;
        }
        return NumberUtils.createBigDecimal(fen.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .divide(new BigDecimal(100), RoundingMode.HALF_UP);
    }

    public static BigDecimal fen2YuanBigDecimal(Long fen) {
        if (fen == null) {
            return null;
        }
        return NumberUtils.createBigDecimal(fen.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .divide(new BigDecimal(100), RoundingMode.HALF_UP);
    }
}
