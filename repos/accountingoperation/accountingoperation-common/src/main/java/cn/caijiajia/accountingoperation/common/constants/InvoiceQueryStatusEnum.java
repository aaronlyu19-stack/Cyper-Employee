package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 开票查询状态枚举
 */
@Getter
@AllArgsConstructor
public enum InvoiceQueryStatusEnum {

    PROCESSING("处理中"),
    SUCCESS("成功"),
    FAILED("失败"),
    ;

    private final String desc;
}
