package cn.caijiajia.customercenter.base.util;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

/**
 * @author 黄昊
 * @date 2024/11/12 10:56 AM
 */
public class ObjectFieldsCompareUtil {

    /**
     * 比较两个对象是否相等
     *
     * @param obj1  对象1
     * @param obj2  对象2
     * @return  对比结果
     */
    public static String fieldsEquals(Object obj1, Object obj2) {
        return fieldsEquals(obj1, obj2, null);
    }

    /**
     * 比较两个对象是否相等
     *
     * @param obj1  对象1
     * @param obj2  对象2
     * @param excludeFields  排除的字段
     * @return  对比结果
     */
    public static String fieldsEquals(Object obj1, Object obj2, Set<String> excludeFields) {
        if (obj1 == obj2) {
            return null;
        }
        if (obj2 == null) {
            return "对象2为空";
        }
        if (obj1 == null) {
            return "对象1为空";
        }
        Class<?> clazz = obj1.getClass();
        if (!clazz.equals(obj2.getClass())) {
            return "对象类不一致";
        }

        Field[] fields = clazz.getDeclaredFields();
        boolean excludeFieldFlag = CollectionUtils.isNotEmpty(excludeFields);
        StringBuilder result = new StringBuilder();
        for (Field field : fields) {
            if (excludeFieldFlag && excludeFields.contains(field.getName())) {
                continue;
            }
            if (field.isAnnotationPresent(Deprecated.class)) {
                continue;
            }
            field.setAccessible(true); // 使得私有字段也可以访问
            Object value1;
            Object value2;
            try {
                value1 = field.get(obj1);
                value2 = field.get(obj2);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (value1 instanceof CharSequence) {
                if (StringUtils.isBlank((CharSequence) value1) != StringUtils.isBlank((CharSequence) value2)) {
                    result.append(field.getName());
                    result.append(",");
                } else if (StringUtils.isNotBlank((CharSequence) value1)) {
                    if (!Objects.equals(value1, value2)) {
                        result.append(field.getName());
                        result.append(",");
                    }
                }
            } else if (value1 instanceof Date) {
                if (((Date) value1).compareTo((Date) value2) != 0) {
                    result.append(field.getName());
                    result.append(",");
                }
            }  else {
                if (!Objects.equals(value1, value2)) {
                    result.append(field.getName());
                    result.append(",");
                }
            }
        }
        return result.toString();
    }

}
