package cn.caijiajia.hbloandeal.service.tradepwd;

import cn.caijiajia.hbloandeal.annotation.BuryingPoint;
import cn.caijiajia.hbloandeal.bo.VerifyOtpBo;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import cn.caijiajia.userauth.common.req.VerifyOtpReq;
import cn.caijiajia.userauth.common.resp.TradeVerifyTypeResp;
import cn.caijiajia.userauth.common.resp.VerifyOtpResult;
import cn.caijiajia.userauth.feignclient.UserauthFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: 交易密码服务
 * @date:2020/2/26
 **/
@Slf4j
@Service
public class TradePasswordService {

    @Autowired
    private UserauthFeignClient userauthFeignClient;

    /**
     * 判断当前用户是否需要交易密码
     *
     * @param lendType
     * @param lendV2Flag
     * @return
     */
    public boolean needTradePassword(String lendType, boolean lendV2Flag) {
        try {
            TradeVerifyTypeResp tradeVerifyType = userauthFeignClient.getTradeVerifyType(getUsageSubScene(lendType, lendV2Flag));
            return tradeVerifyType.isDealPassword();
        } catch (Exception e) {
            log.warn("调用交易密码服务异常");
        }
        return false;
    }

    /**
     * 获取交易密码子场景
     *
     * @param lendType
     * @param lendV2Flag
     * @return
     */
    public UsageSubScene getUsageSubScene(String lendType, boolean lendV2Flag) {
        if (lendV2Flag) {
            return UsageSubScene.LEND2_0;
        } else if (LendTypeUtil.isHeavyPreLoan(lendType)){
            return UsageSubScene.PRE_LEND;
        } else if (LendTypeUtil.isLightPreLoan(lendType)) {
            return UsageSubScene.LIGHT_PRE_LEND;
        } else {
            return UsageSubScene.LEND1_0;
        }
    }

    /**
     * 验证交易密码
     * @param verifyOtpBo
     * @return
     */
    @BuryingPoint(type = UserLendBehaviorStepEnum.VALIDATE_OTP)
    public boolean validateOtp(VerifyOtpBo verifyOtpBo) {
        VerifyOtpReq verifyOtpReq = VerifyOtpReq.builder()
                .uid(verifyOtpBo.getUid())
                .subScene(verifyOtpBo.getSubScene())
                .scene(verifyOtpBo.getScene())
                .otp(verifyOtpBo.getOtp())
                .build();
        return userauthFeignClient.verifyOtp(verifyOtpReq).isSuccess();
    }

    /**
     * 验证交易密码
     * @param verifyOtpReq
     * @return
     */
    public void verifyOtp(VerifyOtpReq verifyOtpReq) {
        VerifyOtpResult verifyOtpResult = null;
        try {
            verifyOtpResult = userauthFeignClient.verifyOtp(verifyOtpReq);
        } catch (Exception e) {
            log.warn("验证交易密码失败");
        }

        if (verifyOtpResult == null || !verifyOtpResult.isSuccess()) {
            throw new CjjClientException();
        }
    }

}
