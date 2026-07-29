package cn.caijiajia.fundcore.aspect.retry;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author MJC
 * @create 2021/8/18
 * @desc 重试切面处理
 **/
@Slf4j
@Aspect
@Service
public class RetrySignAspect {

    @Pointcut("@annotation(cn.caijiajia.fundcore.aspect.retry.RetrySign)")
    public void retryExecute() {
    }

    /**
     * 重试策略
     *
     * @param jp
     * @return
     * @throws Throwable
     */
    @Around("retryExecute()")
    public Object execute(ProceedingJoinPoint jp) throws Throwable {
        AtomicInteger curTimes = new AtomicInteger(0);
        RetrySign systemLog = ((MethodSignature)jp.getSignature()).getMethod().getAnnotation(RetrySign.class);

        while (curTimes.incrementAndGet() <= systemLog.size()) {
            try {
                return jp.proceed();
            } catch (Exception e) {
                log.warn(String.format("第%s次执行异常，等待重试", curTimes.get()), e);
            }
        }
        throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "重试异常");
    }
}
