package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2020-03-19
 */
public enum PreAuditStatusEnum {

    AUTO_PASS("自动通过"),
    MANUAL_AUDIT("需要进行人工审核"),
    EXCEED_LIMIT("超出申请次数限制"),
    AUDITING("正在审核中");

    private String desc;

    PreAuditStatusEnum(String desc) {
        this.desc = desc;
    }
}
