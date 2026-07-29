package cn.caijiajia.feecalculator.common.util.coupon;

import cn.caijiajia.productconfig.common.constant.RateType;
import com.google.common.collect.ImmutableMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Map;

public class RateUtilsTest {

    @Test
    public void getRate(){
        Map<RateType, BigDecimal> rateMap = ImmutableMap.of(RateType.YearRate,BigDecimal.valueOf(0.3599));
        System.out.println(RateUtils.getRate(rateMap));
    }
    @Test
    public void getYearRate(){
//        Map<RateType, BigDecimal> rateMap = ImmutableMap.of(RateType.YearRate,BigDecimal.valueOf(0.3599));
        Map<RateType, BigDecimal> rateMap = ImmutableMap.of(RateType.MonthRate,BigDecimal.valueOf(0.029991667));
        System.out.println(RateUtils.getYearRate(rateMap));
    }

}