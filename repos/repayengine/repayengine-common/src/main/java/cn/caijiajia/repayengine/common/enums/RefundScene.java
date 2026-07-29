package cn.caijiajia.repayengine.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 退款场景枚举
 */
@Getter
@AllArgsConstructor
public enum RefundScene {

    INVOICE_QUERY("发票查询退款"),
    ;

    private final String caption;
}