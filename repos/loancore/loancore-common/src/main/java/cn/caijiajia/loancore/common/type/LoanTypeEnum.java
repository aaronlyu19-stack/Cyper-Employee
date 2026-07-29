package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/15 4:40 PM
 */
@Getter
@AllArgsConstructor
public enum LoanTypeEnum {

    NORMAL("常规借据"),
    JOINT_LOAN_MAIN("联合贷主借据"),
    JOINT_LOAN_SUB("联合贷子借据"),
    ;

    private String desc;
}
