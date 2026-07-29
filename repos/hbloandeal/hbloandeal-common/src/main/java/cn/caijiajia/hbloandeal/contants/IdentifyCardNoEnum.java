package cn.caijiajia.hbloandeal.contants;

/**
 * 认证卡号的方式枚举
 */
public enum IdentifyCardNoEnum {
    ALL_CARD("输入全部卡号"),
    EIGHT_CARD("输入前八位卡号");

    private String desc;

    IdentifyCardNoEnum(String desc) {
        this.desc = desc;
    }
}
