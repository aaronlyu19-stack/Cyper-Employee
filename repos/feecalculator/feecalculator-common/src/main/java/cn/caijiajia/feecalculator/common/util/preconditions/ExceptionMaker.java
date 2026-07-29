package cn.caijiajia.feecalculator.common.util.preconditions;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;

/**
 * Name: ExceptionMaker<br>
 * Date: 2018/9/16<br>
 * Time: 下午12:42<br>
 * <p>
 * abstract factory for exception making
 *
 * @author yaocheng
 */
public interface ExceptionMaker<T extends RuntimeException> {
    T make();

    T make(ErrorCode errorCode);

    T make(ErrorCode checkType, String errorMessage);

    T make(ErrorCode checkType, Throwable cause, String errorMessage);
}
