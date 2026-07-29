package cn.caijiajia.channelcoreapi.constants.customer;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户中心状态枚举值
 *
 * @author liuchenglong
 * @date 2025-08-12 13:34
 */
@Getter
@AllArgsConstructor
public enum CustomerMainStatus {

    ACTIVE("正常"),
    CLOSED("注销"),
    CHANGE_MOBILE("变更手机号"),
    BLOCKED("管制"),
    AUDITING("审核中"),
    ;
    private final String desc;

    /**
     * 是否注销
     *
     * @param status 状态
     * @return true-注销
     */
    public static boolean isInvalid(String status) {
        return CLOSED.name().equals(status)
                || CHANGE_MOBILE.name().equals(status)
                || BLOCKED.name().equals(status);
    }
}
