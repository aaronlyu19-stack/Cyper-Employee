package cn.caijiajia.hbloandeal.common.constants;

public class ErrorResponseConstants {

    public static final int MONEY_MUST_WHOLE_HUNDRED_CODE = 9030;
    public static final String MONEY_MUST_WHOLE_HUNDRED_MSG = "根据合作方要求，借款金额必须整百";

    public static final int CONF_PLUS_NULL_CODE = 10086;
    public static final String CONF_PLUS_NULL_MSG = "confPlus为空";

    public static final int V_CODE_SENCE_ERRPR_CODE = 10087;
    public static final String V_CODE_SENCE_ERRPR_MSG = "验证动码场景出错";

    public static final int VERIFY_OVER_PAYMENT_AMOUNT_ERROR_CODE = 10088;
    public static final String VERIFY_OVER_PAYMENT_AMOUNT_ERROR_MSG = "提现金额与溢缴款剩余金额不一致";

    public static final int VERIFY_OVER_PAYMENT_DEBIT_CARD_ERROR_CODE = 10089;
    public static final String VERIFY_OVER_PAYMENT_DEBIT_CARD_ERROR_MSG = "提现储蓄卡和已绑定卡不一致";

    public static final int GET_USERCARD_DEFAULT_CARD_FAILED_CODE = 11001;
    public static final String GET_USERCARD_DEFAULT_CARD_FAILED_MSG = "获取用户卡信息默认卡Id异常:";

    public static final int ENJOY_PAY_BILL_CYCLE_CHECK_FAILED_CODE = 11002;
    public static final String ENJOY_PAY_BILL_CYCLE_CHECK_FAILED_MSG = "请前往应用市场升级App至最新版本后进行还款";

    public static final Integer USER_IDCAR_INFO_NOT_EXIST_ERROR_CODE = 11003;
    public static final String USER_IDCAR_INFO_NOT_EXIST_ERROR_MSG = "用户个人身份信息不存在";

    public static final Integer CARD_DEAL_ERR_CODE = 11004;
    public static final String CARD_DEAL_ERR_MSG = "卡信息处理中，请稍后重试";

    public static final Integer CARD_PAGE_LOADING_ERR_CODE = 11005;
    public static final String CARD_PAGE_LOADING_ERR_MSG = "加载失败，请稍后重试";

    public static final Integer CARD_DEFAULT_SET_ERR_CODE = 11006;
    public static final String CARD_DEFAULT_SET_ERR_MSG = "默认还款卡设置失败，请稍后重试";

    public static final String LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_CODE = "102014087";

    public static final String CONVENIENT_SUBMIT_ERROR_CODE = "11003";

    public static final String LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V1_CODE = "102014088";

    public static final String CONVENIENT_LEND_LEND_SUBMIT_BLOCK_ERROR_CODE = "11004";

    public static final String CONVENIENT_LEND_LEND_SUBMIT_SUPPLEMENT_ERROR_CODE = "11005";

    public static final String LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V2_CODE = "102014089";

}
