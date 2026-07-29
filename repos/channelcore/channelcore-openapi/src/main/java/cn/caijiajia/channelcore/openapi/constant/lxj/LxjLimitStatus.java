package cn.caijiajia.channelcore.openapi.constant.lxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 乐享借额度状态
 *
 */
@Getter
@AllArgsConstructor
public enum LxjLimitStatus {

    NORMAL(1, "可用（有可用额度，用户可发起借款申请）"),
    EXPIRED(2, " 失效（无可用额度，需重新授信）"),
    LOCKED(3, "锁定（额度已使用，借款审核中）"),

    ;


    private final Integer code;
    private final String msg;
}
