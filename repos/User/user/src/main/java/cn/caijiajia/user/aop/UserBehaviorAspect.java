package cn.caijiajia.user.aop;

import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorStepEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author luzhenyu
 * @date 2020/06/12
 */
@Slf4j
@Aspect
@Component
public class UserBehaviorAspect {

    public static final String SEND_VCODE_SUCCESS = "注册发送动码成功";
    private static final String VERIFY_VCODE_SUCCESS = "动码验证成功";

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private UserDao userDao;

    @Pointcut("execution(* cn.caijiajia.vcode.feignclient.VcodeFeignClient.sendVCode(..))")
    public void sendVCodePointCut() {

    }

    @Pointcut("execution(* cn.caijiajia.vcode.feignclient.VcodeFeignClient.verifyVCode(..))")
    public void verifyVCodePointCut() {

    }

    @AfterThrowing(value = "sendVCodePointCut()", throwing = "exception")
    public void sendVCodeBehaviorOnException(JoinPoint joinPoint, Throwable exception) {
        try {
            Object[] args = joinPoint.getArgs();
            Object arg = args[0];
            if (arg instanceof SendVCodeReq) {
                SendVCodeReq sendVCodeReq = (SendVCodeReq) arg;
                if (isNoRegisterUser(sendVCodeReq.getMobile())) {
                    return;
                }
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("type", "SEND_VCODE");
                userBehavior.put("registerType", "OLD");


                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .mobile(sendVCodeReq.getMobile())
                        .scene(UserBehaviorSceneEnum.REGISTER.name())
                        .step(UserBehaviorStepEnum.VCODE.name())
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .process(UserBehaviorProcessEnum.INPUT_MOBILE_NO.name())
                        .resultDescribe(exception.getMessage())
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendVCodeBehaviorOnException」埋点记录失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterReturning(pointcut = "sendVCodePointCut()")
    public void sendVCodeBehaviorOnSuccess(JoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            Object arg = args[0];
            if (arg instanceof SendVCodeReq) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("type", "SEND_VCODE");
                userBehavior.put("registerType", "OLD");
                SendVCodeReq sendVCodeReq = (SendVCodeReq) arg;
                if (isNoRegisterUser(sendVCodeReq.getMobile())) {
                    return;
                }
                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .mobile(sendVCodeReq.getMobile())
                        .scene(UserBehaviorSceneEnum.REGISTER.name())
                        .step(UserBehaviorStepEnum.VCODE.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .process(UserBehaviorProcessEnum.INPUT_MOBILE_NO.name())
                        .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                        .resultDescribe(SEND_VCODE_SUCCESS)
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendVCodeBehaviorOnException」埋点记录失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @Before(value = "verifyVCodePointCut()")
    public void commitVcodeBehavior(JoinPoint joinPoint) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "COMMIT_VCODE");
            userBehavior.put("registerType", "OLD");
            Object[] args = joinPoint.getArgs();
            Object arg = args[0];
            if (arg instanceof VerifyVCodeReq) {
                VerifyVCodeReq verifyVcodeForm = (VerifyVCodeReq) arg;
                if (isNoRegisterUser(verifyVcodeForm.getMobile())) {
                    return;
                }
                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .mobile(verifyVcodeForm.getMobile())
                        .scene(UserBehaviorSceneEnum.REGISTER.name())
                        .step(UserBehaviorStepEnum.VCODE.name())
                        .process(UserBehaviorProcessEnum.INPUT_MOBILE_NO.name())
                        .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendVCodeBehaviorOnException」埋点记录失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterThrowing(pointcut = "verifyVCodePointCut()", throwing = "exception")
    public void verifyVCodeBehaviorOnException(JoinPoint joinPoint, Throwable exception) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "VERIFY_VCODE");
            userBehavior.put("registerType", "OLD");
            Object[] args = joinPoint.getArgs();
            Object arg = args[0];
            if (arg instanceof VerifyVCodeReq) {
                VerifyVCodeReq verifyVcodeForm = (VerifyVCodeReq) arg;
                if (isNoRegisterUser(verifyVcodeForm.getMobile())) {
                    return;
                }
                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .mobile(verifyVcodeForm.getMobile())
                        .scene(UserBehaviorSceneEnum.REGISTER.name())
                        .process(UserBehaviorProcessEnum.INPUT_MOBILE_NO.name())
                        .step(UserBehaviorStepEnum.VCODE.name())
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .resultDescribe(exception.getMessage())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendVCodeBehaviorOnException」埋点记录失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterReturning(pointcut = "verifyVCodePointCut()")
    public void verifyVCodeBehaviorOnSuccess(JoinPoint joinPoint) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "VERIFY_VCODE");
            userBehavior.put("registerType", "OLD");

            Object[] args = joinPoint.getArgs();
            Object arg = args[0];
            if (arg instanceof VerifyVCodeReq) {
                VerifyVCodeReq verifyVcodeForm = (VerifyVCodeReq) arg;
                if (isNoRegisterUser(verifyVcodeForm.getMobile())) {
                    return;
                }
                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .mobile(verifyVcodeForm.getMobile())
                        .scene(UserBehaviorSceneEnum.REGISTER.name())
                        .step(UserBehaviorStepEnum.VCODE.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .process(UserBehaviorProcessEnum.INPUT_MOBILE_NO.name())
                        .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                        .resultDescribe(VERIFY_VCODE_SUCCESS)
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendVCodeBehaviorOnException」埋点记录失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }


    public boolean isNoRegisterUser(String mobile) {
        User user = userDao.findOneByMobileWithAllStatus(mobile);
        return user != null;
    }
}
