package cn.caijiajia.loancore.common.util;

import lombok.experimental.UtilityClass;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author zfl
 * @date 2025/3/10 17:52
 */
@UtilityClass
public class FieldReflector {
    /**
     * 递归获取类及其父类的所有字段
     * @param clazz 目标类
     * @return 包含所有字段的集合（当前类在前，父类在后）
     */
    public static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            Collections.addAll(fields, currentClass.getDeclaredFields());
            currentClass = currentClass.getSuperclass();
        }
        return fields;
    }
}