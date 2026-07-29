package cn.caijiajia.fundcore.enums.repay;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RepaySceneEnum {
    /**
     * 提前结清
     */
    ADVANCE,

    /**
     * 逾期
     */
    OVERDUE,

    /**
     * 正常还款
     */
    ON_TIME,
    ;


}
