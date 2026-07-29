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
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author luzhenyu
 * @date 2020/06/18
 */
@Slf4j
@Aspect
@Component
public class BindCardBehaviorAspect {

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private Configs configs;

    @Pointcut("execution(* cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService.signCardVCodeSend(..))")
    public void sendBindDebitCardVCodePointCut() {
    }

    @Pointcut("execution(* cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService.signCardVCodeVerify(..))")
    public void verifyDebitCardVCodePointCut() {
    }

//    @Pointcut("execution(* cn.caijiajia.hbloandeal.card.controller.CardController.bindCreditCard(..))")
//    public void bindCreditCardPointCut() {
//    }

    /**
     * 绑储蓄卡动码发送失败
     * @param joinPoint
     * @param exception
     */
    @AfterThrowing(pointcut = "sendBindDebitCardVCodePointCut()", throwing = "exception")
    public void sendBindDebitCardVCodeOnFail(JoinPoint joinPoint, Throwable exception) {
        try {
            VCodeSendInput behavior = getSendVCodeReq(joinPoint);
            if (behavior == null) {
                return;
            }

            if (isMyException(exception)) {
                return;
            }

            if (VCodeSceneCode.BIND_DEBIT_CARD.equals(behavior.getScene())) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("cardNo", behavior.getCardNo());
                if (StringUtils.isNotEmpty(behavior.getProcess())) {
                    userBehavior.put("scene", behavior.getProcess());
                } else {
                    userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());
                }
                userBehavior.put("type", "SEND_VCODE");


                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .scene(UserBehaviorSceneEnum.LEND.name())
                        .process(UserBehaviorProcessEnum.BIND_CARD.name())
                        .step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name())
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .resultDescribe(exception.getMessage())
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .build();
                if (StringUtils.isNotEmpty(behavior.getProcess())) {
                    userBehaviorBo.setScene(behavior.getProcess());
                }
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendBindDebitCardVCodeOnFail」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    /**
     * 绑储蓄卡动码发送成功
     * @param joinPoint
     */
    @AfterReturning(pointcut = "sendBindDebitCardVCodePointCut()")
    public void sendBindDebitCardVCodeOnSuccess(JoinPoint joinPoint) {
        try {
            VCodeSendInput behavior = getSendVCodeReq(joinPoint);
            if (behavior == null) {
                return;
            }

            if (VCodeSceneCode.BIND_DEBIT_CARD.equals(behavior.getScene())) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("cardNo", behavior.getCardNo());
                if (StringUtils.isNotEmpty(behavior.getProcess())) {
                    userBehavior.put("scene", behavior.getProcess());
                } else {
                    userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());
                }
                userBehavior.put("type", "SEND_VCODE");

                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .scene(UserBehaviorSceneEnum.LEND.name())
                        .process(UserBehaviorProcessEnum.BIND_CARD.name())
                        .step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name())
                        .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .build();
                if (StringUtils.isNotEmpty(behavior.getProcess())) {
                    userBehaviorBo.setScene(behavior.getProcess());
                }
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「sendBindDebitCardVCodeOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    /**
     * 提交绑卡接口
     * @param joinPoint
     */
    @Before(value = "verifyDebitCardVCodePointCut()")
    public void commitBindDebitCard(JoinPoint joinPoint) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "SUBMIT");
            userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());

            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.BIND_CARD.name())
                    .step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name())
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("「sendBindDebitCardVCodeOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    /**
     * 验动码/绑储蓄卡失败
     * @param joinPoint
     * @param exception
     */
    @AfterThrowing(value = "verifyDebitCardVCodePointCut()", throwing = "exception")
    public void commitBindDebitCardOnFail(JoinPoint joinPoint, Throwable exception) {
        try {
            if (isMyException(exception)) {
                return;
            }

            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "BIND_CARD");
            userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());

            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.BIND_CARD.name())
                    .step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name())
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .resultDescribe(exception.getMessage())
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("「sendBindDebitCardVCodeOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    @AfterReturning(value = "verifyDebitCardVCodePointCut()")
    public void commitBindDebitCardOnSuccess(JoinPoint joinPoint) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "BIND_CARD");
            userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());

            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.BIND_CARD.name())
                    .step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name())
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("「commitBindDebitCardOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    /**
     * 提交绑信用卡
     * @param joinPoint
     */
//    @Before(value = "bindCreditCardPointCut()")
//    public void commitBindCreditCard(JoinPoint joinPoint) {
//        try {
//            CardV2BindReq req = getCardV2BindReq(joinPoint);
//            if (req == null) {
//                return;
//            }
//
//            Map<String, Object> userBehavior = Maps.newHashMap();
//            userBehavior.put("cardNo", req.getCardNo());
//            if (StringUtils.isNotEmpty(req.getProcess())) {
//                userBehavior.put("scene", req.getProcess());
//            } else {
//                userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());
//            }
//            userBehavior.put("type", "SUBMIT");
//
//            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
//                    .scene(UserBehaviorSceneEnum.LEND.name())
//                    .process(UserBehaviorProcessEnum.BIND_CARD.name())
//                    .step(UserBehaviorStepEnum.CREDIT_CARD_COMMIT.name())
//                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
//                    .userBehavior(JSON.toJSONString(userBehavior))
//                    .build();
//            if (StringUtils.isNotEmpty(req.getProcess())) {
//                userBehaviorBo.setScene(req.getProcess());
//            }
//            userBehaviorService.saveBehavior(userBehaviorBo);
//        } catch (Exception e) {
//            log.warn("「commitBindCreditCard」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
//        }
//    }
//
//    /**
//     * 绑信用卡失败
//     * @param joinPoint
//     */
//    @AfterThrowing(value = "bindCreditCardPointCut()", throwing = "exception")
//    public void commitBindCreditCardOnFail(JoinPoint joinPoint, Throwable exception) {
//        try {
//            CardV2BindReq req = getCardV2BindReq(joinPoint);
//            if (req == null) {
//                return;
//            }
//
//            if (isMyException(exception)) {
//                return;
//            }
//
//            Map<String, Object> userBehavior = Maps.newHashMap();
//            userBehavior.put("cardNo", req.getCardNo());
//            if (StringUtils.isNotEmpty(req.getProcess())) {
//                userBehavior.put("scene", req.getProcess());
//            } else {
//                userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());
//            }
//            userBehavior.put("type", "BIND_CARD");
//
//            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
//                    .scene(UserBehaviorSceneEnum.LEND.name())
//                    .process(UserBehaviorProcessEnum.BIND_CARD.name())
//                    .step(UserBehaviorStepEnum.CREDIT_CARD_COMMIT.name())
//                    .behaviorResult(BehaviorResultEnum.FAIL.name())
//                    .userBehavior(JSON.toJSONString(userBehavior))
//                    .resultDescribe(exception.getMessage())
//                    .build();
//            if (StringUtils.isNotEmpty(req.getProcess())) {
//                userBehaviorBo.setScene(req.getProcess());
//            }
//            userBehaviorService.saveBehavior(userBehaviorBo);
//        } catch (Exception e) {
//            log.warn("「commitBindCreditCardOnFail」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
//        }
//    }
//
//    /**
//     * 绑信用卡失败
//     * @param joinPoint
//     */
//    @AfterReturning(value = "bindCreditCardPointCut()")
//    public void commitBindCreditCardOnSuccess(JoinPoint joinPoint) {
//        try {
//            CardV2BindReq req = getCardV2BindReq(joinPoint);
//            if (req == null) {
//                return;
//            }
//
//            Map<String, Object> userBehavior = Maps.newHashMap();
//            userBehavior.put("cardNo", req.getCardNo());
//            if (StringUtils.isNotEmpty(req.getProcess())) {
//                userBehavior.put("scene", req.getProcess());
//            } else {
//                userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());
//            }
//            userBehavior.put("type", "BIND_CARD");
//
//            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
//                    .scene(UserBehaviorSceneEnum.LEND.name())
//                    .process(UserBehaviorProcessEnum.BIND_CARD.name())
//                    .step(UserBehaviorStepEnum.CREDIT_CARD_COMMIT.name())
//                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
//                    .userBehavior(JSON.toJSONString(userBehavior))
//                    .build();
//            if (StringUtils.isNotEmpty(req.getProcess())) {
//                userBehaviorBo.setScene(req.getProcess());
//            }
//            userBehaviorService.saveBehavior(userBehaviorBo);
//        } catch (Exception e) {
//            log.warn("「commitBindCreditCardOnSuccess」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
//        }
//    }

    private CardV2BindReq getCardV2BindReq(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof CardV2BindReq) {
                return (CardV2BindReq) arg;
            }

        }

        return null;
    }

    /**
     * 判断是否是借款场景
     * @param joinPoint
     * @return
     */
    private VCodeSendInput getSendVCodeReq(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof VCodeSendInput) {
                return (VCodeSendInput) arg;
            }

        }

        return null;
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
