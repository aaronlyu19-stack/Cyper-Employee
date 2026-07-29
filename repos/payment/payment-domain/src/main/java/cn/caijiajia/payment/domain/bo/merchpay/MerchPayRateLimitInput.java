package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代付限流
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayRateLimitInput {

    private String bizCode;

    private ThirdPartyChannel thirdPartyChannel;

    private MerchPayRealChannelStepEnum merchPayRealChannelStepEnum;

    /**
     * 代付方式
     */
    private String merchPayWay;

    /**
     * 如果限流是否需要休眠重试
     */
    private boolean needRetry = false;

}
