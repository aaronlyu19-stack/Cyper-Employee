package cn.caijiajia.hbloandeal.service.burying.lend;

import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.hbloandeal.bo.VerifyOtpBo;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.service.burying.AbstractBuryingHandler;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
public class ValidateOtpBuryingHandler extends AbstractBuryingHandler {

    @Autowired
    private LendV2CacheService lendV2CacheService;


    @Override
    public void sendSuccess(ProceedingJoinPoint joinPoint, Object result, UserLendBehaviorStepEnum type) {
        try {
            VerifyOtpBo verifyOtpBo = getVerifyOtpBo(joinPoint);
            if (verifyOtpBo == null) {
                return;
            }
            Map<String, Object> userBehavior = getUserBehavior(verifyOtpBo);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.VALIDATE_OTP.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .supplier(verifyOtpBo.getOtp())
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("交易密码成功埋点报错", e);
        }
    }


    @Override
    public void sendFail(ProceedingJoinPoint joinPoint, Throwable throwable, UserLendBehaviorStepEnum type) {
        try {
            VerifyOtpBo verifyOtpBo = getVerifyOtpBo(joinPoint);
            if (verifyOtpBo == null) {
                return;
            }
            Map<String, Object> userBehavior = getUserBehavior(verifyOtpBo);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                    .step(UserLendBehaviorStepEnum.VALIDATE_OTP.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .supplier(verifyOtpBo.getOtp())
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .resultDescribe(throwable.getMessage())
                    .build();
            saveUserBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("交易密码失败埋点报错", e);
        }
    }

    private Map<String, Object> getUserBehavior(VerifyOtpBo verifyOtpBo) {
        String bank = verifyOtpBo.getBank();
        String loanLifeToken = verifyOtpBo.getLoanLifeToken();
        if (StringUtils.isBlank(bank)) {
            bank = lendV2CacheService.getAssetBank(loanLifeToken);
        }
        Map<String, Object> userBehavior = Maps.newHashMap();
        userBehavior.put("assetBank", bank);
        return userBehavior;
    }


    private VerifyOtpBo getVerifyOtpBo(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof VerifyOtpBo) {
                return (VerifyOtpBo) arg;
            }
        }
        return null;
    }
}
