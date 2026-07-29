package cn.caijiajia.payment.util;

import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * @author limingliang
 */
public class MoneyUtil {

    private MoneyUtil() {
    }

    public static BigDecimal fenInteger2YuanBigDecimal(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100));
    }

    public static BigDecimal fenLong2YuanBigDecimal(Long fen) {
        if (fen == null) {
            return null;
        }
        return NumberUtils.createBigDecimal(fen.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .divide(new BigDecimal(100), RoundingMode.HALF_UP);
    }

    /**
     * 将分（Long类型）转换为元（String类型，带千分符）
     *
     * @param fen 分
     * @return 元字符串，格式如：1,234.56
     */
    public static String fenLong2YuanWithComma(Long fen) {
        if (fen == null) {
            return null;
        }
        BigDecimal yuan = fenLong2YuanBigDecimal(fen);
        return new DecimalFormat("#,##0.00").format(yuan);
    }

}
