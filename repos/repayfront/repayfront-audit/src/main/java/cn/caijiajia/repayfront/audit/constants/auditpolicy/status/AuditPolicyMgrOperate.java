package cn.caijiajia.repayfront.audit.constants.auditpolicy.status;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyMgrOperate {

    /**
     * 默认操作
     */
    ONLINE("上线"),
    DELETE("删除"),
    OFFLINE("下线"),
    ;

    @Getter
    private String caption;

    AuditPolicyMgrOperate(String caption) {
        this.caption = caption;
    }
}
