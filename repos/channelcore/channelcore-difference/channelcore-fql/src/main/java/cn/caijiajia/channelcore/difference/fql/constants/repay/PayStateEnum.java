package cn.caijiajia.channelcore.difference.fql.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/3/30 13:47
 */
@Getter
@AllArgsConstructor
public enum PayStateEnum {
    PAYING(1, "支付中"),

    SUCCESS(2, "支付成功"),

    FAIL(3, "支付失败"),

    ;
    private final Integer code;
    private final String msg;
}
