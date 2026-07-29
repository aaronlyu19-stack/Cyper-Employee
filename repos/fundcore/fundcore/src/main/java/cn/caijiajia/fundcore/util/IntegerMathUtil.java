package cn.caijiajia.fundcore.util;

import java.util.Optional;

public class IntegerMathUtil {

    public static int add(Integer ... val) {
        int result = 0;
        for(Integer integer: val) {
            if(integer == null){
                continue;
            }
            result += integer;
        }

        return result;
    }

    /**
     * 两数相减
     * @param minuend 被减数
     * @param subtrahend 减数
     * @return
     */
    public static int minus(Integer minuend,Integer subtrahend) {
        return Optional.ofNullable(minuend).orElse(0) - Optional.ofNullable(subtrahend).orElse(0);
    }

    /**
     * 一个被减数  减去一组减数
     * @param minuend 被减数
     * @param subtrahend 减数数组
     * @return
     */
    public static int minus(Integer minuend,Integer ... subtrahend) {
        Integer tmpMinuend = Optional.ofNullable(minuend).orElse(0);
        for (Integer sub : subtrahend) {
            tmpMinuend -= tmpMinuend - Optional.ofNullable(sub).orElse(0);

        }
        return tmpMinuend.intValue();
    }
}
