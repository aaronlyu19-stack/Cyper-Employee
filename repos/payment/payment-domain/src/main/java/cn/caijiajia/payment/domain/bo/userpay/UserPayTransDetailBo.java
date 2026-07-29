package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * user pay交易详情
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayTransDetailBo {

    /**
     * 还呗交易信息
     */
    private TransResultStatus transResultStatusEnum;

    /**
     * 响应码
     */
    private String code;

    /**
     * 描述信息
     */
    private String message;

    /**
     * 支付渠道交易详情
     */
    private PayChannelTransDetail payChannelTransDetail;

    /**
     * 交易主体
     */
    private EntityTypeEnum entityTypeEnum;

    /**
     * 支付渠道交易详情
     */
    @Setter
    @Getter
    public static class PayChannelTransDetail {

        /**
         * 支付渠道
         */
        private ThirdPartyChannel payChannelEnum;

        /**
         * 渠道交易流水号
         */
        private String merchSerial;

        /**
         * 支付渠道交易状态
         */
        private TransResultStatus transResultStatusEnum;

    }
}
