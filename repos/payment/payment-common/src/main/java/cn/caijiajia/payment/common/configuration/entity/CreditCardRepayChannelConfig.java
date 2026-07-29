package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-02-20
 */
@Data
public class CreditCardRepayChannelConfig {
    /**
     * 分渠道配置
     */
    Map<String, Object> channel;

    public Object getByChannel(CreditCardPayChannel creditCardPayChannel) {
        if (MapUtils.isNotEmpty(channel)) {
            return channel.get(creditCardPayChannel.name());
        }
        return null;
    }
}
