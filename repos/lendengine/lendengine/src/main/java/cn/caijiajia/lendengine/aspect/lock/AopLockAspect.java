package cn.caijiajia.lendengine.aspect.lock;

import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2018/10/22
 * @description
 */
@Slf4j
@Aspect
@Component
public class AopLockAspect {

    @Autowired
    private AnnotationResolver annotationResolver;

    @Autowired
    private DistributedLock distributedLock;

    @Pointcut("@annotation(aopLock)")
    public void annotationLock(AopLock aopLock) {
    }

    @Around(value = "annotationLock(aopLock)", argNames = "joinPoint, aopLock")
    public Object around(ProceedingJoinPoint joinPoint, AopLock aopLock) throws Throwable {
        String fixed = annotationResolver.resolver(joinPoint, aopLock.fixed());
        String updated = annotationResolver.resolver(joinPoint, aopLock.updated());
        if (StringUtils.isBlank(updated) || StringUtils.isBlank(fixed)) {
            LELogger.getInstance().logWarn("分布式锁构建失败 " + ",fixed: " + fixed + ",updated: " + updated);
            return joinPoint.proceed();
        } else {
            String lockStr = "LENDENGINE:" + fixed + ":" + updated;
            distributedLock.lock(lockStr);
            try {
                return joinPoint.proceed();
            } finally {
                distributedLock.unlock(lockStr);
            }
        }
    }
}
