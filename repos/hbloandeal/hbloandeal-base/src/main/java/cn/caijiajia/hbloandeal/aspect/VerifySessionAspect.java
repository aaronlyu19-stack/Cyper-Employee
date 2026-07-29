package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author wangtingting
 */
@Slf4j
@Aspect
@Component
@Order(0)
public class VerifySessionAspect {

    @Autowired
    private UserDelegator userDelegator;

    /**
     *  切点
     *  标注 @VerifySession
     */
    @Pointcut("@annotation(verifySession)")
    public void annotationAspect(VerifySession verifySession) {
        //do nothing
    }

    /**
     *  接口监控环绕增强
     * @param joinPoint
     * @return
     * @throws Throwable
     */
    @Around("annotationAspect(verifySession)")
    public Object doAround(ProceedingJoinPoint joinPoint, VerifySession verifySession) throws Throwable {
        checkLogin();
        Map<String, String> params = Maps.newHashMap();
        params.put("uid", ParameterThreadLocal.getUid());
        params.put("sessionId", ParameterThreadLocal.getSessionId());

        userDelegator.verifySession(params);
        return joinPoint.proceed();
    }

    private void checkLogin() {
        String uid = ParameterThreadLocal.getUid();
        String sessionId = ParameterThreadLocal.getSessionId();
        if (StringUtils.isEmpty(uid) || StringUtils.isEmpty(sessionId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
        }
    }
}