package cn.sunline.cls.own.batch.utils;

import org.apache.commons.lang3.ObjectUtils;

/**
 * @program: cls-parent
 * @description: 数值公用处理方法
 * @author: moruihai
 * @create: 2021-10-19 19:25
 **/
public class IntegerUtil {

    public static Integer integerDefaultWithZero(Integer val){
        return ObjectUtils.defaultIfNull(val, 0);
    }

}
