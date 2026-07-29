package cn.sunline.cls.own.batch.utils;

import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;

/**
 * @program: cls-parent
 * @description: 数值公用处理方法
 * @author: moruihai
 * @create: 2021-10-19 19:25
 **/
public class DecimalUtil {

    public static BigDecimal decimalDefaultWithZero(BigDecimal val){
        return ObjectUtils.defaultIfNull(val, BigDecimal.ZERO);
    }

    public static int compareDefaultWithZero(BigDecimal before, BigDecimal after){
        return decimalDefaultWithZero(before).compareTo(decimalDefaultWithZero(after));
    }

}
