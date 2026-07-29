package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Created by Terry on 2019/10/28.
 */
@Slf4j
@Aspect
@Component
public class BizAopSliceAspect implements ApplicationContextAware {
    private ApplicationContext applicationContext;

    @Pointcut("@annotation(bizAopSlice)")
    public  void annotationAspect(BizAopSlice bizAopSlice) {
    }

    @Around("annotationAspect(bizAopSlice)")
    public Object doAround(ProceedingJoinPoint joinPoint, BizAopSlice bizAopSlice) throws Throwable {
        Object[] args = joinPoint.getArgs();
        BaseBizAopHandler handler = null;
        try {
            BizScenario scenario = bizAopSlice.scenario();
            handler = (BaseBizAopHandler)applicationContext.getBean(scenario.getAspectHandlerName());
            handler.beforeProceed(args);
        } catch (Exception ex) {
            log.error("前置切面逻辑发生异常", ex);
        }


        Object result = null;
        CjjException wrappedException = null;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            if (e instanceof CjjException) {
                wrappedException = (CjjException)e;
            } else if (e instanceof HttpClientException) {
                HttpClientException httpClientException = (HttpClientException)e;
                ErrorResponse errorResponse = httpClientException.getErrorResponse();
                String message = errorResponse != null ? errorResponse.getMessage() : httpClientException.getMessage();
                if (httpClientException.getHttpStatusCode() != null && httpClientException.getHttpStatusCode() < 500) {
                    wrappedException = new CjjClientException(httpClientException.getHttpStatusCode(), 0, message, httpClientException);
                } else {
                    wrappedException = new CjjServerException(0, message, httpClientException);
                }

            } else {
                wrappedException = new CjjServerException(0, e.getMessage(), e);
            }

            throw e;
        } finally {
            if (handler != null) {
                try {
                    handler.afterProceeded(args, result, wrappedException);
                } catch (Exception ex) {
                    log.error("后置切面逻辑发生异常", ex);
                }
            }
        }

        return result;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
