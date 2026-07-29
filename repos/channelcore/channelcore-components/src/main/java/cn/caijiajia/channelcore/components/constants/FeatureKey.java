package cn.caijiajia.channelcore.components.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 特征key枚举
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
@Getter
@AllArgsConstructor
public enum FeatureKey {

    /**
     * 渠道用户Id
     */
    CHANNEL_UID("channel_uid"),

    /**
     * 渠道订单号
     */
    CHANNEL_ORDER_NO("channel_order_no")
    ;

    private final String key;
}
