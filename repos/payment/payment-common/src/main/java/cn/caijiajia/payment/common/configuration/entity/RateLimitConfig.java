package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;
import org.apache.commons.lang3.BooleanUtils;

/**
 * @author liMingLiang
 * @date 2020/1/8
 */
@Data
public class RateLimitConfig {

    private Boolean opened;

    public static boolean opened(RateLimitConfig config) {
        if (config == null) {
            return false;
        }
        return BooleanUtils.isTrue(config.getOpened());
    }
}
