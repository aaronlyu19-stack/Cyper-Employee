package cn.caijiajia.loancore.component.aspect.exceptionhandler;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;

import java.lang.annotation.*;

/**
 * <pre>
 * 异常处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/10/22
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ExceptionHandler {

    /**
     * 指定异常
     *
     * @return
     */
    ErrorResponseEnum errorResponse();

}
