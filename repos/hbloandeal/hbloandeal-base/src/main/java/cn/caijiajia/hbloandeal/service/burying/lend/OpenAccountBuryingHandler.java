package cn.caijiajia.hbloandeal.service.burying.lend;

import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.service.burying.AbstractBuryingHandler;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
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
public class OpenAccountBuryingHandler extends AbstractBuryingHandler {

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Override
    public void sendSuccess(ProceedingJoinPoint joinPoint, Object result, UserLendBehaviorStepEnum type) {
        try {
            Map<String, Object> userBehavior = getUserBehavior(joinPoint);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.OPEN_ACCOUNT.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("外部页面成功埋点报错", e);
        }
    }

    @Override
    public void sendFail(ProceedingJoinPoint joinPoint, Throwable throwable, UserLendBehaviorStepEnum type) {
        try {
            Map<String, Object> userBehavior = getUserBehavior(joinPoint);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.OPEN_ACCOUNT.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .resultDescribe(throwable.getMessage())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("外部页面失败埋点报错", e);
        }
    }

    private Map<String, Object> getUserBehavior(ProceedingJoinPoint joinPoint) {
        PreLendV2Req preLendV2Req = getPreLendV2Req(joinPoint);
        if (preLendV2Req == null) {
            return null;
        }
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String assetBank = lendV2CacheService.getAssetBank(loanLifeToken);

        Map<String, Object> userBehavior = Maps.newHashMap();
        userBehavior.put("assetBank", assetBank);
        return userBehavior;
    }


    private PreLendV2Req getPreLendV2Req(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof PreLendV2Req) {
                return (PreLendV2Req) arg;
            }
        }
        return null;
    }
}
