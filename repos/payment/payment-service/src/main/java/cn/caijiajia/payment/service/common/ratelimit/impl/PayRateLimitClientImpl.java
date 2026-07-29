package cn.caijiajia.payment.service.common.ratelimit.impl;

import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.jasmine.Token;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.common.ratelimit.IRateLimitClient;
import cn.caijiajia.payment.service.common.ratelimit.constants.RateLimitEnum;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * @author liMingLiang
 * @date 2019/11/18
 */
@Slf4j
@Service
public class PayRateLimitClientImpl implements IRateLimitClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private RateLimiterClient rateLimiterClient;

    /**
     * 获取令牌，访问redis异常算失败
     * 严格设定为按指定条件限流，悲观锁
     */
    @Override
    public boolean strictPass(String rateLimitKey) {
        Token token = rateLimiterClient.acquireToken(rateLimitKey);
        return token.isPass();
    }

    /**
     * 获取令牌，访问redis异常算失败
     * 严格设定为按指定条件限流，悲观锁
     *
     * @return 异常字符串，响应为空则获取令牌成功
     */
    @Override
    public Optional<String> strictPassWithErrorMsg(RateLimitEnum code) {
        Token token = rateLimiterClient.acquireToken(code.getCode());
        return Optional.ofNullable(calcRateLimiterErrorMsg(code, token));
    }

    private String calcRateLimiterErrorMsg(RateLimitEnum code, Token token) {
        if (token.isPass()) {
            return null;
        }
        if (token.isFusing()) {
            return infoMsg(code, "令牌获取失败「熔断」");
        }
        if (token.isAccessRedisFail()) {
            return errorMsg(code, "限流服务redis异常");
        }
        if (token.isNoConfig()) {
            return errorMsg(code, ErrorRspCodeEnum.EVENT_RATE_LIMITER_NO_CONFIG.getMsg());
        }
        return errorMsg(code, ErrorRspCodeEnum.EVENT_RATE_LIMITER_NO_CONFIG.getMsg() + " : " + token.name());
    }

    private String errorMsg(RateLimitEnum code, String msg) {
        printLog(PAY_LOG::error, code, msg);
        return msg;
    }

    private String infoMsg(RateLimitEnum code, String msg) {
        printLog(PAY_LOG::infoWithException, code, msg);
        return msg;
    }

    private void printLog(BiConsumer<Throwable, LogPayLoad> biConsumer, RateLimitEnum code, String msg) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", code.getCode());
        jsonObject.put("caption", code.getCaption());
        biConsumer.accept(null, LogPayLoad.of(msg, jsonObject));
    }
}
