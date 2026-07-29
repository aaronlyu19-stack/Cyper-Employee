package cn.caijiajia.payment.service.paychannel.common.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/9/27
 */
public class PayChannelLegacyUtils {

    private PayChannelLegacyUtils() {
    }

    public static RuntimeException flatException(Exception e) {
        if (e instanceof RuntimeException) {
            return (RuntimeException) e;
        }
        String errorMsg = e.getMessage();
        if (StringUtils.isBlank(errorMsg)) {
            return new CjjServerException(e);
        } else {
            return new CjjServerException(500, errorMsg, e);
        }
    }
}
