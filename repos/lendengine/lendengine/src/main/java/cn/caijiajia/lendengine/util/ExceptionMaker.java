package cn.caijiajia.lendengine.util;

/**
 * @author zhangxin
 * @date 2019-08-15 10:41
 */
public interface ExceptionMaker<T extends RuntimeException> {

    T make();

    T make(CheckTypesEnum checkType);

    T make(CheckTypesEnum checkType, String errorMessage);

    T make(CheckTypesEnum checkType, Throwable cause, String errorMessage);

}
