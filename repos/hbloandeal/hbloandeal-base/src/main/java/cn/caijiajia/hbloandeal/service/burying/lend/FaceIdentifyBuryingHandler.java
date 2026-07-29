package cn.caijiajia.hbloandeal.service.burying.lend;

import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.lend.resp.NeedFaceIdentifyResp;
import cn.caijiajia.hbloandeal.service.burying.AbstractBuryingHandler;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.burying.lend
 * @date:2020/8/22
 **/
@Slf4j
@Service
public class FaceIdentifyBuryingHandler extends AbstractBuryingHandler {

    @Override
    public void sendSuccess(ProceedingJoinPoint joinPoint, Object result, UserLendBehaviorStepEnum type) {
        NeedFaceIdentifyResp needFaceIdentifyResp = (NeedFaceIdentifyResp) result;
        try {
            Map<String, Object> userBehavior = getUserBehavior(joinPoint);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.FACE_IDENTIFY.name())
                    .supplier(needFaceIdentifyResp.getInfoSupplier())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("人脸识别成功埋点报错", e);
        }
    }

    @Override
    public void sendFail(ProceedingJoinPoint joinPoint, Throwable throwable, UserLendBehaviorStepEnum type) {
        try {
            Map<String, Object> userBehavior = getUserBehavior(joinPoint);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.FACE_IDENTIFY.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .resultDescribe(throwable.getMessage())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("人脸识别失败埋点报错", e);
        }
    }

    private Map<String, Object> getUserBehavior(ProceedingJoinPoint joinPoint) {
        String assetBank = getAssetBanks(joinPoint);
        Map<String, Object> userBehavior = Maps.newHashMap();
        userBehavior.put("assetBank", assetBank);
        return userBehavior;
    }


    private String getAssetBanks(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof String) {
                return (String) arg;
            }
        }
        return null;
    }
}
