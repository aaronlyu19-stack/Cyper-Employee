package cn.caijiajia.channelcore.difference.yzf.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum YzfRepayTypeEnum {
    NORMAL("1", "正常还款"),
    EARLY_PAY_OFF("3", "提前结清"),
    OVERDUE_REPAY("4", "逾期还款"),
    OVERDUE_ONE_PART_REPAY("5", "对应逾期逐期部分还"),
    NO_OVERDUE_PART_REPAY("6", "对应非逾期部分还款"),
    OVERDUE_ALL_PART_REPAY("8", "逾期全额部分还款");
    private String code;
    private String desc;
}
