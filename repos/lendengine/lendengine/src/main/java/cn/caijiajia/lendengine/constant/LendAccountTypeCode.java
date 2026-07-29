package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 17:16
 * @Description:
 */
public enum LendAccountTypeCode {
    BT("BT"),
    TT_CREDITED("TT已授信"),
    TT_NO_CREDIT("TT未授信");

    @Getter
    private String caption;

    LendAccountTypeCode(String caption) {
        this.caption = caption;
    }

    public static boolean isBt(String value) {
        return BT.name().equals(value);
    }

    public static boolean isBt(LendAccountTypeCode value) {
        return BT.equals(value);
    }

    public static boolean isTtCredited(String value) {
        return TT_CREDITED.name().equals(value);
    }

    public static boolean isTtCredited(LendAccountTypeCode value) {
        return TT_CREDITED.equals(value);
    }

    public static boolean isTtNoCredit(String value) {
        return TT_NO_CREDIT.name().equals(value);
    }

    public static boolean isTtNoCredit(LendAccountTypeCode value) {
        return TT_NO_CREDIT.equals(value);
    }

    public boolean isBt() {
        return BT.equals(this);
    }

    public boolean isTtCredited() {
        return TT_CREDITED.equals(this);
    }

    public boolean isTtNoCredit() {
        return TT_NO_CREDIT.equals(this);
    }

}
