package cn.caijiajia.loancore.component.aspect.exceptionhandler;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * 异常处理切面
 *
 * @author wangtaotao
 * @date 2020/11/11
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlerAspect {

    @Around("@annotation(cn.caijiajia.loancore.component.aspect.exceptionhandler.ExceptionHandler)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        ExceptionHandler exceptionHandler = signature.getMethod().getAnnotation(ExceptionHandler.class);
        final ErrorResponseEnum errorResponseEnum = exceptionHandler.errorResponse();

        // 构建lockKey
        try {
            return pjp.proceed();
        } catch (LoanBizException e) {
            log.error("业务异常：", e);
            // TODO: 2024/8/27  
            throw new LoanBizException(errorResponseEnum.getCode(), e.getErrorMsg());
        }

    }

}
