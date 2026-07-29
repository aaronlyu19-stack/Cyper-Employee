package cn.caijiajia.repayfront.util;

import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/3/14.
 */
public class FiledUtil {

    /**
     * 反射设置父类方法
     *
     * @param fieldName
     * @param handle
     * @param target
     */
    public static void setSuperField(String fieldName, Object handle, Object target) {
        Field field = ReflectionUtils.findField(handle.getClass().getSuperclass(), fieldName);
        ReflectionUtils.makeAccessible(field);
        ReflectionUtils.setField(field, handle, target);
    }

    /**
     * 反射设置本类方法
     *
     * @param fieldName
     * @param handle
     * @param target
     */
    public static void setField(String fieldName, Object handle, Object target) {
        Field field = ReflectionUtils.findField(handle.getClass(), fieldName);
        ReflectionUtils.makeAccessible(field);
        ReflectionUtils.setField(field, handle, target);
    }
}
