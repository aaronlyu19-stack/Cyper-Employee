package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2020-03-06
 */
public enum RepayAuditStatusEnum {
    ACCEPTED("审核通过"),
    REJECTED("审核拒绝"),
    AUDITING("审核处理中");

    private String desc;

    RepayAuditStatusEnum(String desc) {
        this.desc = desc;
    }

}
