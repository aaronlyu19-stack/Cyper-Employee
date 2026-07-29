package cn.caijiajia.repayengine.util;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

/**
 * 提供一些常用的参数检查
 *
 * @author houjun
 * @date 2018/5/19 16:32
 */
public class Args {

    /**
     * 检查参数不是null，若是null将抛出异常。
     *
     * @param argument     参数。
     * @param argumentName 参数名。
     * @throws IllegalArgumentException 当参数argument为null时抛出。
     */
    public static void notNull(Object argument, String argumentName)
            throws IllegalArgumentException {
        if (argument == null) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "不能为空");
        }
    }

    /**
     * 检查字符串是否是black，若是将抛出异常。
     *
     * @param argument     参数。
     * @param argumentName 参数名。
     * @throws IllegalArgumentException 当参数argument为null时抛出。
     */
    public static void notBlack(String argument, String argumentName)
            throws IllegalArgumentException {
        if (StringUtils.isBlank(argument)) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "不能为空");
        }
    }

    /**
     * 检查集合类的参数不能为空，如果为空将抛出异常
     *
     * @param argument
     * @param argumentName
     */
    public static void notEmpty(Object argument, String argumentName) {
        if (argument == null) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "不能为空");
        }
        if (argument instanceof Collection && ((Collection) argument).isEmpty()) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "不能为空");
        }

        if (argument instanceof Map && ((Map) argument).isEmpty()) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "不能为空");
        }
        if (argument.getClass().isArray() && Array.getLength(argument) == 0) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "不能为空");
        }
    }

    /**
     * 检查字符串参数没有超出长度限制，若超出将抛出异常。
     *
     * @param argument     参数。
     * @param maxLength    最大长度限制。
     * @param argumentName 参数名。
     * @throws IllegalArgumentException 当参数超出长度限制。
     */
    public static void notTooLong(String argument, int maxLength,
                                  String argumentName) throws IllegalArgumentException {
        if (argument != null && argument.length() > maxLength) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR, argumentName + "超过最大允许长度"
                    + maxLength);
        }
    }
}
