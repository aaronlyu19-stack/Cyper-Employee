package cn.caijiajia.hbloandeal.service.burying.lend;

import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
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
public class PbcAgreementBuryingHandler extends AbstractBuryingHandler {

    @Override
    public void sendSuccess(ProceedingJoinPoint joinPoint, Object result, UserLendBehaviorStepEnum type) {
        try {
            Map<String, Object> userBehavior = getUserBehavior(joinPoint);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.PBC_AGREEMENT.name())
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("强读协议成功埋点报错", e);
        }
    }

    @Override
    public void sendFail(ProceedingJoinPoint joinPoint, Throwable throwable, UserLendBehaviorStepEnum type) {
        try {
            Map<String, Object> userBehavior = getUserBehavior(joinPoint);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.PBC_AGREEMENT.name())
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .resultDescribe(throwable.getMessage())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("强读协议失败埋点报错", e);
        }
    }

    private Map<String, Object> getUserBehavior(ProceedingJoinPoint joinPoint) {
        String assetBanks = getAssetBanks(joinPoint);
        Map<String, Object> userBehavior = Maps.newHashMap();
        userBehavior.put("assetBanks", assetBanks);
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
