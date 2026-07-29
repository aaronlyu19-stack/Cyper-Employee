package cn.caijiajia.fundcore.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author 胡彪
 * @date 2020-03-27
 */
public class AmountUtil {

    public static Integer yuanToFen(String yuan) {
        return new BigDecimal(yuan).multiply(new BigDecimal(100)).setScale(0, BigDecimal.ROUND_HALF_EVEN).intValue();
    }

    public static BigDecimal fenToYuan(String fen) {
        if (fen == null) {
            fen = "0";
        }

        return fenToYuan(Integer.parseInt(fen));
    }

    public static BigDecimal fenToYuan(Integer fen) {
        if (fen == null) {
            fen = 0;
        }

        return new BigDecimal(fen).divide(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
    }
}
