package cn.caijiajia.channelcore.integration.http.feign.jasmine;

import cn.caijiajia.jasmine.RateLimiterClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 限流服务委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/9/17
 */
@Component
public class RateLimiterDelegator {

    @Autowired
    private RateLimiterClient rateLimiterClient;

    /**
     * 尝试获取限流
     *
     * @param key 限流key
     * @return true:获取成功，false:获取失败
     */
    public boolean tryAcquireRateLimiter(String key) {
        if (StringUtils.isBlank(key)) {
            return false;
        }
        return rateLimiterClient.acquire(key);
    }
}
