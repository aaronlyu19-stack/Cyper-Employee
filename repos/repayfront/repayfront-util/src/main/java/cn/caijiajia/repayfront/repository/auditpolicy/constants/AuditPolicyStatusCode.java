package cn.caijiajia.repayfront.repository.auditpolicy.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyStatusCode {

    /**
     * auditPolicyStatus
     */
    ONLINE("上线"),
    OFFLINE("下线"),
    DELETED("删除"),
    ;

    @Getter
    private String caption;

    AuditPolicyStatusCode(String caption) {
        this.caption = caption;
    }
}
