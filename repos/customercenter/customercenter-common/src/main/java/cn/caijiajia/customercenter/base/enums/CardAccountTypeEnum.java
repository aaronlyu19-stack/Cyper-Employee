package cn.caijiajia.customercenter.base.enums;

/**
 * 卡账户类型枚举
 *
 * @author 黄昊
 * @date 2024/5/2 1:48 PM
 */
public enum CardAccountTypeEnum {
    ONE_ACCOUNT("一类户"), TWO_ACCOUNT("二类户");

    private String desc;

    CardAccountTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
