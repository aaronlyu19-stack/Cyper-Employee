package cn.caijiajia.hbloandeal.bo.constant.preloan;

import lombok.Getter;

/**
 * @author shehong
 * @date 2019/6/17
 */
public enum PrincipalStrategy {

    FULL_EXPENDITURE("满额动支"),
    USER_WILL("用户输入金额");

    @Getter
    private String caption;

    PrincipalStrategy(String caption) {
        this.caption = caption;
    }
}
