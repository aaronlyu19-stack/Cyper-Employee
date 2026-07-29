package cn.caijiajia.channelcore.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Bean字段操作工具类
 * 提供对象字段的通用操作方法
 *
 * @author sampan
 * @date 2025-11-25
 */
public class BeanFieldUtils {

    private BeanFieldUtils() {
        // 工具类不允许实例化
    }

    /**
     * 当目标字段为空且源值不为空时，补充字段值
     * 适用于字符串类型字段的补充操作
     *
     * @param getter      获取目标字段值的方法引用
     * @param setter      设置目标字段值的方法引用
     * @param sourceValue 源值
     */
    public static void supplementFieldIfBlank(Supplier<String> getter,
                                              Consumer<String> setter,
                                              String sourceValue) {
        String currentValue = getter.get();
        if (StringUtils.isBlank(currentValue) && StringUtils.isNotBlank(sourceValue)) {
            setter.accept(sourceValue);
        }
    }

    /**
     * 当目标字段为null且源值不为null时，补充字段值
     * 适用于对象类型字段的补充操作
     *
     * @param getter      获取目标字段值的方法引用
     * @param setter      设置目标字段值的方法引用
     * @param sourceValue 源值
     * @param <T>         字段类型
     */
    public static <T> void supplementFieldIfNull(Supplier<T> getter,
                                                 Consumer<T> setter,
                                                 T sourceValue) {
        if (getter.get() == null && sourceValue != null) {
            setter.accept(sourceValue);
        }
    }

    /**
     * 批量补充多个字符串字段
     * 仅当目标字段为空且源值不为空时，才进行补充
     *
     * @param operations 字段补充操作数组，每个操作包含getter、setter和sourceValue
     */
    @SafeVarargs
    public static void supplementFieldsIfBlank(FieldOperation<String>... operations) {
        if (operations == null) {
            return;
        }
        for (FieldOperation<String> operation : operations) {
            if (operation != null) {
                supplementFieldIfBlank(operation.getter, operation.setter, operation.sourceValue);
            }
        }
    }

    /**
     * 字段操作封装类
     *
     * @param <T> 字段类型
     */
    public static class FieldOperation<T> {
        private final Supplier<T> getter;
        private final Consumer<T> setter;
        private final T sourceValue;

        public FieldOperation(Supplier<T> getter, Consumer<T> setter, T sourceValue) {
            this.getter = getter;
            this.setter = setter;
            this.sourceValue = sourceValue;
        }

        public static <T> FieldOperation<T> of(Supplier<T> getter, Consumer<T> setter, T sourceValue) {
            return new FieldOperation<>(getter, setter, sourceValue);
        }
    }
}