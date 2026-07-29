package cn.caijiajia.repayfront.repository.auditrecord.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
public enum AuditStatusCode {

    /**
     * auditStatus
     */
    NORMAL("默认缺省值"),
    AUDIT_TIMEOUT_REJECTED("审核超时拒绝"),
    ;

    @Getter
    private String caption;

    AuditStatusCode(String caption) {
        this.caption = caption;
    }
}
