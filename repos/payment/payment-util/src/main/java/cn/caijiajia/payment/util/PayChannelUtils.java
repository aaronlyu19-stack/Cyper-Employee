package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.google.common.base.Enums;
import org.apache.http.util.Args;

import java.util.Objects;

/**
 * @author liMingLiang
 * @date 2019-06-24
 */
public class PayChannelUtils {

    private PayChannelUtils() {
    }

    public static PayChannelEnum safetyToPayChannel(ThirdPartyChannel channel) {
        Args.notNull(channel, "ThirdPartyChannel 不能为空");
        PayChannelEnum payChannel = Enums.getIfPresent(PayChannelEnum.class, channel.name()).orNull();
        return Objects.requireNonNull(payChannel);
    }

}
