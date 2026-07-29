package cn.caijiajia.accountingoperation.util;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @author yuyizhao
 */
public class AmountUtil {

    public static int null2Zero(Integer value) {
        return value == null ? 0 : value;
    }
    public static int bigDecimal2Int(BigDecimal value) {
        return Optional.ofNullable(value)
                .orElse(BigDecimal.ZERO).intValue();
    }
    public static int null2ZeroAdd(Integer left, Integer right) {
        return null2Zero(left) + null2Zero(right);
    }

    public static int null2ZeroSub(Integer left, Integer right) {
        return null2Zero(left) - null2Zero(right);
    }
}
