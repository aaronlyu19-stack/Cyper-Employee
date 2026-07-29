package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum UserPayRealChannelStepEnum {
    PRE_APPLY("预申请"),
    SIGN("代签"),
    APPLY("申请"),
    QUERY("查询"),
    LEDGER_ACCOUNT("分账"),
    LEDGER_ACCOUNT_QUERY("分账结果查询"),

    ;

    /**
     * 步骤描述
     */
    private String desc;

    UserPayRealChannelStepEnum(String desc) {
        this.desc = desc;
    }
}
