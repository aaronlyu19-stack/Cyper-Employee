package cn.caijiajia.repayfront.audit.constants.auditpolicy.status;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyDbOperate {
    /**
     * auditPolicyDbOperate
     */
    ADD("新增"),
    UPDATE("更新"),
    ;

    @Getter
    private String caption;

    AuditPolicyDbOperate(String caption) {
        this.caption = caption;
    }
}
