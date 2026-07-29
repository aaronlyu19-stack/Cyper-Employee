package cn.caijiajia.feecalculator.common.util.coupon;

import cn.caijiajia.productconfig.common.constant.RateType;
import com.google.common.collect.Iterables;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Name: RateUtils<br>
 * Date: 2018/9/3<br>
 * Time: 下午4:29<br>
 *
 * @author yaocheng
 */
@UtilityClass
public class RateUtils {


    public static BigDecimal getRate(Map<RateType, BigDecimal> rateMap) {
        Map.Entry<RateType, BigDecimal> entry = getEntry(rateMap);
        return RateType.MonthRate.convert(entry.getValue(), entry.getKey());
    }

    public static BigDecimal getYearRate(Map<RateType, BigDecimal> rateMap) {
        Map.Entry<RateType, BigDecimal> entry = getEntry(rateMap);
        return RateType.YearRate.convert(entry.getValue(), entry.getKey());
    }

    private static Map.Entry<RateType, BigDecimal> getEntry(Map<RateType, BigDecimal> map) {
        Map.Entry<RateType, BigDecimal> entry = Iterables.getFirst(map.entrySet(), null);
        if (entry == null) {
            throw new RuntimeException("the input rate is not correct");
        }
        if (entry.getKey() == RateType.YearRate) {
            checkYearRate(entry.getValue());
        }
        return entry;
    }

    public static boolean isGreaterThanOne(BigDecimal number) {
        return number != null && number.compareTo(BigDecimal.ONE) > 0;
    }

    public static BigDecimal getDayRate(Map<RateType, BigDecimal> rateMap) {
        Map.Entry<RateType, BigDecimal> entry = getEntry(rateMap);
        return RateType.DayRate.convert(entry.getValue(), entry.getKey());

    }

    private static void checkYearRate(BigDecimal yearRate) {
        if (isGreaterThanOne(yearRate)) {
            throw new RuntimeException("错误的年化费率" + yearRate + ";请看下是不是年化利率忘记除以100了");
        }

    }

}
