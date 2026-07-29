package cn.caijiajia.loancore.function.util;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import com.google.common.base.CaseFormat;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * <pre>
 * 对象工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/1
 */
public class ObjectUtil {

    /**
     * 获取对象，如果对象为null，则抛出指定的异常
     *
     * @param obj               待获取的对象，可以是任何类型
     * @param exceptionSupplier 异常供应者，用于提供在对象为null时要抛出的异常
     * @param <T>               泛型参数，表示对象的类型
     * @return 返回输入的对象obj，如果obj不为null
     * @throws RuntimeException 如果obj为null，则抛出由exceptionSupplier提供的异常
     */
    public static <T> T getWithoutNull(T obj, Supplier<? extends RuntimeException> exceptionSupplier) {
        return Optional.ofNullable(obj).orElseThrow(exceptionSupplier);
    }

    /**
     * 返回一个非空的对象封装，如果给定的对象为null，则抛出异常
     *
     * @param obj 待检查的对象，可以是任何类型
     * @param <T> 对象的类型
     * @return 返回经过非空检查的对象
     * @throws LoanBizException 如果给定的对象为null，抛出业务异常
     */
    public static <T> T getWithoutNull(T obj) {
        return Optional.ofNullable(obj).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL));
    }

    /**
     * 通用方法：若给定对象非空，则返回该对象；若为空，则抛出指定的业务异常
     * 此方法用于简化对可空对象的处理，当期望的对象可能为null时，提供一种便捷的异常抛出方式
     *
     * @param obj           待检查的对象，可以是任何类型
     * @param errorResponse 异常信息常量，用于构建抛出的异常信息
     * @param <T>           泛型参数，表示对象的类型
     * @return 如果给定对象非空，则返回该对象；否则抛出异常
     * @throws LoanBizException 如果给定对象为null，则抛出业务异常，异常信息由errorResponse参数确定
     */
    public static <T> T getWithoutNull(T obj, ErrorResponseEnum errorResponse) {
        return Optional.ofNullable(obj).orElseThrow(() -> new LoanBizException(errorResponse));
    }

    /**
     * 获取对象，如果对象为null，则抛出指定的异常
     * @param obj           待处理数据
     * @param errorMsg      异常描述
     * @return              结果
     */
    public static <T> T getWithoutNull(T obj, String errorMsg) {
        return Optional.ofNullable(obj).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, errorMsg));
    }

    /**
     * 获取对象，如果对象为null，则抛出指定的异常
     * @param obj           待处理数据
     * @param errorResponse 异常信息常量，用于构建抛出的异常信息
     * @param errorMsg      异常描述
     * @return              结果
     */
    public static <T> T getWithoutNull(T obj, ErrorResponseEnum errorResponse, String errorMsg) {
        return Optional.ofNullable(obj).orElseThrow(() -> new LoanBizException(errorResponse, errorMsg));
    }

    /**
     * 将下划线风格替换为驼峰风格
     * aa_bb_cc -> aaBbCc
     *
     * @param str 待转换的字符串
     * @return 转换后的字符串
     *
     */
    public static String toCamelStr(String str){
        return CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, str);
    }
}
