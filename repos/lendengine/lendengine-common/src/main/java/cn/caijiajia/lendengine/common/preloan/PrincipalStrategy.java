package cn.caijiajia.lendengine.common.preloan;

import lombok.Getter;

/**
 * 预借款满额动支
 *
 * @author: 郭永康
 * @date 2024-04-16 14:17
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
