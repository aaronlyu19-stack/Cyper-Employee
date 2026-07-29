package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 13:27
 * @Description:
 */
public enum CardTypeCode {

    CREDIT("信用卡/贷记卡"), DEBIT("储蓄卡/借记卡");

    @Getter
    private String caption;

    CardTypeCode(String caption) {
        this.caption = caption;
    }

    public static boolean isCredit(String value) {
        return CREDIT.name().equals(value);
    }

    public static boolean isCredit(CardTypeCode value) {
        return CREDIT.equals(value);
    }

    public static boolean isDebit(String value) {
        return DEBIT.name().equals(value);
    }

    public static boolean isDebit(CardTypeCode value) {
        return DEBIT.equals(value);
    }

    public boolean isCredit() {
        return CREDIT.equals(this);
    }

    public boolean isDebit() {
        return DEBIT.equals(this);
    }
}
