package cn.caijiajia.payment.service.common.ratelimit;

import cn.caijiajia.payment.service.common.ratelimit.constants.RateLimitEnum;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/11/18
 */
public interface IRateLimitClient {

    /**
     * 获取令牌，访问redis异常算失败
     * 严格设定为按指定条件限流，悲观锁
     */
    boolean strictPass(String rateLimitKey);

    /**
     * 获取令牌，访问redis异常算失败
     * 严格设定为按指定条件限流，悲观锁
     *
     * @return 异常字符串，响应为空则获取令牌成功
     */
    Optional<String> strictPassWithErrorMsg(RateLimitEnum code);
}
