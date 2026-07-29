package cn.caijiajia.user.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Getter
@AllArgsConstructor
public enum CleanWechatAuditEnum {

    AUDITING("审核中"),
    PASSED("审核通过"),
    FAILED("失败"),
    REFUSED("审核拒绝");

    private String desc;

    public static CleanWechatAuditEnum changeCleanWechatAudit(String type) {
        for (CleanWechatAuditEnum wechatAuditEnum : CleanWechatAuditEnum.values()) {
            if (wechatAuditEnum.name().equals(type)) {
                return wechatAuditEnum;
            }
        }
        return null;
    }
}
