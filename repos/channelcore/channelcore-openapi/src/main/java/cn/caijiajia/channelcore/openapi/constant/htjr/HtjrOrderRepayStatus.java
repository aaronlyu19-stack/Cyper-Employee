package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * OPPO订单还款状态
 *
 * @author wuxiaoxing
 * @date 2024/8/1 14:40
 */
@Getter
@AllArgsConstructor
public enum HtjrOrderRepayStatus {
    REPAY("可发起正常还款和提前结清"),
    PRE_REPAY("只可提前结清，不能发起正常还款"),
    BAN_REPAY("不能正常还款，也不能提前结清"),
    REPAYING("还款中"),
    BAN_PRE_REPAY("只可发起正常还款，不能提前结清"),
    REFUNDING("退款中"),
    ;

    private String desc;
}
