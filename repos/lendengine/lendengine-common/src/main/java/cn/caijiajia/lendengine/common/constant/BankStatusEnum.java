package cn.caijiajia.lendengine.common.constant;

public enum BankStatusEnum {
    AUDITING("审核中"),
    REFUSE("拒绝"),
    ;

    private String desc;

    BankStatusEnum(String desc) {
        this.desc = desc;
    }
}
