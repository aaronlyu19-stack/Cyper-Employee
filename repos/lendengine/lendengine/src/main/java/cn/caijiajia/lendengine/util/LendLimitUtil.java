package cn.caijiajia.lendengine.util;

import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.lendengine.constant.FunSwitchCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 放款限流
 */
@Slf4j
@Component
public class LendLimitUtil {

    private static final String DEFAULT_BUCKET = "lendengineLendDefaultBucket";
    @Autowired
    private RateLimiterClient rateLimiterClient;
    @Autowired
    private ConfigFunctions configFunctions;

    public boolean acquireToken(String bank) {
        if (Strings.isNullOrEmpty(bank)) {
            return true;
        }

        // 放款限流
        String limitBucket = DEFAULT_BUCKET;
        boolean switchFlag = configFunctions.isSwitchOn(FunSwitchCode.LEND_NOTIFY_LIMIT_SWITCH);

        // 如果开启了，但是并没有获取令牌桶，就返回false
        try {
            if (switchFlag && !rateLimiterClient.acquire(limitBucket)) {
                return false;
            }
        } catch (Exception e) {
            LELog.error(log, e, () -> LogPayLoad.of("获取令牌桶出错，默认不限流", bank));
            return true;
        }
        return true;
    }

}
