package cn.caijiajia.paymentengine.common.enums;

import java.util.EnumSet;

public enum CorporateWithdrawStatusEnum {
    INIT("初始"),
    PROCESSING("处理中"),
    SUCCESS("成功"),
    FAILURE("失败");

    private String caption;

    private CorporateWithdrawStatusEnum(String caption) {
        this.caption = caption;
    }

    public String getCaption() {
        return this.caption;
    }

    public static boolean isFinalStatus(CorporateWithdrawStatusEnum value) {
        EnumSet<CorporateWithdrawStatusEnum> finalStatus = EnumSet.of(SUCCESS, FAILURE);
        return finalStatus.contains(value);
    }

    public static boolean isFinalStatus(String value) {
        return SUCCESS.equals(CorporateWithdrawStatusEnum.valueOf(value))
                || FAILURE.equals(CorporateWithdrawStatusEnum.valueOf(value));
    }

    public static boolean isInit(String value) {
        return INIT.equals(CorporateWithdrawStatusEnum.valueOf(value));
    }

    public static boolean isInit(CorporateWithdrawStatusEnum value) {
        return INIT.equals(value);
    }
}
