package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.VerifyToken;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author wangtingting
 */
@Slf4j
@Aspect
@Component
public class VerifyTokenAspect {

    @Autowired
    private UserDelegator userDelegator;

    /**
     *  切点
     *  标注 @VerifyToken
     */
    @Pointcut("@annotation(verifyToken)")
    public void annotationAspect(VerifyToken verifyToken) {
        //do nothing
    }

    /**
     *  接口监控环绕增强
     * @param joinPoint
     * @return
     * @throws Throwable
     */
    @Around("annotationAspect(verifyToken)")
    public Object doAround(ProceedingJoinPoint joinPoint, VerifyToken verifyToken) throws Throwable {
        checkLogin();
        userDelegator.getUserBasic(ParameterThreadLocal.getUid(), ParameterThreadLocal.getToken());
        return joinPoint.proceed();
    }

    private void checkLogin() {
        String uid = ParameterThreadLocal.getUid();
        String sessionId = ParameterThreadLocal.getSessionId();
        String token = ParameterThreadLocal.getToken();
        if (StringUtils.isEmpty(uid) || StringUtils.isEmpty(sessionId) || StringUtils.isEmpty(token)) {
            throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
        }
    }
}
