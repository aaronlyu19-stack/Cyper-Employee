package cn.caijiajia.lendengine.common.constant;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 16:15
 * @Description:
 */
public class LEConstants {

    public static final String SECRET_KEY = "loanSecret";
    public static final String SYSTEM = "lendengine";
    public static final String URL_LEND_APPLY = "/lend/apply";
    //输入项空取值
    public static final String INPUT_EMPTY = "EMPTY";
    //输入项获取异常取值
    public static final String INPUT_EX = "EX";



    public static final String GRAYED = "GRAYED";
    public static final String ELIGIBLY = "ELIGIBLY";
    public static final String DEFAULT = "DEFAULT";
    public static final String STAGE = "STAGE";

    //会查出INTEREST，INTEREST_FREE，INTEREST_OFF类型的可用的优惠券
    public static final String COUPON_GROUP_INTEREST="INTEREST";

    public static final String STAGE_CHANGED = "STAGE_CHANGED";

    public static final String COUPON_CHANGED = "COUPON_CHANGED";

    public static final String CARD_CHANGED = "CARD_CHANGED";

    public static final String REPAYMENTWAY_CHANGED = "REPAYMENTWAY_CHANGED";

    public static final String LEND_AMOUNT_CHANGED = "LEND_AMOUNT_CHANGED";

    public static final String ALL_FINISH_ANYONE_SUCCESS = "ALL_FINISH_ANYONE_SUCCESS";

    public static final String LEND_IS_SPLIT = "1";

    public static final String SPLIT_FAILED_REASON_STAGE = "分期无交集";

    public static final String SPLIT_FAILED_REASON_CARD = "银行卡无交集";

    public static final String SPLIT_FAILED_REASON_CARD_NULL = "获取客户还呗卡信息为空";

    public static final String SPLIT_FAILED_REASON_ACCOUNT = "账户类型不一致";

    public static final String LEND_HOLD_STATUS = "1";

    public static final String STRING_TRUE = "true";

    public static final String STRING_FALSE = "false";

    public static final String STRING_ASSET_REROUTE_RESULT_T = "T";

    public static final String SEND_DOCKING_TIME = "sendDockingTime";

    public static final String CONFIG_DATE_PERIOD_STATUS = "1";

    public static final String LEND_CONFIG_BY_MOKA = "moka";

    public static final String LEND_CONFIG_BY_COMMAND = "commandcenter";

    public static final String LEND_FUSE_CONFIG_NAME = "FUSE";

    public static final String LEND_HOLD_CONFIG_NAME = "HOLD";

    public static final String CONFIG_WENA_INPUT_CONF_KEY = "lendengine_wena_input_config";
    public static final String CONFIG_CUSTOM_INPUT_CONF_KEY = "lendengine_custom_input_config";
    public static final String CONFIG_SEAMLESS_INPUT_CONF_KEY = "lendengine_seamless_input_config";

    public static final String CNT_ONLY_LENDING_AMOUNT_BANK = "cnt_only_lending_amount_bank";
    public static final String CNT_TOTAL_SUCCESS_LENT_BANK = "cnt_total_success_lent_bank";
    public static final String CNT_ONLY_LENDING_CNT_BANK = "cnt_only_lending_cn_bank";


    /**
     * LE存储风控审核交易码key
     */
    public static final String LE_STORE_RISK_AUDIT_TE_FLAG_KEY = "teFlag";

    public static final String LE_DISTRIBUTED_LOCK_KEY = "LENDENGINE:ENJOYPAYLOCK";

}
