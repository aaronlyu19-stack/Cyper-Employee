package cn.caijiajia.payment.service.repository.bizdatastatistics.constants;

import cn.caijiajia.payment.service.repository.bizdatastatistics.constants.strategy.WeChatRefundSubmitRawStrStrategy;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/12/13
 */
public enum BizDataCode {
    /**
     * bizDataCode
     */
    WECHAT_REFUND_SUBMIT("微信退款提交", new WeChatRefundSubmitRawStrStrategy()),
    ;

    @Getter
    private String caption;

    @Getter
    private IFingerPrintRawStrStrategy strategy;

    BizDataCode(String caption, IFingerPrintRawStrStrategy strategy) {
        this.caption = caption;
        this.strategy = strategy;
    }
}
