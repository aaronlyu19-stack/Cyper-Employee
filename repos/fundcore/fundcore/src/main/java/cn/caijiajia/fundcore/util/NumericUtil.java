package cn.caijiajia.fundcore.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

public class NumericUtil {

    public static Integer parseInt(String str) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        try {
            return Integer.valueOf(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseDecimal2Int(String str) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        try {
            return new BigDecimal(str).intValue();
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
