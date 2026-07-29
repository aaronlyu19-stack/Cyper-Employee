package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款计划状态
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRepayPlanState {
    NORMAL("正常待还款"),
    OVERDUE("逾期"),
    PAID("已还"),
    OVERDUE_PAID("逾期已还"),
    PART_PAID("部分还款"),
    PART_OVERDUE_PAID("逾期部分还款"),
    ADVANCE_SETTLE("已提前结清"),
    GRACE("宽限期"),
    CLOSE("关闭"),

    ;

    private String desc;

}
