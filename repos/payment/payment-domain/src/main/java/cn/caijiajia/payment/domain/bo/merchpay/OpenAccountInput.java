package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OpenAccountInput {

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
     * 渠道信息
     */
    private ChannelInfoBo channelInfoBo;

}
