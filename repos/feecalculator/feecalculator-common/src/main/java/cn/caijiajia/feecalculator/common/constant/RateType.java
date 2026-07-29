package cn.caijiajia.feecalculator.common.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Write something like {@link java.util.concurrent.TimeUnit}
 * Created by wangzhiwei on 17/9/7.
 */
@RequiredArgsConstructor
@Getter
@Deprecated
public enum RateType {

    DayRate("日利率") {
        @Override
        public BigDecimal toDayRate(BigDecimal i) {
            return i;
        }

        @Override
        public BigDecimal toMonthRate(BigDecimal i) {
            return i.multiply(Constants.BIG_DECIMAL_30);
        }

        @Override
        public BigDecimal toYearRate(BigDecimal i) {
            return i.multiply(Constants.BIG_DECIMAL_360);
        }

        @Override
        public BigDecimal convert(BigDecimal i, RateType rateType) {
            return rateType.toDayRate(i);
        }
    },
    MonthRate("月利率") {
        @Override
        public BigDecimal toDayRate(BigDecimal i) {
            return Constants.divideWithRoundHalfUp(i, Constants.BIG_DECIMAL_30);
        }

        @Override
        public BigDecimal toMonthRate(BigDecimal i) {
            return i;
        }

        @Override
        public BigDecimal toYearRate(BigDecimal i) {
            return i.multiply(Constants.BIG_DECIMAL_12);
        }

        @Override
        public BigDecimal convert(BigDecimal i, RateType rateType) {
            return rateType.toMonthRate(i);
        }
    },
    YearRate("年利率") {
        @Override
        public BigDecimal toDayRate(BigDecimal i) {
            return Constants.divideWithRoundHalfUp(i, Constants.BIG_DECIMAL_360);
        }

        @Override
        public BigDecimal toMonthRate(BigDecimal i) {
            return Constants.divideWithRoundHalfUp(i, Constants.BIG_DECIMAL_12);
        }

        @Override
        public BigDecimal toYearRate(BigDecimal i) {
            return i;
        }

        @Override
        public BigDecimal convert(BigDecimal i, RateType rateType) {
            return rateType.toYearRate(i);
        }
    };
    private final String typeName;

    public abstract BigDecimal toDayRate(BigDecimal i);

    public abstract BigDecimal toMonthRate(BigDecimal i);

    public abstract BigDecimal toYearRate(BigDecimal i);

    /**
     * convert value <b>i</b> of <b>rateType</b> to `this` rate type
     *
     * @see java.util.concurrent.TimeUnit#convert
     */
    public abstract BigDecimal convert(BigDecimal i, RateType rateType);

    @UtilityClass
    public static class Constants {
        public static final BigDecimal BIG_DECIMAL_12 = BigDecimal.valueOf(12);
        public static final BigDecimal BIG_DECIMAL_30 = BigDecimal.valueOf(30);
        public static final BigDecimal BIG_DECIMAL_360 = BIG_DECIMAL_12.multiply(BIG_DECIMAL_30);

        public static BigDecimal divideWithRoundHalfUp(BigDecimal dividend, BigDecimal divisor) {
            return dividend.divide(divisor, 8, RoundingMode.HALF_UP);
        }
    }
}

