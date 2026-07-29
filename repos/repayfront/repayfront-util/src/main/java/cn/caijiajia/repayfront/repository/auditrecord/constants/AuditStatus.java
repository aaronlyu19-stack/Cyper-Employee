package cn.caijiajia.repayfront.repository.auditrecord.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
public enum AuditStatus {

    /**
     * auditStatus
     */
    ACCEPTED("审核通过"),
    REJECTED("审核拒绝"),
    AUDITING("审核处理中"),
    ;

    @Getter
    private String caption;

    AuditStatus(String caption) {
        this.caption = caption;
    }
}
