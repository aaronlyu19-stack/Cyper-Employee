package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/10 14:00
 */
public enum PayResultEnum {

    INIT("受理成功"),
    ABORT("提交失败"),
    PROCESSING("处理中"),
    SUCCESS("支付成功"),
    FAILURE("支付失败");

    @Getter
    private String caption;

    PayResultEnum(String caption) {
        this.caption = caption;
    }
}
