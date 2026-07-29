package cn.caijiajia.repayengine.util;

import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;

import java.math.BigDecimal;

/**
 * @author liMingLiang
 * @date 2020/5/8
 */
public class NumberUtils {

    private NumberUtils() {
    }

    public static int intValue(Number value) {
        if (value == null) {
            return 0;
        }
        return value.intValue();
    }

    public static long longValue(Number value) {
        if (value == null) {
            return 0;
        }
        return value.longValue();
    }

    public static BigDecimal divide100(BigDecimal input){
        if(input == null){
            return null;
        }
        return new BigDecimalBuilder(input).divide(100).valueof();
    }
    public static BigDecimal multiply100(BigDecimal input){
        if(input == null){
            return null;
        }
        return new BigDecimalBuilder(input).multiply(100).valueof();
    }
}
