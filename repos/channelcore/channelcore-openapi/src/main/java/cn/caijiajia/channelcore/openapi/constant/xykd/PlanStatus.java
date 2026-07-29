package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/15 14:43
 */
@Getter
@AllArgsConstructor
public enum PlanStatus {
    PAYOFF("已结清"),
    OVERDUE("逾期"),
    PAYING("待还款"),
    PROCESSING("还款处理中"),
    PART_PAID("部分已还"),
    GRACE("宽限期"),
    ;

    private String msg;
}
