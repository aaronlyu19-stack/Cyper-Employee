package cn.caijiajia.repayfront.repository.auditrecord.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
public enum AuditBizType {

    /**
     * auditBizType
     */
    EARLY_SETTLE("提前结清"),
    ;

    @Getter
    private String caption;

    AuditBizType(String caption) {
        this.caption = caption;
    }
}
