package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/14 10:16
 */
@Getter
@AllArgsConstructor
public enum PlanStatusEnum {
    NORMAL("0", "正常"),
    OVERDUE("1", "逾期"),
    SETTLE("2", "结清"),
    ;
    private String code;

    private String desc;
}
