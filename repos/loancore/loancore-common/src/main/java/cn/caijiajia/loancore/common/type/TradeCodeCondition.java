package cn.caijiajia.loancore.common.type;

import lombok.Getter;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/22 5:16 PM
 */
@Getter
public enum TradeCodeCondition {

    IS_FREE_REPAY("isFreeRepay", "是否灵活还款"),

    ;

    private String code;

    private String desc;

    TradeCodeCondition(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
