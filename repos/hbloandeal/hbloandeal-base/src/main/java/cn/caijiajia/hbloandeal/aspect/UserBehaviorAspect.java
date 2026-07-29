package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorStepEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.lend.resp.VcodeSendResp;
import cn.caijiajia.hbloandeal.lend.resp.VcodeVerifyResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author luzhenyu
 * @date 2020/06/11
 */
@Slf4j
@Aspect
@Component
public class UserBehaviorAspect {

    private static final String SEND_CONTRACT_VCODE = "SEND_CONTRACT_VCODE";
    private static final String NEED_CONTRACT_VCODE = "NEED_CONTRACT_VCODE";
    private static final String NOT_NEED_CONTRACT_VCODE = "NOT_NEED_CONTRACT_VCODE";
    private static final String VERIFY_CONTRACT_VCODE = "VERIFY_CONTRACT_VCODE";
    private static final String VERIFY_VCODE_SUCCESS = "验证协议支付动码成功";

    @Autowired
    private Configs configs;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Pointcut("execution(* cn.caijiajia.hbloandeal.service.card.signcard.SignAgreementService.signAgreement(..)) || execution(* cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService.signCardVCodeSend(..))")
    public void sendContractVCodePointCut() {
    }

    @Pointcut("execution(* cn.caijiajia.hbloandeal.service.card.ICardService.signCardVCodeVerify(..))")
    public void verifyContractVCodePointCut() {

    }

    @AfterThrowing(pointcut = "sendContractVCodePointCut()", throwing = "exception")
    public void sendContractVcodeOnFail(JoinPoint joinPoint, Throwable exception) {
        try {
            if (!isLendBehavior(joinPoint)) {
                return;
            }

            if (isMyException(exception)) {
                return;
            }

            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", SEND_CONTRACT_VCODE);

            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                    .resultDescribe(exception.getMessage())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("「sendContractVcodeOnFail」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    /**
     * 判断是否是借款场景
     * @param joinPoint
     * @return
     */
    private boolean isLendBehavior(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof VcodeSendReq) {
                VcodeSendReq req = (VcodeSendReq) arg;
                if (VCodeSceneCode.LEND.name().equals(req.getScene())) {
                    return true;
                }


            }

            if (arg instanceof VcodeSendV2Req) {
                VcodeSendV2Req req = (VcodeSendV2Req) arg;
                if (VCodeSceneCode.LEND.name().equals(req.getScene())) {
                    return true;
                }
            }

            if (arg instanceof VcodeVerifyReq) {
                VcodeVerifyReq req = (VcodeVerifyReq) arg;

                if (VCodeSceneCode.LEND.name().equals(req.getScene())) {
                    return true;
                }

                return StringUtils.isBlank(req.getScene());
            }

            if (arg instanceof VCodeSendInput) {
                VCodeSendInput req = (VCodeSendInput) arg;

                if (VCodeSceneCode.LEND.name().equals(req.getScene().name())) {
                    return true;
                }

                return req.getScene() == null;
            }
        }

        return false;
    }

    @AfterReturning(pointcut = "sendContractVCodePointCut()", returning = "result", argNames = "result")
    public void sendContractVcodeOnSuccess(JoinPoint joinPoint, Object result) {
        try {
            if (!isLendBehavior(joinPoint)) return;
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", SEND_CONTRACT_VCODE);

            if (result instanceof VCodeSendOutput) {
                VCodeSendOutput output = (VCodeSendOutput) result;
                if (output.isNeedVerifyCode()) {
                    UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                            .scene(UserBehaviorSceneEnum.LEND.name())
                            .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                            .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                            .userBehavior(JSON.toJSONString(userBehavior))
                            .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                            .build();
                    userBehaviorService.saveBehavior(userBehaviorBo);
                }
            }

        } catch (Exception e) {
            log.warn("「sendContractVcodeOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterReturning(pointcut = "execution(* cn.caijiajia.hbloandeal.service.card.ICardService.signCardVCodeSend(..)) || execution(* cn.caijiajia.hbloandeal.service.card.ICardService.signCardVCodeSendV2(..))", returning = "result", argNames = "result")
    public void checkContractVcodeOnSuccess(JoinPoint joinPoint, Object result) {
        try {
            if (!isLendBehavior(joinPoint)) return;

            if (result instanceof VcodeSendResp) {
                VcodeSendResp output = (VcodeSendResp) result;
                Map<String, Object> userBehavior = Maps.newHashMap();
                if (output.getNeedVerifyCode()) {
                    userBehavior.put("type", NEED_CONTRACT_VCODE);
                    UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                            .scene(UserBehaviorSceneEnum.LEND.name())
                            .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                            .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                            .userBehavior(JSON.toJSONString(userBehavior))
                            .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                            .build();
                    userBehaviorService.saveBehavior(userBehaviorBo);
                } else {
                    userBehavior.put("type", NOT_NEED_CONTRACT_VCODE);
                    UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                            .scene(UserBehaviorSceneEnum.LEND.name())
                            .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                            .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                            .resultDescribe("不需要协议支付")
                            .userBehavior(JSON.toJSONString(userBehavior))
                            .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                            .build();
                    userBehaviorService.saveBehavior(userBehaviorBo);
                }
            }
        } catch (Exception e) {
            log.warn("「sendContractVcodeOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterThrowing(pointcut = "verifyContractVCodePointCut()", throwing = "exception")
    public void verifyContractVcodeOnFail(JoinPoint joinPoint, Throwable exception) {
        try {
            if (!isLendBehavior(joinPoint)) return;

            if (isMyException(exception)) {
                return;
            }

            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", VERIFY_CONTRACT_VCODE);

            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                    .resultDescribe(exception.getMessage())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("「verifyContractVcodeOnFail」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterReturning(pointcut = "verifyContractVCodePointCut()", returning = "result", argNames = "result")
    public void verifyContractVcodeOnSuccess(JoinPoint joinPoint, Object result) {
        try {
            if (!isLendBehavior(joinPoint)) return;

            if (result instanceof VcodeVerifyResp) {
                VcodeVerifyResp output = (VcodeVerifyResp) result;
                if (output.getNeedVerifyCode()) {
                    Map<String, Object> userBehavior = Maps.newHashMap();
                    userBehavior.put("type", VERIFY_CONTRACT_VCODE);
                    UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                            .scene(UserBehaviorSceneEnum.LEND.name())
                            .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                            .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                            .resultDescribe(VERIFY_VCODE_SUCCESS)
                            .userBehavior(JSON.toJSONString(userBehavior))
                            .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                            .build();
                    userBehaviorService.saveBehavior(userBehaviorBo);
                }
            }
        } catch (Exception e) {
            log.warn("「verifyContractVcodeOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    private boolean isMyException(Throwable exception) {
        try {
            List<Integer> myException = configs.getBehaviorExceptionCodeList();
            if (exception instanceof CjjClientException) {
                CjjClientException clientException = (CjjClientException) exception;
                return myException.contains(clientException.getCode());
            } else {
                String message = exception.getMessage();
                JSONObject jsonObject = JSON.parseObject(message);
                Integer code = jsonObject.getInteger("code");
                return myException.contains(code);
            }
        } catch (Exception e) {
            return false;
        }
    }
}

