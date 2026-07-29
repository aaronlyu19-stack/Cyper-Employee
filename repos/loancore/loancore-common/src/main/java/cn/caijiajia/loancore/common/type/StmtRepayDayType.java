package cn.caijiajia.loancore.common.type;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *账单日选项
 */
@AllArgsConstructor
@Getter
public enum StmtRepayDayType {
    MINUS_DAY("往前推算"),
    ;

    private String desc;
}
