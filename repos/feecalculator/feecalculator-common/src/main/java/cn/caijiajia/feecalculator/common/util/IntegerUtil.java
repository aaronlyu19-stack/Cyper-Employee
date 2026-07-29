package cn.caijiajia.feecalculator.common.util;

import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * @Desc: Integer 封装工具类
 * @Author:Lu Jie
 * @Date: 2019-04-11 10:05:44
 **/
public class IntegerUtil {


    /**
     * 获取一个Integer对象的取值，过滤null,默认为0
     */
    @Deprecated
    public static Integer valueof(Integer val) {
        return val == null ? 0 : val;
    }

    /**
     * Integer加法计算，支持多个加数连续相加
     * @see #plusAll
     */
    public static Integer add(Integer... vars) {
        return Arrays.stream(vars).mapToInt(IntegerUtil::nullToZeroInt).sum();
    }

    /**
     * 计算两数差值
     *
     * @param before    减数
     * @param after     被减数
     * @return          after - before
     */
    public static int subtract(Integer before,Integer after){
        return nullToZeroInt(after) - nullToZeroInt(before);
    }

    /**
     * 减法计算，支持多个减数连续相减，负数取0
     * @param init      被减数
     * @param integers  减数
     * @return          连续相减结果
     */
    public static int subtractAll(Integer init, Integer... integers){
        int result = nullToZeroInt(init);
        if (integers == null) {
            return result;
        }
        for (Integer i : integers) {
            result -= nullToZeroInt(i);
        }
        return result;
    }

    public static int nullToZeroInt(Integer i) {
        return i != null ? i : 0;
    }


    /**
     * 求和
     * @param before
     * @param after
     * @return before + after
     */
    public static int plus(Integer before,Integer after){
        return nullToZeroInt(after) + nullToZeroInt(before);
    }
    public static int plusAll(Integer before, Integer... integers) {
        int result = nullToZeroInt(before);
        if (integers == null) {
            return result;
        }
        for (Integer i : integers) {
            result += nullToZeroInt(i);
        }
        return result;
    }

    public static int min(Integer a, Integer b) {
        return Integer.min(ObjectUtils.defaultIfNull(a, 0), ObjectUtils.defaultIfNull(b, 0));
    }

    public static BigDecimal divide100(Integer val){
        return BigDecimal.valueOf(val).divide(new BigDecimal("100")).setScale(2);
    }

    /**
     *
     * @param v1 除数
     * @param v2 被除数
     * @return v1 / v2
     */
    public static BigDecimal divide(Integer v1,Integer v2){
        if (v1 == null || v1 == 0 || v2 == null || v2 == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(v1).divide(new BigDecimal(v2),FunctionTools.DEFAULT_BIGDECIMAL_SCALE,
                FunctionTools.DEFAULT_BIGDECIMAL_ROUNDINGMODE);
    }

    /**
     * 比较函数，null值先转为0再比较
     * @param x
     * @param y
     * @return  x > y :1,x = y :0,x < y :-1
     */
    public static int compare(Integer x, Integer y) {
        return Integer.compare(nullToZeroInt(x), nullToZeroInt(y));
    }
}
