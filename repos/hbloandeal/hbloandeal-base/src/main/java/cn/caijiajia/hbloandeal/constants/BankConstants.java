package cn.caijiajia.hbloandeal.constants;

/**
 * Created by Terry on 2019/6/18.
 */
public final class BankConstants {
    // 只限于对资方做特殊逻辑时,才需要在此加上对应的银行code
    public static final String BOSC = "BOSC";
    public static final String SELF = "SELF";
    public static final String HFB = "HFB";
    public static final String FOCUS_LOAN = "FOCUS_LOAN";
    public static final String QIHU_360 = "QIHU360";
    public static final String BQD = "BQD";
    public static final String TCQZC = "TCQZC";
    /**
     * 默认资方名
     */
    public static final String DEFAULT_BANK_NAME = "default";

    public static final String LEND_LIMIT_AVAILABLE_AMOUNT_KEY = "lend_limit_available_amount_key_%s";

    private BankConstants() {
    }
}