package cn.caijiajia.loancore.function.util;

import lombok.experimental.UtilityClass;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Objects;

@UtilityClass
public class DigitalUtils {

    public static int nullIsZero(Integer val) {
        return Objects.isNull(val) ? 0 : val;
    }

    public static BigDecimal nullIsZero(BigDecimal val) {
        return Objects.isNull(val) ? BigDecimal.ZERO : val;
    }

    public static long nullIsZero(Long val) {
        return Objects.isNull(val) ? 0 : val;
    }

    public static int plus(Integer ... eles) {
        return Arrays.stream(eles).mapToInt(DigitalUtils::nullIsZero).sum();
    }

    public static long plus(Long ... eles) {
        return Arrays.stream(eles).mapToLong(DigitalUtils::nullIsZero).sum();
    }

    public static BigDecimal plus(BigDecimal ... eles) {
        return Arrays.stream(eles).reduce((a,b)->DigitalUtils.nullIsZero(a).add(nullIsZero(b))).get();
    }


    public static int minusThenABS(Integer v1, Integer v2) {
        return Math.abs(Math.subtractExact(nullIsZero(v1), nullIsZero(v2)));
    }

    public static int minus(Integer v1, Integer ... eles) {
        int sum = Arrays.stream(eles).mapToInt(DigitalUtils::nullIsZero).sum();
        return Math.subtractExact(nullIsZero(v1), nullIsZero(sum));
    }

    public static int abs(Integer val) {
        return Math.abs(nullIsZero(val));
    }

    public static Object plusObj(Object o1, Object o2) {
        Field[] declaredFields = o1.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            String type = field.getType().toString();//得到此属性的类型
            if (type.endsWith("Integer")|| type.endsWith("int")) {
                Arrays.stream(o2.getClass().getDeclaredFields())
                        .forEach(field1 -> {
                            try {
                                field1.setAccessible(true);
                                if(Objects.equals(field1.getName(), field.getName())
                                        && Objects.equals(field1.getType(), field.getType())) {
                                    field.set(o1, plus((Integer) field1.get(o1), (Integer)field.get(o2)));
                                }
                            } catch (IllegalAccessException e) {
                                e.printStackTrace();
                            }
                        });
            }
        }
        return o1;
    }
    public static long opposite(long val) {
        return 0 - val;
    }

    public static int opposite(int val) {
        return 0 - val;
    }

    public static boolean checkNullOrZero(Integer val) {
        return Objects.isNull(val) || val.equals(0);
    }

    public static BigDecimal halfDivide(BigDecimal v) {
        return v.divide(BigDecimal.valueOf(2), RoundingMode.UP);
    }

    public static int multiply(Integer amount, BigDecimal guaranteeRate) {
        return (int) Math.round(guaranteeRate.multiply(BigDecimal.valueOf(nullIsZero(amount))).doubleValue());
    }

    public static boolean same(BigDecimal v,BigDecimal v1){
        int i = nullIsZero(v).compareTo(nullIsZero(v1));
        if( i==0){
            return true;
        }else{
            return false;
        }
    }

}
