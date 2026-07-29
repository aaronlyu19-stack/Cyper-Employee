package cn.caijiajia.lendengine.lendapply.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author limingliang
 */
public class FeeRateAdaptorUtils {

    private FeeRateAdaptorUtils() {
    }

    public static BigDecimal convertBigDecimal(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return new BigDecimal(value);
    }

    public static String convertBigDecimalStr(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    public static String calcFeeRate(String annualFeeRate) {
        BigDecimal value = FeeRateAdaptorUtils.convertBigDecimal(annualFeeRate);
        if (value == null) {
            return null;
        }
        return value.divide(new BigDecimal(12), 6, RoundingMode.HALF_UP).toString();
    }

    public static BigDecimal calcFeeRateBigDecimal(String annualFeeRate) {
        BigDecimal value = FeeRateAdaptorUtils.convertBigDecimal(annualFeeRate);
        if (value == null) {
            return null;
        }
        return value.divide(new BigDecimal(12), 6, RoundingMode.HALF_UP);
    }
}
