package cn.caijiajia.hbloandeal.common.constants;

/**
 * @ClassName CommonConstants
 * @Author wangzhenbin
 * @Date 2019/3/20 11:17 AM
 * @Version 1.0
 **/
public class CommonConstants {
    public static final String PERCENTAGE = "%";

    public static final String SAVE_TRIAL_RESULT_KEY = "trial_result_";

    public static final int TRIAL_SUCCESS = 200;

    public static final String CURRENT_TRIAL_RESP = "current";
    public static final String LAST_TRIAL_RESP = "last";

    public static final String RE_ROUTE_TRIGGERED = "触发二次路由";

    public static final String DEFAULT_CONFIG = "default";

    public static final String SUPPLEMENT_SCENE = "LEND";

    public static final String DEFAULT_SUPPLIER = "SHANG_TANG";

    public static final String FACE_PHOTO_ST_PATH = "/face/photo/";

    public static final String ENCRYPT_FACE_PHOTO_ST = "encryptFacePhotoSt";

    /**
     * 不使用优惠券
     */
    public static final String NO_USE_COUPON = "0";

    //预借款第一步缓存业务类型loanLifeToken后缀
    public static final String SUF_BIZTYPE_CACHE = "_businessType";

    // 预借款生命周期KEY
    public static final String LOAN_LIFE_TOKEN_KEY = "loanLifeToken";

    /**
     * 借款环节保险请求参数KEY
     */
    public static final String INSURE_LEND_REQ_KEY = "insureLendReq";

    public static final String TRADE_ORDER_SUBMIT_VERSION = "Ve3.1.0";

    public static final String LAND_BANK_RATE_CASH_ORIGINFEERATE = "originFeeRate";

    public static final String LAND_BANK_RATE_CASH_LENDRATEIRR = "lendRateIRR";

    //借款优化-不使用优惠券富文本
    public static final String COUPON_NO_USE_CONTENT = "COUPON_NO_USE_CONTENT";

    //借款优化-借款用途富文本
    public static final String DEFAULT_LEND_PURPOSE_CONTENT = "DEFAULT_LEND_PURPOSE_CONTENT";

    //借款3.0-借款用途富文本
    public static final String LEND_V3_DEFAULT_LEND_PURPOSE_CONTENT = "LEND_V3_DEFAULT_LEND_PURPOSE_CONTENT";

    //借款优化-推荐分期富文本
    public static final String RECOMMEND_STAGE_CONTENT = "RECOMMEND_STAGE_CONTENT";

    //借款优化-推荐分期富文本
    public static final String RECOMMEND_STAGE_BUTTON_DESC = "RECOMMEND_STAGE_BUTTON_DESC";

    //借款优化-金额不符合提示
    public static final String LEND_AMOUNT_ERROR_MSG = "LEND_AMOUNT_ERROR_MSG";

    /**
     * 验卡流程对客报错话术规则统一
     */
    public static final String SEND_VERIFY_CODE_MSG = "SEND_VERIFY_CODE_MSG";

    public static final String DEFAULT = "DEFAULT";

    public static final String TIMES = "times";

    public static final Integer ONE = 1;
    /** 验签 **/
    public static final String SIGNATURE_VERIFICATION = "SHANGTANG_DATA_SIGNATURE_VERIFICATION";
    /** 商汤人脸图片签名 **/
    public static final String SIGNATURE = "signature";
    /** 活体数据 **/
    public static final String DATA_DIGEST = "data_digest";
    /** 是否使用换成 0：不使用 **/
    public static final Integer CACHE_DAY = 0;

    public static final String UID = "uid";

    public static final String QUOTE = "\"";

    public static final String LOCATION_CACHE_SWITCH = "locationCacheSwitch";

    public static final String LOCATION_CACHE_TIMEOUT = "locationCacheTimeout";

    public static final String SLASH = "/";

    public static final String BRACE_PARAM_PREFIX = "${";

    public static final String BRACE_PARAM_SUFFIX = "}";

    public static final String APP_LET_R_C = "weapp";

    public static final String LEND_EVIDENCE_PHOTO_PATH = "evidence/photo";

    public static final String NEW_BIND = "NEW_BIND";

    public static final String SET_PRI_REPAYCARD = "SET_PRI_REPAYCARD";

    public static String CODE_MSG_TYPE_CONFIRM = "confirmInfo";

    public static String CODE_MSG_TYPE_ALERT = "alertInfo";

    public static String APP_LET_ALERT_TITLE = "提示";

    public static String APP_LET_ALERT_MESSAGE = "抱歉，您当前额度不足，暂无法借款";

    public static final String SUPPLEMENT_MARRIAGE_REASON = "补充婚姻";

    public static final String SUPPLEMENT_COMPANY_REASON = "补充公司";

    public static final String SUPPLEMENT_INCOME_REASON = "补充收入";

    public static final String SUPPLEMENT_LOCATION_REASON = "补充借款居住地";

    public static final String SUPPLEMENT_OCCUPATION_REASON = "补充职业信息";

    public static final String SUPPLEMENT_EMAIL_REASON = "补充邮箱";

    public static final String LEND_PROCESS_VERSION_V4 = "4";

    public static final String SUPPLEMENT_ACADEMIC_REASON = "补充学历";

    public static final String LEND_PROCESS_VERSION_V5 = "5";

}
