package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import com.google.common.base.Enums;

import java.util.Optional;
import java.util.function.Function;

/**
 * @author limingliang
 */
public class EnumUtils {

    private EnumUtils() {
    }

    public static <T extends Enum<T>> Optional<T> getIfPresent(Class<T> enumClass, String value) {
        return Optional.ofNullable(value).flatMap(item -> Enums.getIfPresent(enumClass, value).toJavaUtil());
    }

    public static <T extends Enum<T>, R> R convertIfPresent(T enumValue, Function<T, R> function) {
        if (enumValue == null) {
            return null;
        }
        return function.apply(enumValue);
    }

    public static <T extends Enum<T>, R> Optional<R> getValue(T enumValue, Function<T, R> function) {
        if (enumValue != null) {
            return Optional.ofNullable(function.apply(enumValue));
        }
        return Optional.empty();
    }

    public static <T extends Enum<T>> T safetyConvert(Class<T> enumClass, String value) {
        return getIfPresent(enumClass, value).orElseThrow(() ->
                ExceptionUtils.newClientException(ErrorRspCode.ENUM_CONVERT_EXCEPTION, enumClass, value));
    }

    public static <T extends Enum<T>> String convertToString(T enumValue) {
        if (enumValue == null) {
            return null;
        }
        return enumValue.name();
    }

}
