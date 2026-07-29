package cn.caijiajia.hbloandeal.common.enums;

/**
 * 弹窗提示类型
 *
 * @author 黄昊
 * @date 2024/9/3 3:12 PM
 */
public enum PopupTypeEnum {
    TWO_ACCOUNT_CARD("绑卡时提示用户绑定一类户");

    private String desc;

    PopupTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
