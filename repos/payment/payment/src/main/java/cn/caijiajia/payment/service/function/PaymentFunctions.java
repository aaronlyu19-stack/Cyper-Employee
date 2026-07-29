package cn.caijiajia.payment.service.function;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-01-28
 */
@Service
public class PaymentFunctions {

    public ThirdPartyChannel parseThirdPartyChannel(String s) {
        if (StringUtils.isBlank(s)) {
            return null;
        } else {
            try {
                return ThirdPartyChannel.valueOf(s);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
    }
}
