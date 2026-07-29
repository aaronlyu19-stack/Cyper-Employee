package cn.caijiajia.hbloandeal.lend.v3;

public enum ConvenientBizSceneEnum {

    /**
     * 极速借款-业务场景
     */
    ADJUST_LEND_CAPITAL("借款资方拒绝"),
    PRECISE_RECOVERY("风险精准捞回");

    private final String description;

    ConvenientBizSceneEnum(String description) {

        this.description = description;
    }
    public String getDescription() {
        return description;
    }

    /**
     * 风险精准捞回
     *
     * @param value
     * @return
     */
    public static boolean isPreciseRecovery(String value) {
        return PRECISE_RECOVERY.name().equals(value);
    }

    /**
     * 借款结果资方拒绝
     *
     * @param value
     * @return
     */
    public static boolean isLendCapital(String value) {
        return ADJUST_LEND_CAPITAL.name().equals(value);
    }
}
