package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-02-20
 */
@Data
public class CreditCardRepayMarketingBalanceAlertConfig {
    /**
     * 分渠道配置
     */
    Map<String, ChannelConfigItem> channel;

    public ChannelConfigItem getByChannel(CreditCardPayChannel creditCardPayChannel) {
        if (MapUtils.isNotEmpty(channel)) {
            return channel.get(creditCardPayChannel.name());
        }
        return null;
    }

    /**
     * 单渠道配置信息
     */
    @Data
    public class ChannelConfigItem {
        private Long marketingBalanceThreshold;
        private List<String> emailAddressList;
        private String title;
        private String content;
    }
}
