package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

/**
 * 提供一些常用的参数检查
 *
 * @Auther: houjun
 * @Date: 2018/5/19 16:32
 * @Description:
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
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "不能为空");
        }
    }

    public static void mustNull(Object argument, String argumentName) {
        if (argument != null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "必须为空");
        }
    }

    public static void notBlank(Object argument, String argumentName) {
        if (argument == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "必须不为空");
        }
        if (argument instanceof CharSequence && StringUtils.isBlank((CharSequence) argument)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "必须不为空");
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
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "不能为空");
        }
        if (argument instanceof Collection && ((Collection) argument).isEmpty()) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "不能为空");
        }

        if (argument instanceof Map && ((Map) argument).isEmpty()) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "不能为空");
        }
        if (argument.getClass().isArray() && Array.getLength(argument) == 0) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQUEST_ERROR, argumentName + "不能为空");
        }
    }
}
