package cn.caijiajia.payment.common.configuration.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by qmac on 17/4/7.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatConfig {

    /**
     * 应用id
     */
    private String appId;

    /**
     * 商户id
     */
    private String mchId;

    /**
     * salt
     */
    private String key;

    /**
     * 超时时间（分钟）
     */
    private Integer timeout;

    /**
     * 支付回调url
     */
    private String notifyUrl;

    /**
     * 统一下单url
     */
    private String unifiedOrderUrl;

    /**
     * 查询订单url
     */
    private String orderQueryUrl;

    /**
     * 退款url
     */
    private String refundUrl;

    /**
     * 退款查询url
     */
    private String refundQueryUrl;

    public void fillCommonConfigValue(WeChatConfig commonConfig) {
        if (commonConfig == null) {
            return;
        }

        if (this.timeout == null) {
            this.timeout = commonConfig.getTimeout();
        }
        if (this.notifyUrl == null) {
            this.notifyUrl = commonConfig.getNotifyUrl();
        }
        if (this.orderQueryUrl == null) {
            this.orderQueryUrl = commonConfig.getOrderQueryUrl();
        }
        if (this.unifiedOrderUrl == null) {
            this.unifiedOrderUrl = commonConfig.getUnifiedOrderUrl();
        }
        if (this.refundUrl == null) {
            this.refundUrl = commonConfig.getRefundUrl();
        }
        if (this.refundQueryUrl == null) {
            this.refundQueryUrl = commonConfig.getRefundQueryUrl();
        }
    }

}
