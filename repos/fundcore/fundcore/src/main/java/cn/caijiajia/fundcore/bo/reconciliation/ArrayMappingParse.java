package cn.caijiajia.fundcore.bo.reconciliation;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;

/**
 * Created by zhanghao on 2019/8/1.
 */
@Slf4j
public class ArrayMappingParse {

    public static <T> T arrayMappingBean(String[] array, Class<T> clazz) {
        try {
            T t = clazz.newInstance();
            Field[] fields = t.getClass().getDeclaredFields();
            for (int i = 0; i < fields.length; i++) {
                Field field = fields[i];
                ArrayMappingBean annotation = field.getAnnotation(ArrayMappingBean.class);
                int index = annotation.index();
                // 如果默认值不是空，取默认值，否则取
                String value = annotation.value();
                if (StringUtils.isBlank(value) && index < array.length) {
                    value = array[index];
                }
                if (StringUtils.isBlank(value) && i < array.length && index >= array.length) {
                    value = array[i];
                }
                field.setAccessible(true);
                field.set(t, value);
            }
            return t;
        } catch (Exception e) {
            log.warn("创建对象失败，name = {}", clazz.getSimpleName(),e);
           return null;
        }
    }
    public static <T> T arrayMappingBeanV2(String[] array, Class<T> clazz) {
        try {
            T t = clazz.newInstance();
            Field[] fields = t.getClass().getDeclaredFields();
//            log.info("数组下标异常，跳出解析1{},{}", array.length,fields.length);
//            log.info("数组下标异常，跳出解析{},{}", JSONObject.toJSONString(array),JSONObject.toJSONString(fields));
            for (int i = 0; i < fields.length; i++) {
                Field field = fields[i];
                if (field.isSynthetic()) {
                    continue;
                }
                String value = "";
                if (clazz.isAnnotationPresent(ArrayMappingBean.class)) {
                    if(array.length-1<i){
                        log.info("数组下标异常，跳出解析{},{}", JSONObject.toJSONString(array),JSONObject.toJSONString(fields));
                        break;//防止下标溢出
                    }
                    value = array[i];
                }
                if (field.isAnnotationPresent(ArrayMappingBean.class)) {
                    ArrayMappingBean annotation = field.getAnnotation(ArrayMappingBean.class);
                    int index = annotation.index();
                    // 如果默认值不是空，取默认值，否则取
                    value = annotation.value();
                    if (StringUtils.isBlank(value) && index < array.length) {
                        value = array[index];
                    }
                    if (StringUtils.isBlank(value) && i < array.length && index >= array.length) {
                        value = array[i];
                    }
                }
                field.setAccessible(true);
                field.set(t, value);
            }
            return t;
        } catch (Exception e) {
            log.warn("创建对象失败，name = {}", clazz.getSimpleName(),e);
            return null;
        }
    }
}
