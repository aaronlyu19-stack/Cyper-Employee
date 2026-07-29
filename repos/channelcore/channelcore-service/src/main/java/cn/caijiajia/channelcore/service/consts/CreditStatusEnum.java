package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * @author xun.wang
 * @description CreditStatusEnum
 * @date 2020/7/15 4:20 下午
 */
@Getter
@AllArgsConstructor
public enum CreditStatusEnum {

    /**
     * 授信状态
     */
    AUDITING("审核中"),
    DENIED("失败"),
    ACCEPTED("成功"),
    ACCOUNT_EXPIRE("额度失效");

    private final String desc;

    public static boolean isAuditing(String status) {
        return StringUtils.equals(AUDITING.name(), status);
    }

    public static boolean isAccepted(String status) {
        return StringUtils.equals(ACCEPTED.name(), status);
    }

    public static boolean isDenied(String status) {
        return StringUtils.equals(DENIED.name(), status);
    }
}
