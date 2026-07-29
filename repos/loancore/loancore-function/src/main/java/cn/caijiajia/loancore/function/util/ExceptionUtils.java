package cn.caijiajia.loancore.function.util;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.Map;

/**
 * <pre>
 * 异常处理工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
public class ExceptionUtils {

    public static LoanBizException newArgumentException() {
        return new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL);
    }

    public static LoanBizException newArgumentException(String message) {
        return new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, message);
    }

    /**
     * 检查集合不能为空
     *
     * @param argument          被检查集合
     * @param errorResponseEnum 异常信息
     * @param message           消息体
     */
    public static void checkNotEmpty(Collection argument, ErrorResponseEnum errorResponseEnum) {
        checkArgument(CollectionUtils.isNotEmpty(argument), errorResponseEnum, errorResponseEnum.getMsg());
    }

    /**
     * 检查集合不能为空
     *
     * @param argument          被检查集合
     * @param errorResponseEnum 异常信息
     * @param message           消息体
     */
    public static void checkNotEmpty(Collection argument, ErrorResponseEnum errorResponseEnum, String message) {
        checkArgument(CollectionUtils.isNotEmpty(argument), errorResponseEnum, message);
    }

    /**
     * 检查Sting不能为空
     *
     * @param argument          被检查对象
     * @param errorResponseEnum 错误信息
     * @param message           补充信息
     */
    public static void checkNotEmpty(String argument, ErrorResponseEnum errorResponseEnum, String message) {
        checkArgument(StringUtils.isNotEmpty(argument), errorResponseEnum, message);
    }

    /**
     * 检查map不能为空
     *
     * @param argument          被检查map
     * @param errorResponseEnum 错误信息
     * @param message           补充信息
     */
    public static void checkNotEmpty(Map argument, ErrorResponseEnum errorResponseEnum, String message) {
        checkArgumentWithExtraMsg(MapUtils.isNotEmpty(argument), errorResponseEnum, message);
    }

    public static void checkNotNull(Object argument) {
        checkArgument(argument != null);
    }

    public static void checkNotNullWithExtraMsg(Object argument, ErrorResponseEnum errorResponseEnum, String extraMsg) {
        checkArgumentWithExtraMsg(argument != null, errorResponseEnum, extraMsg);
    }

    public static void checkNotNull(Object argument, ErrorResponseEnum errorResponseEnum, String msg) {
        checkArgument(argument != null, errorResponseEnum, msg);
    }


    public static void checkNotNull(Object argument, String message) {
        checkArgument(argument != null, message);
    }


    /**
     * 检查指定的表达式是否为真，如果不是，则抛出一个异常
     * 主要用于参数校验的场景，当参数不满足预期条件时，通过抛出异常的方式给出反馈
     *
     * @param expression 待检查的表达式，预期为true表示条件满足
     * @throws LoanBizException 如果表达式为false，抛出贷款业务异常，用于参数校验失败的情况
     */
    public static void checkArgument(boolean expression) {
        if (!expression) {
            throw new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL);
        }
    }

    /**
     * 检查给定的表达式是否为真，如果不为真，则抛出一个异常
     * 此方法用于校验传入的参数是否满足特定条件，如果条件不满足，
     * 则会抛出一个包含了错误信息的业务异常
     *
     * @param expression        待检查的布尔表达式，如果表达式为假，将抛出异常
     * @param errorResponseEnum 错误信息常量，用于指定异常中的错误信息
     * @throws LoanBizException 如果expression为false，抛出此异常，用于处理业务逻辑中的错误情况
     */
    public static void checkArgument(boolean expression, ErrorResponseEnum errorResponseEnum) {
        if (!expression) {
            throw new LoanBizException(errorResponseEnum);
        }
    }

    /**
     * 条件判断，满足条件则检查指定的表达式是否为真，如果不是，则抛出一个异常
     *
     * @param condition 条件
     * @param expression 表达式
     * @param errorMsg 错误信息
     */
    public static void checkArgumentIf(boolean condition, boolean expression, String errorMsg){
        if (condition){
            checkArgument(expression, errorMsg);
        }
    }

    /**
     * 检查指定的表达式是否为真，如果不是，则抛出一个异常
     * 主要用于参数校验的场景，当参数不满足预期条件时，通过抛出异常的方式给出反馈
     *
     * @param expression 待检查的表达式，预期为true表示条件满足
     * @throws LoanBizException 如果表达式为false，抛出贷款业务异常，用于参数校验失败的情况
     */
    public static void checkArgument(boolean expression, String errorMsg) {
        if (!expression) {
            throw new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL.getCode(), errorMsg);
        }
    }

    /**
     * 检查指定的表达式是否为真，如果不是，则抛出一个异常
     * 主要用于参数校验的场景，当参数不满足预期条件时，通过抛出异常的方式给出反馈
     *
     * @param expression        待检查的表达式，预期为true表示条件满足
     * @param errorResponseEnum 错误信息常量，用于指定异常中的错误信息
     * @param errorMsg          异常信息，指定异常描述
     * @throws LoanBizException 如果表达式为false，抛出贷款业务异常，用于参数校验失败的情况
     */
    public static void checkArgument(boolean expression, ErrorResponseEnum errorResponseEnum, String errorMsg) {
        if (!expression) {
            throw new LoanBizException(errorResponseEnum.getCode(), errorMsg);
        }
    }

    /**
     * 检查指定的表达式是否为真，如果不是，则抛出一个异常
     * 主要用于参数校验的场景，当参数不满足预期条件时，通过抛出异常的方式给出反馈
     *
     * @param expression        待检查的表达式，预期为true表示条件满足
     * @param errorResponseEnum 错误信息常量，用于指定异常中的错误信息
     * @param extraMsg          异常补充信息，替换异常信息中的占位符(%s)
     * @throws LoanBizException 如果表达式为false，抛出贷款业务异常，用于参数校验失败的情况
     */
    public static void checkArgumentWithExtraMsg(boolean expression, ErrorResponseEnum errorResponseEnum, Object... extraMsg) {
        String errMsg;
        if (extraMsg.length == 0) {
            errMsg = errorResponseEnum.getMsg();
        }else {
            errMsg = String.format(errorResponseEnum.getMsg(), extraMsg);
        }
        if (!expression) {
            throw new LoanBizException(errorResponseEnum.getCode(), errMsg);
        }
    }

    /**
     * 无调减，直接抛出异常
     *
     * @param errorResponseEnum 错误信息常量，用于指定异常中的错误信息
     */
    public static void fail(ErrorResponseEnum errorResponseEnum) {
        throw new LoanBizException(errorResponseEnum);
    }

    /**
     * 无调减，直接抛出异常
     *
     * @param errorResponseEnum 错误信息常量，用于指定异常中的错误信息
     */
    public static void failWithExtraMsg(ErrorResponseEnum errorResponseEnum, String extMsg) {
        String errMsg = String.format(errorResponseEnum.getMsg(), extMsg);
        throw new LoanBizException(errorResponseEnum.getCode(), errMsg);
    }


}
