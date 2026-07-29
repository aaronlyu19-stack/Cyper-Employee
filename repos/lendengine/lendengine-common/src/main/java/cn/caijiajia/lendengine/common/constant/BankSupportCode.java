package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

public enum BankSupportCode {

    SUPPORT("当前支持"),
    BANK_GATEWAY_NOT_SUPPORT("银行网关不支持"),
    NON_PERSONAL_CARD("非本人卡");

    @Getter
    private String caption;

    BankSupportCode(String caption) { this.caption = caption; }

    public static boolean isSupport(String value) { return SUPPORT.name().equals(value); }
    public static boolean isSupport(BankSupportCode code) { return SUPPORT.equals(code); }

    public static boolean isBankGatewayNotSupport(String value) { return BANK_GATEWAY_NOT_SUPPORT.name().equals(value); }
    public static boolean isBankGatewayNotSupport(BankSupportCode code) { return BANK_GATEWAY_NOT_SUPPORT.equals(code); }

    public static boolean isNonPersonalCard(String value) { return NON_PERSONAL_CARD.name().equals(value); }
    public static boolean isNonPersonalCard(BankSupportCode code) { return NON_PERSONAL_CARD.equals(code); }

}
