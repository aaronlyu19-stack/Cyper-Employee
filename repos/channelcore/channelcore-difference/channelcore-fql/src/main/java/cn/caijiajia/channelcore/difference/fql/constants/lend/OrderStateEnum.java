package cn.caijiajia.channelcore.difference.fql.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/3/24 14:41
 */
@Getter
@AllArgsConstructor
public enum OrderStateEnum {

    FAIL(20, "放款失败"),

    APPROVING(350, "订单放款审核中"),

    SUCCESS(360, "订单放款成功"),

    PAYOFF(430, "订单已结清"),
    ;
    private final Integer code;
    private final String desc;
}
