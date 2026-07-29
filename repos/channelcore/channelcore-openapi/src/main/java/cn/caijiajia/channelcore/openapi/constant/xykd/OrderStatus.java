package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/15 14:16
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {
    PAYING("正常还款中"),
    OVERDUE("已逾期"),
    PAYOFF("已结清"),
    ;

    private String msg;
}
