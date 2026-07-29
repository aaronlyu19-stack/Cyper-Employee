package cn.caijiajia.payment.service.repository.bizdatastatistics.constants;

import lombok.Getter;

/**
 * 保证该类与PayChannel，ThirdPartyChannel两类完全兼容，以便后续可以做到完全替换
 *
 * @author liMingLiang
 * @date 2019/12/13
 */
public enum BizDataPayChannel {

    /**
     * BizDataPayChannel
     */
    WeChat("微信支付"),
    ;

    @Getter
    private String caption;

    BizDataPayChannel(String caption) {
        this.caption = caption;
    }
}
