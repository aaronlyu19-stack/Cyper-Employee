package cn.caijiajia.customercenter.base.enums;

/**
 * 卡类型
 *
 * @author 黄昊
 * @date 2024/4/29 3:04 PM
 */
public enum CardTypeEnum {

    CREDIT("信用卡"),
    DEBIT("储蓄卡");

    private final String desc;

    CardTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 判断是否属于枚举
     *
     * @param value 卡类型
     * @return true/false
     */
    public static boolean isValid(String value) {
        for (CardTypeEnum cardType : CardTypeEnum.values()) {
            if (cardType.name().equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否属于枚举
     *
     * @param name 卡类型name
     * @return 卡类型描述
     */
    public static String getDescFromName(String name) {
        for (CardTypeEnum cardType : CardTypeEnum.values()) {
            if (cardType.name().equalsIgnoreCase(name)) {
                return cardType.getDesc();
            }
        }
        return name;
    }
}
