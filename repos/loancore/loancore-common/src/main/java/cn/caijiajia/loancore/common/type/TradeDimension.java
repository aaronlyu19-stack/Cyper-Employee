package cn.caijiajia.loancore.common.type;

import lombok.Getter;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 6:35 PM
 */
@Getter
public enum TradeDimension {

    BILL("借据维度"),
    TERM("分期维度"),
    ;
    private String desc;

    TradeDimension(String desc) {
        this.desc = desc;
    }

}
