package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 开票校验结果枚举
 */
@Getter
@AllArgsConstructor
public enum InvoiceCheckResultEnum {

    NORMAL("正常，无需退款"),
    CHECK_NOT_PASS("校验不通过"),
    REFUNDING("退款中"),
    REFUND_SUCCESS("退款成功"),
    REFUND_FAILED("退款失败"),
    ;

    private final String desc;
}
