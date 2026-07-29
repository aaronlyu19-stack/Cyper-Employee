package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * @description 缓存中支付渠道商户号信息
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayChannelMerchIdInfoCacheBo {

    /**
     * 账户余额
     */
    private Long balance;

    /**
     * 商户信息从支付渠道查询成功后update_at
     * 作用：后续可根据此字段判断缓存中的值是否更新
     */
    private Date successUpdateAt;

    /**
     * 同步状态
     */
    private TransResultStatus status;

    /**
     * 同步时间
     */
    private Date updateAt;

    /**
     * 支付渠道
     */
    private PayChannelEnum payChannelEnum;

    /**
     * 商户号
     */
    private String merchId;
}
