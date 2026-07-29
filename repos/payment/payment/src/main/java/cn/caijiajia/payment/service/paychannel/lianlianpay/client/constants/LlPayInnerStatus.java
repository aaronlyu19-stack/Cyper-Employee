package cn.caijiajia.payment.service.paychannel.lianlianpay.client.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LlPayInnerStatus {

    /**
     * llPayInnerStatus
     */
    APPLY("付款申请"),
    CHECK("复核申请"),
    PROCESSING("付款处理中"),
    SUCCESS("付款成功"),
    FAILURE("付款失败"),
    CANCEL("退款"),
    CLOSED("订单关闭"),
    LOCAL_NOT_FOUND("该状态未找到「本地状态」");

    @Getter
    private String caption;

    LlPayInnerStatus(String caption) {
        this.caption = caption;
    }
}
