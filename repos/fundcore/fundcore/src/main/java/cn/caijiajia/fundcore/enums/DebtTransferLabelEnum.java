package cn.caijiajia.fundcore.enums;

/**
 * 债转标记
 */
public enum DebtTransferLabelEnum {

    NONE("无债转"),
    TRANSFER_PRE("预债转"),
    TRANSFER_OUT("转出"),
    TRANSFER_IN("转入"),
    TRANSFER_OUT_PAID("转出结清"),
    TRANSFER_IN_PAID("转入结清"),

    ;

    private String desc;

    DebtTransferLabelEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
