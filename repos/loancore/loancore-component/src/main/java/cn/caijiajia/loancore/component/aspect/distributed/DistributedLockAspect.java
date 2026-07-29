package cn.caijiajia.loancore.component.aspect.distributed;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.redis.client.DistributedLock;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.LocalVariableTableParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 分布式锁切面
 *
 * @author wangtaotao
 * @date 2020/11/11
 */
@Aspect
@Component
public class DistributedLockAspect {

    private final Logger logger = LoggerFactory.getLogger(DistributedLockAspect.class);

    private final static String LOCK_KEY_SEPARATOR = "_";
    private final static String LOCK_KEY_END = "lock";

    private ExpressionParser parser = new SpelExpressionParser();
    private LocalVariableTableParameterNameDiscoverer discoverer = new LocalVariableTableParameterNameDiscoverer();

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Around("@annotation(cn.caijiajia.loancore.component.aspect.distributed.DistLock)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        //本地测试不需要分布式锁
        if (distributedLock == null) {
            return pjp.proceed();
        }
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        DistLock distLock = signature.getMethod().getAnnotation(DistLock.class);
        String lockKey = distLock.lockKeyPreFix();
        StringBuilder sb = new StringBuilder(lockKey);

        // 构建lockKey
        try {
            Method method = getMethod(pjp);
            Object[] args = pjp.getArgs();
            String[] keys = distLock.lockKey();
            for (String key : keys) {
                String value = parseSpel(method, args, key, String.class, null);
                if (StringUtils.isNotBlank(value)) {
                    sb.append(value).append(LOCK_KEY_SEPARATOR);
                }
            }
        } catch (Exception e) {
            logger.warn("build lockKey error", e);
        }

        if (!sb.toString().equals(lockKey)) {
            sb.append(LOCK_KEY_END);
            lockKey = sb.toString();
            try {
                //获取分布式锁
                boolean tryLock = distributedLock.tryLock(lockKey, distLock.waitTime(), distLock.leaseTime());
                if (!tryLock) {
                    logger.info("{} get lock failed : ", lockKey);
                    throw new LoanBizException(ErrorResponseEnum.DISTRIBUTED_LOCK_TIMEOUT);
                }
                logger.info("{} get lock success : ", lockKey);
                return pjp.proceed();
            } finally {
                distributedLock.unlock(lockKey);
                logger.info("{} release lock  success", lockKey);
            }
        } else {
            return pjp.proceed();
        }
    }


    /**
     * 解析 spel 表达式
     *
     * @param method        方法
     * @param arguments     参数
     * @param spel          表达式
     * @param clazz         返回结果的类型
     * @param defaultResult 默认结果
     * @return 执行spel表达式后的结果
     */
    private <T> T parseSpel(Method method, Object[] arguments, String spel, Class<T> clazz, T defaultResult) {
        String[] params = discoverer.getParameterNames(method);
        EvaluationContext context = new StandardEvaluationContext();
        for (int len = 0; len < params.length; len++) {
            context.setVariable(params[len], arguments[len]);
        }
        try {
            Expression expression = parser.parseExpression(spel);
            return expression.getValue(context, clazz);
        } catch (Exception e) {
            return defaultResult;
        }
    }

    private Method getMethod(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        if (method.getDeclaringClass().isInterface()) {
            try {
                method = joinPoint
                        .getTarget()
                        .getClass()
                        .getDeclaredMethod(joinPoint.getSignature().getName(),
                                method.getParameterTypes());
            } catch (SecurityException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }
        return method;
    }
}
