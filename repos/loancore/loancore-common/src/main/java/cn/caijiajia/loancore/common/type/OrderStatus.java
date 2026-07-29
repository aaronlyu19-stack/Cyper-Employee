package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付订单状态
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum OrderStatus {
    /**
     * 支付中
     */
    J(false),
    /**
     * 已支付
     */
    S(true),
    /**
     * 支付失败
     */
    F(true),

    ;

    /**
     * 是否终态
     */
    private final boolean isEnd;

}
