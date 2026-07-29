package cn.caijiajia.hbloandeal.lend.v3;

public enum LendSchemeSceneEnum {

    /**
     * 极速借款-借款结果页
     */
    LEND_RESULT_PAGE("convenientLend", "极速借款-借款结果页"),
    HOME_PAGE("convenientLend", "极速借款-首页"),
    COUNTDOWN_HOME_PAGE("countdownLend", "倒计时借款-首页借款结果页"),
    COUNTDOWN_TRY_LEND_PAGE("countdownLend", "倒计时借款-第一步借款结果页"),
    LEND_COUPON_MARKET("lendCouponMarket", "借款营销优惠券栏位触发试算"),
    CALLBOX("lendOnline", "电销在线借款"),
    REPAY_RESULT_PAGE("convenientLend", "极速借款-还款结果页"),
    CREDIT_LIMIT_PAGE("convenientLend", "极速借款-提额页");

    private String source;

    private String description;

    LendSchemeSceneEnum(String source, String description) {
        this.source = source;
        this.description = description;
    }

    public String getSource() {
        return source;
    }

    public String getDescription() {
        return description;
    }


    /**
     * 极速借款
     *
     * @param value
     * @return
     */
    public static boolean isConvenientLend(String value) {
        return LEND_RESULT_PAGE.name().equals(value)
                || HOME_PAGE.name().equals(value)
                || REPAY_RESULT_PAGE.name().equals(value)
                || CREDIT_LIMIT_PAGE.name().equals(value);
    }

    /**
     * 非极速借款
     *
     * @param value
     * @return
     */
    public static boolean notConvenientLend(String value) {
        return !isConvenientLend(value);
    }

    /**
     * 是否是倒计时借款
     *
     * @param value
     * @return
     */
    public static boolean isCountdownLend(String value) {
        return COUNTDOWN_HOME_PAGE.name().equals(value) || COUNTDOWN_TRY_LEND_PAGE.name().equals(value);
    }

    /**
     * 是否是电销在线借款
     *
     * @param value
     * @return
     */
    public static boolean isCallBox(String value) {
        return CALLBOX.name().equals(value);
    }

    /**
     * 极速借款三期
     *
     * @param sceneEnum
     * @return
     */
    public static boolean isConvenientLendV3(LendSchemeSceneEnum sceneEnum) {
        if (null == sceneEnum) {
            return false;
        }
        return REPAY_RESULT_PAGE.name().equals(sceneEnum.name()) || CREDIT_LIMIT_PAGE.name().equals(sceneEnum.name());
    }

    /**
     * 是否是还款结果页入口
     *
     * @param value
     * @return
     */
    public static boolean isRepayResultPage(String value) {
        return REPAY_RESULT_PAGE.name().equals(value);
    }

    /**
     * 是否是提额页入口
     *
     * @param value
     * @return
     */
    public static boolean isCreditLimitPage(String value) {
        return CREDIT_LIMIT_PAGE.name().equals(value);
    }
}
