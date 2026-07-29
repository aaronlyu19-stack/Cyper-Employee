package cn.caijiajia.hbloandeal.service.burying;

import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.burying
 * @date:2020/8/22
 **/
@Slf4j
@Service
public abstract class AbstractBuryingHandler {

    @Autowired
    private UserBehaviorService userBehaviorService;

    /**
     * 埋点处理
     *
     * @param joinPoint
     * @param type
     * @return
     * @throws Throwable
     */
    public Object handleBurying(ProceedingJoinPoint joinPoint, UserLendBehaviorStepEnum type) throws Throwable {
        Object result;
        try {
            result = joinPoint.proceed();
            sendSuccess(joinPoint, result, type);
        } catch (Throwable throwable) {
            sendFail(joinPoint, throwable, type);
            throw throwable;
        }
        return result;
    }

    /**
     * 成功类型埋点
     *
     * @param joinPoint
     * @param result
     * @param type
     */
    public abstract void sendSuccess(ProceedingJoinPoint joinPoint, Object result, UserLendBehaviorStepEnum type);

    /**
     * 失败类型埋点
     *
     * @param joinPoint
     * @param throwable
     * @param type
     */
    public abstract void sendFail(ProceedingJoinPoint joinPoint, Throwable throwable, UserLendBehaviorStepEnum type);

    /**
     * 发送埋点消息
     *
     * @param userBehaviorBo
     */
    public void saveUserBehavior(UserBehaviorBo userBehaviorBo) {
        try {
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }
}
