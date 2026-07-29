package cn.caijiajia.fundcore.enums;

public enum PayBusinessTypeEnum {
    BALANCE_TRANSFER("BT", "01"), MGM("MGM", "99"), CREDIT_TRANSACTION("CT", "03"), CASH("CH", "04"),
    FOCUS_LOAN_CORE("FL", "05"), RONG360_BT("RN", "06"),
    ALL("ALL", "00"), PACK("PACK", "00"),
    TRAFFIC_TRANSFER("TT", "07"),
    FANLI_BT("FA", "08"),
    LOAN_MARKET("LM", "09"),
    WACAI_BT("WA", "10"),
    TT_CASH("TC", "11"),
    U51_BT("UB", "12"),
    ZHAOLIAN_BT("ZL", "13"),
    HUGE_LOAN("HE", "14"),
    /**
     * 还享花
     */
    ENJOY_PAY("EP", "15"),
    JXD("JX", "16"),
    HUGE_LOAN_OFFLINE("HL", "17"),
    /**
     * 经营贷
     */
    BUSINESS_LOAN("BL", "18"),
    JXD_API("JA", "19");

    private String suffix;

    private String prefix;

    PayBusinessTypeEnum(String prefix, String suffix) {
        this.prefix = prefix;
        this.suffix = suffix;
    }

    public String getSuffix() {
        return suffix;
    }

    public String getPrefix() {
        return prefix;
    }
}
