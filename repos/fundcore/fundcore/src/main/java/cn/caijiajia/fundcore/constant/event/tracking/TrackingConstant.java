package cn.caijiajia.fundcore.constant.event.tracking;

/**
 * 埋点常量类
 *
 * @author huanghonggui
 * @date 2024/09/18
 */
public class TrackingConstant {

    /**
     * 默认版本号
     */
    public static final int EVENT_VERSION_DEFAULT = 1;
    /**
     * 借款试算失败 biz_action
     */
    public static final String BIZ_ACTION_CODE_LEND_TRIAL = "credit_loan_trial_submit";

    /**
     * 绑卡协议签约申请失败biz_action
     */
    public static final String BIZ_ACTION_CODE_BIND_CARD_CONTRACT_SIGN_APPLY = "payment_bindcard_contractsign_applySubmit";

    /**
     * 绑卡签约码验证失败biz_action
     */
    public static final String BIZ_ACTION_PAYMENT_BIND_CARD_SIGN_CODE_VERIFY = "payment_bindcard_signcode_verify";

    /**
     * 轻资产撞库埋点event_code
     */
    public static final String EVENT_CODE = "trade_server_credit_access_apply";

    /**
     * 轻资产撞库埋点biz_action_code
     */
    public static final String BIZ_ACTION_CODE = "trade_fundcore_credit_access_apply";

    /**
     * 轻资产权益试算event_code
     */
    public static final String LIGHT_ACCESS_EQUITY_TRIAL_EVENT_CODE = "trade_server_light_equity_trial";

    /**
     * 轻资产权益试算biz_action_code
     */
    public static final String LIGHT_ACCESS_EQUITY_TRIAL_BIZ_ACTION_CODE = "trade_fundcore_light_equity_trial";

    /**
     * 借款前调额结果埋点event_code
     */
    public static final String ADJUST_WHILE_LENDING_RESULT_EVENT_CODE = "trade_server_adjust_while_lending_result";

    /**
     * 借款前调额结果埋点biz_action_code
     */
    public static final String ADJUST_WHILE_LENDING_RESULT_BIZ_ACTION_CODE = "trade_fundcore_adjust_while_lending_result";



}
