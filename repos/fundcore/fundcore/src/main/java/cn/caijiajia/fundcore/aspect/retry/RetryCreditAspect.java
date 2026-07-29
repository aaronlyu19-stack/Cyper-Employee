package cn.caijiajia.fundcore.aspect.retry;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Service;

/**
 * 额度变更重试切面
 *
 * @Author wangjingyuan
 * @Date 2021/2/1 4:15 下午
 * @Version 1.0
 **/
@Slf4j
@Aspect
@Service
public class RetryCreditAspect {

    private int LIMIT_TIMES = 3;

    //    @Pointcut("execution(public void cn.caijiajia.fundcore..credit.CreditLimitService.*(..))")
    @Pointcut("@annotation(cn.caijiajia.fundcore.aspect.retry.RetryLimit)")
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
        int curTimes = 1;
        while (curTimes <= LIMIT_TIMES) {
            try {
                return jp.proceed();
            } catch (Exception e) {
                log.warn(String.format("第%s次执行异常，等待重试", curTimes), e);
                curTimes++;
            }
        }
        throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, "额度更新失败且多次重试依然失败");
    }
}
