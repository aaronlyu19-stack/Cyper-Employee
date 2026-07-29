package cn.caijiajia.repayfront.middleware.sequence.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum SeqNumCode {

    /**
     * seqNumCode
     */
    AUDIT_POLICY("auditPolicy", "审核规则编号"),
    AUDIT_RECORD("auditRecord", "还款审核记录"),
    ;

    @Getter
    private String key;

    @Getter
    private String caption;

    SeqNumCode(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
