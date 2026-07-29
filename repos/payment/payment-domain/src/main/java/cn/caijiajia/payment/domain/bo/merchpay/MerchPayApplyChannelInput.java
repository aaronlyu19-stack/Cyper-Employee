package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MerchPayApplyChannelInput {

    /**
     * 用户信息
     */
    private MerchPayUserInfo merchPayUserInfo;

    /**
     * 交易信息
     */
    private MerchPayTransInfo merchPayTransInfo;

    /**
     * 收款信息
     */
    private MerchPayPayeeInfo merchPayPayeeInfo;

    /**
     * 付款信息
     */
    private MerchPayPayInfo merchPayPayInfo;

    /**
     * 渠道信息
     */
    private ChannelInfoBo channelInfoBo;

    /**
     * 代付路由结果
     */
    private PayRouterResultBo payRouterResultBo;

}
