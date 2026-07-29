/**
 *
 */
package cn.caijiajia.hbloandeal.bo.constant.preloan;


public enum AuditStatusEnum {
    CREATED("创建"), AUDITING("审核中"), ACCEPTED("审核通过"), DENIED("审核拒绝");

    private String describe;

    AuditStatusEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }
}
