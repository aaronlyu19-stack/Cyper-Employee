package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资方还款状态
 *
 * @author zfl
 */
@Getter
@AllArgsConstructor
public enum TermRepayStatus {

    /**
     * 未还款
     */
    UN_REPAY,
    /**
     * 部分还款
     */
    PART_PAY_OFF,
    /**
     * 分期结清
     */
    PAY_OFF,
    ;
}
