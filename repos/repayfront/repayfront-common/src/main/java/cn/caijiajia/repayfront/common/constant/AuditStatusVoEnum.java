package cn.caijiajia.repayfront.common.constant;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
public enum AuditStatusVoEnum {

    /**
     * auditStatus
     */
    ACCEPTED("审核通过"),
    REJECTED("审核拒绝"),
    AUDITING("审核处理中"),
    ;

    @Getter
    private final String caption;

    AuditStatusVoEnum(String caption) {
        this.caption = caption;
    }
}
