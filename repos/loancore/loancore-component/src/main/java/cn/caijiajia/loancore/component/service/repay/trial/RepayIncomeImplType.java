package cn.caijiajia.loancore.component.service.repay.trial;

import lombok.Getter;

/**
 * desc:还款入账类型
 *
 * @author 1+7
 * @date 2024/9/25 5:42 PM
 */
@Getter
public enum RepayIncomeImplType {
    EARLY_SETTLE("提前结清入账"),
    EARLY_REPAY("提前还当期入账"),
    NORMAL("常规入账"),
    RECHARGE("回灌入账"),
    RECHARGE_SCHD_ACTUAL("回灌应结入账"),
    ;

    private final String desc;

    RepayIncomeImplType(String desc) {
        this.desc = desc;
    }

}
