package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum WithdrawStepEnum {
    APPLY("申请"),
    QUERY("查询"),

    ;

    /**
     * 步骤描述
     */
    private String desc;

    WithdrawStepEnum(String desc) {
        this.desc = desc;
    }
}
