
package cn.caijiajia.channelcore.enums;

public enum OrderTypeEnum {
    BT("重资产"), TT("轻资产");

    private String desc;

    OrderTypeEnum(String desc) {
        this.desc = desc;
    }
}
