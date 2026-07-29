package cn.caijiajia.hbloandeal.common.constant;

public class ErrorResponseConstants {

    public static final int GET_ORDER_FROM_BANKGATEWAY_ERR_CODE = 1001;
    public static final String GET_ORDER_FROM_BANKGATEWAY_ERR_MSG = "外部系统异常，请您升级到最新版本后查看，谢谢";

    public static final int GET_ENJOY_PAY_BILL_ERR_CODE = 1002;
    public static final String GET_ENJOY_PAY_BILL_ERR_MSG = "获取还享花账单信息失败，请稍后重试";

    public static final int VERIFY_VCODE_FAIL_CODE = 1003;
    public static final String VERIFY_VCODE_FAIL_MSG = "动码验证失败";

    public static final int JOB_INTERUPPED_CODE = 8924;
    public static final String JOB_INTERRUPTED_MESSAGE = "线程中断";

    public static final int REPAY_NOT_IN_TERM_CODE = 8428;
    public static final String REPAY_NOT_IN_TERM_MSG = "请按顺序还款，如有分期计划在还款中状态，请稍后再试。";

    public static final int CANT_FIND_STAGE_ORDER_CODE = 8429;
    public static final String CANT_FIND_STAGE_ORDER_MSG = "没有找到分期订单";

    public static final int BUSINESS_TYPE_ACCOUNT_NOT_EXISTS_CODE = 8429;
    public static final String BUSINESS_TYPE_ACCOUNT_NOT_EXISTS_MESSAGE = "%s帐户不存在";

    public static final int REPAY_STATUS_ERROR_CODE = 8437;
    public static final String REPAY_STATUS_ERROR_MSG = "请按顺序还款，如有分期计划在还款中状态，请稍后再试。";

    public static final int REPAY_AMOUNT_DIFFERENT_CODE = 8911;
    public static final String REPAY_AMOUNT_DIFFERENT_MSG = "请重新确认还款金额";

    public static final int STAGE_PLAN_NOT_EXIST_CODE = 8962;
    public static final String STAGE_PLAN_NOT_EXIST_MSG = "分期计划不存在";

    public static final int STAGE_ORDER_NOT_EXIST_CODE = 8965;
    public static final String STAGE_ORDER_NOT_EXIST_MSG = "订单不存在";

    public static final String RECEIVE_NULL_MSG = "接收消息内容错误:";
    public static final int GOODS_ORDER_ALREADY_CREATED_CODE = 8419;

    public static final int CHARSET_ERROR_CODE = 8967;
    public static final String CHARSET_ERROR_MSG = "图片处理失败,请稍后再试";

    public static final int FACE_IDENTIFY_ERROR_CODE = 8968;
    public static final String FACE_IDENTIFY_ERROR_MSG = "人脸识别失败，请重新再试";

    public static final int STAGE_ORDER_ID_LIST_NOT_NULL_CODE = 8969;
    public static final String STAGE_ORDER_ID_LIST_NOT_NULL_MSG = "请选择需要还款的分期计划";

    public static final int DARK_PERIOD_CODE = 9002; //黑暗期

    public static final int PRE_LOAN_ORDER_NO_EMPTY_CODE = 9005;
    public static final String PRE_LOAN_ORDER_NO_EMPTY_MSG = "未查询到预借款信息";

    public static final int PRE_LOAN_ORDER_EXIST_CODE = 9006;
    public static final String PRE_LOAN_ORDER_EXIST_MSG = "不能重复提交借款";

    public static final int MULTIPLE_LOAN_BANK_ERROR_CODE = 9050;
    public static final String MULTIPLE_LOAN_BANK_ERROR_MSG = "因放款方不同，无法同时还款";

    public static final int REPAY_PIPELINE_INSERT_ERROR_CODE = 8978;
    public static final String REPAY_PIPELINE_INSERT_ERROR_MSG = "由于系统原因还款失败。请稍后再试！";

    public static final int CANNOT_EARLY_REPAY_ERROR_CODE = 9306;
    public static final String CANNOT_EARLY_REPAY_ERROR_MSG = "部分放款机构暂不支持提前结清，请到期后还款";

    public static final int CANNOT_REPAY_ERROR_CODE = 9307;
    public static final String CANNOT_REPAY_ERROR_MSG = "放款合作方会在到期日进行自动扣款，请保持银行卡资金充足";

    public static final int REPAY_LIMIT_CODE = 9501;

    public static final int EXCEED_REPAY_CODE = 9502;
    public static final String EXCEED_REPAY_MSG = "放款合作方不支持逾期还款";

    public static final int EXCEED_REPAY_FIRST_CODE = 9503;
    public static final String EXCEED_REPAY_FIRST_MSG = "根据放款合作方要求，请先还清逾期款项";

    public static final int EARLY_CLEAR_CODE = 9504;
    public static final String EARLY_CLEAR_MSG = "放款合作方不支持提前结清,请到期后还款";

    public static final int EARLY_REPAY_CODE = 9505;
    public static final String EARLY_REPAY_MSG = "放款合作方不支持提前还款，请到期后还款";

    public static final int EXPIRE_REPAY_CODE = 9506;
    public static final String EXPIRE_REPAY_MSG = "放款合作方不支持到期还款，将在到期日进行自动扣款，请保持银行卡资金充足";

    public static final int SOLD_CODE = 9507;
    public static final String SOLD_MSG = "核销订单不支持还款，如有疑问请联系客服";

    public static final int REPAY_THIRD_PAYING_CODE = 9508;
    public static final String REPAY_THIRD_PAYING_MSG = "您的还款交易正在处理中，稍后可以通过“还款记录”查询结果～";

    public static final int ENJOY_PAY_CHECK_ERROR = 9509;
    public static final String ENJOY_PAY_CHECK_ERROR_MSG = "还享花暂不支持与其他产品同时还款，请重新选择账单";

    public static final int ENJOY_PAY_EXCEED_CHECK_ERROR = 9510;
    public static final String ENJOY_PAY_EXCEED_CHECK_ERROR_MSG = "抱歉，请先将逾期账单还清后再行还款";

    public static final int REPAY_ANY_REPAY_ERROR_CODE = 9516;
    public static final String REPAY_ANY_REPAY_ERROR_MSG = "本笔账单不支持部分提前还款，您可选择提前还本期或提前还全额";


    public static final int CUSTOMER_AUDIT_TIP_CODE = 1104;
    public static final String CUSTOMER_AUDIT_TIP_MSG = "客服审核处理中";

    public static final int HAS_NO_CREDIT_CARD_ID_CODE = 1201;
    public static final String HAS_NO_CREDIT_CARD_ID_MSG = "您的信用卡未添加";

    public static final int HAS_NO_DEBIT_CARD_ID_CODE = 1202;
    public static final String HAS_NO_DEBIT_CARD_ID_MSG = "您的储蓄卡未添加";

    public static final int CAN_NOT_FIND_CARD_CODE = 1203;
    public static final String CAN_NOT_FIND_CARD_MSG = "您的银行卡存在异常。请尝试重新换绑卡。";

    public static final int SIGN_SEND_ERR_CODE = 1204;
    public static final String SIGN_SEND_ERR_MSG = "尝试协议支付绑卡失败";

    public static final int SIGN_VERIFY_ERR_CODE = 1205;
    public static final String SIGN_VERIFY_ERR_MSG = "签约动码验证失败";

    public static final int USER_LEND_LIMIT_ERROR_CODE = 9521;
    public static final String USER_LEND_LIMIT_ERROR_MSG = "用户借款限流";

    public static final int STAGE_PLAN_NOT_CHECK_CODE = 9527;
    public static final String STAGE_PLAN_NOT_CHECK_MSG = "请选择需要还款的分期";

    public static final int USER_LEND_AMOUNT_ERROR_CODE = 9522;
    public static final String USER_LEND_AMOUNT_ERROR_MSG = "您输入的金额需在%s~%s范围内，请重新输入";

    public static final int LEND_AVAILABLE_CACHE_ERROR_CODE = 9523;
    public static final String LEND_AVAILABLE_CACHE_ERROR_MSG = "您发呆的时间太长了，请返回首页";

    public static final int ONLY_SUPPORT_WECHAT_ERROR_CODE = 9524;
    public static final String ONLY_SUPPORT_WECHAT_ERROR_MSG = "请使用储蓄卡或微信还款";

    public static final int REPAY_CHECK_ERROR_CODE = 9529;
    //黑暗期固定code
    public static final int REPAY_CHECK_DUCK_PERIOD_ERROR_CODE = 150001;
    public static final String REPAY_CHECK_ERROR_MSG = "您选择的还款分期当前不可还";

    public static final int PRE_LOAN_CARD_INVALID_ERROR_CODE = 9522;
    public static final String PRE_LOAN_CARD_INVALID_ERROR_MSG = "还款卡已失效，请重新绑卡";

    public static final int PRE_LOAN_CARD_UNREAL_NAME_ERROR_CODE = 9523;
    public static final String PRE_LOAN_CARD_UNREAL_NAME_ERROR_MSG = "卡片未实名";

    public static final int PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR_CODE = 9524;
    public static final String PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR_MSG = "参数错误，请修改参数后重试";
    ;

    public static final int PRE_LOAN_ASSET_EMPTY_CODE = 9526;
    public static final String PRE_LOAN_ASSET_EMPTY_MSG = "没有可用的资方";

    public static final int HEAVY_ASSET_REJECTED_CODE = 9528;
    public static final String HEAVY_ASSET_REJECTED_MSG = "用户重资产被拒";

    public static final int USER_TO_LIGHT_FAILURE_CODE = 9531;
    public static final String USER_TO_LIGHT_FAILURE_MSG = "用户转轻资产失败";

    public static final int USER_LEND_MIN_AMOUNT_ERROR_CODE = 9532;
    public static final String USER_LEND_MIN_AMOUNT_ERROR_MSG = "本次最低借款金额为%s";

    public static final int PARAM_ERROR_CODE = 9533;
    public static final String PARAM_ERROR_MSG = "%s不能为空";

    public static final int USER_NOT_EXIST_ERROR_CODE = 9534;
    public static final String USER_NOT_EXIST_ERROR_MSG = "用户不存在";

    public static final int COUPON_ID_ERROR_CODE = 9533;
    public static final String COUPON_ID_ERROR_MSG = "无效的优惠券";

    public static final int LOAD_REPAY_TIMEOUT_CODE = 9535;
    public static final String LOAD_REPAY_TIMEOUT_MSG = "还款信息加载失败，请稍后重试";

    public static final int REPAY_CONFIRM_EXIST_CODE = 9536;
    public static final String REPAY_CONFIRM_EXIST_MSG = "该笔还款已经提交，请勿重复提交";

    public static final int SELECT_REPAY_CARD_CODE = 9601;
    public static final String SELECT_REPAY_CARD_MSG = "请先选择一张银行卡";

    public static final int MAXLEND_LESS_THAN_MINLEND_CODE = 9602;
    public static final String MAXLEND_LESS_THAN_MINLEND_MSG = "本次最低借款%s元，您的可用额度不足，请还款后重试";

    public static final int CANT_FIND_LEND_PRODUCT_CODE = 9603;
    public static final String CANT_FIND_LEND_PRODUCT_MSG = "抱歉，未能成功匹配到合适的借款产品，建议您更改借款金额，还款方式或期数，提高匹配借款产品成功率";

    public static final int MANUAL_REPAY_FAILED_CODE = 9604;
    public static final String MANUAL_REPAY_FAILED_MSG = "还款失败，请稍后重试";


    public static final int PACK_REPAY_CACHE_ERROR_CODE = 9605;
    public static final String PACK_REPAY_CACHE_ERROR_MSG = "您发呆的时间太长了，请重新选择分期进行还款";

    public static final int WECHAT_REPAY_ERROR_CODE = 9606;
    public static final String WECHAT_REPAY_ERROR_MSG = "微信还款失败，请稍后重试";

    public static final int ENJOY_PAY_QRCODE_PAY_CHECK_ERROR_CODE = 9607;
    public static final String ENJOY_PAY_QRCODE_PAY_CHECK_ERROR_MSG = "网络异常，请重试";

    public static final int REPAY_TRIAL_ERROR_CODE = 9608;
    public static final String REPAY_TRIAL_ERROR_MSG = "还款试算失败，请稍后重试";

    public static final int ENJOY_PAY_BILL_ERROR = 9513;
    public static final String ENJOY_PAY_BILL_ERROR_MSG = "还享花账单状态加载失败，请稍后重试~";

    public static final int ENJOY_PAY_OPEN_ACCOUNT_CARDID_NULL_ERROR = 9514;
    public static final String ENJOY_PAY_OPEN_ACCOUNT_CARDID_NULL_ERROR_MSG = "储蓄卡不能为空";

    public static final int CUSTOMER_MISS_CODE = 9419;
    public static final String CUSTOMER_MISS_MSG = "客户不存在";

    public static final int H5_GET_LIGHT_CHANNEL_LIST_ERROR = 9515;
    public static final String H5_GET_LIGHT_CHANNEL_LIST_ERROR_MSG = "h5获取轻资产送审渠道为空";


    public static final int LEND_MAXAMOUNT_INTERCEPT_CODE = 9516;

    public static final int TRADEORDER_LIGHT_ASSETS_DOWNGRADING_CODE = 9420;
    public static final String TRADEORDER_LIGHT_ASSETS_DOWNGRADING_MSG = "tradeOrder获取轻资产降级";

    public static final int ENJOY_PAY_OPEN_ACCOUNT_SEQNO_NULL_ERROR = 9517;
    public static final String ENJOY_PAY_OPEN_ACCOUNT_SEQNO_NULL_ERROR_MSG = "请输入验证码";

    public static final int ENJOY_PAY_TRADE_STAGE_REPAY_ERROR = 9518;
    public static final String ENJOY_PAY_TRADE_STAGE_REPAY_ERROR_MSG = "抱歉，暂不支持多个账单还款，请选择最早的账单或全部账单进行还款";

    public static final int ENJOY_PAY_SKIP_CYCLE_REPAY_ERROR_CODE = 9519;
    public static final String ENJOY_PAY_SKIP_CYCLE_REPAY_ERROR_MSG = "抱歉，暂不支持跨期还款，请选择最早的账单进行还款";

    public static final int LEND_AMOUNT_ERROR_CODE = 9520;
    public static final String LEND_AMOUNT_ERROR_MSG = "您的可用额度不足，请还款后重试";

    public static final int MSXF_LEND_SUBMIT_ACCOUNT_ERROR_CORDE = 9520;

    public static final int REPAY_BY_ORDER_CHECK_ERROR_CODE = 9530;
    public static final String REPAY_BY_ORDER_CHECK_ERROR_MSG = "仅支持逐笔还款";

    public static final int REPAY_BY_ORDER_PACK_CHECK_ERROR_CODE = 5087;

    public static final int LEND_CONFIRM_TRADE_ORDER_ERROR_CODE = 9540;
    public static final String LEND_CONFIRM_TRADE_ORDER_ERROR_MSG = "抱歉，您的借款提交过于频繁，请1分钟后再发起借款。";

    public static final int REPAY_V2_VCODE_BLANK_ERROR_CODE = 9550;
    public static final String REPAY_V2_VCODE_BLANK_ERROR_MSG = "请重新获取验证码";

    public static final int ENJOY_PAY_PAYING_REPAY_ERROR_CODE = 9541;
    public static final String ENJOY_PAY_PAYING_REPAY_ERROR_MSG = "还款处理中，请勿重复操作";

    public static final int SETTLE_CERTIFICATE_SEND_ERROR_CODE = 9550;
    public static final String SETTLE_CERTIFICATE_SEND_ERROR_MSG = "发送结清证明凭证失败";

    public static final int VERIFY_VCODE_FAIL_UNKNOWN_CODE = 9551;
    public static final String VERIFY_VCODE_FAIL_UNKNOWN_MSG = "未知原因验证失败，您可尝试检查输入信息是否匹配后再试，或联系客服处理";

    public static final int MAGIC_QUERY_RESP_EXCEPTION_CODE = 9552;
    public static final String MAGIC_QUERY_RESP_EXCEPTION_MSG = "魔方输入项查询返回异常";

    public static final int SPARKING_EXECUTE_FAILED_ERROR_CODE = 9553;
    public static final String SPARKING_EXECUTE_FAILED_ERROR_MSG = "sparing执行失败";

    /**
     * 轻资产提额降息无资方可用异常码
     */
    public static final int LIGHT_LEND_COUPON_MARKET = 9554;

    public static final int LIGHT_BANK_NULL_ERROR_CODE = 9555;
    public static final String LIGHT_BANK_NULL_ERROR_MESSAGE = "抱歉，暂无可用资方，请稍后重试";


    public static final int GET_H5_BILL_ERR_CODE = 9556;
    public static final String GET_H5_BILL_ERR_MSG = "获取账单信息失败，请稍后重试";

    public static final int GET_H5_USER_REJECT_CODE = 9557;
    public static final String GET_H5_USER_REJECT_MSG = "请先完成额度申请，再来借款";

    public static final int NOT_FOUND_ORDER_ERROR_CODE = 9558;
    public static final String NOT_FOUND_ORDER_ERROR_MSG = "未找到该订单信息";

    public static final int H5_LEND_CONFIRM_ERROR_CODE = 9559;
    public static final String H5_LEND_CONFIRM_ERROR_MSG = "抱歉，您的借款提交失败，请重新发起。";

    public static final int H5_LEND_CONFIRM_SUBMIT_ERROR_CODE = 9560;
    public static final String H5_LEND_CONFIRM_SUBMIT_ERROR_MSG = "抱歉，您的借款提交失败，请重新提交。";

    public static final int PRE_LEND_LEND_MATCH_ERROR_CODE = 9562;
    public static final String PRE_LEND_LEND_MATCH_ERROR_MSG = "抱歉，系统在开小差，请稍后重试";

    public static final int LEND_EVIDENCE_ERROR_CODE = 9561;
    public static final String LEND_EVIDENCE_ERROR_MSG = "抱歉，当前订单借款凭证提交过多，请明天再进行重试";
    public static final int SEND_VCODE_FAIL_CODE = 202202231;
    public static final String SEND_VCODE_FAIL_MSG = "动码发送失败";

    public static final int PRE_LOAN_DENIED_ERROR_CODE = 9563;
    public static final String PRE_LOAN_DENIED_ERROR_MESSAGE = "预借款审核被拒，放款流程终止";

    public static final int PRE_LOAN_NOT_ACCEPTED_ERROR_CODE = 9564;
    public static final String PRE_LOAN_NOT_ACCEPTED_ERROR_MESSAGE = "预借款审核未通过，放款流程终止";

    public static final int PRE_LOAN_SYSTEM_ERROR_CODE = 9565;
    public static final String PRE_LOAN_SYSTEM_ERROR_MESSAGE = "预借款系统异常，放款流程终止";

    public static final int PRE_LOAN_CARD_UNBIND_ERROR_CODE = 9566;
    public static final String PRE_LOAN_CARD_UNBIND_ERROR_MESSAGE = "预借款放款流程卡已经解绑，放款流程终止";

    public static final int RATE_MORE_THAN_ERROR_CODE = 9567;

    public static final int LEND_OPERATION_PARAM_CHECK_ONLY_UID_ERROR_CODE = 9568;
    public static final String LEND_OPERATION_PARAM_CHECK_ONLY_UID_ERROR_MSG = "参数校验异常:不能只传uid,建议加上时间差或者订单号组合查询";

    public static final int LEND_OPERATION_PARAM_CHECK_ONLY_DAY_ERROR_CODE = 9569;
    public static final String LEND_OPERATION_PARAM_CHECK_ONLY_DAY_ERROR_MSG = "参数校验异常:不能只传时间范围,建议加上uid或者借款生命周期组合查询";

    public static final int LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_ERROR_CODE = 9570;
    public static final String LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_ERROR_MSG = "参数校验异常:不能只传订单号,需要加上uid组合查询";

    public static final int LEND_OPERATION_PARAM_CHECK_TIME_DIFF_ERROR_CODE = 9571;
    public static final String LEND_OPERATION_PARAM_CHECK_TIME_DIFF_ERROR_MSG = "参数校验异常:时间差超过15天";

    public static final int LEND_OPERATION_PARAM_CHECK_TIME_SEQUENCE_ERROR_CODE = 9572;
    public static final String LEND_OPERATION_PARAM_CHECK_TIME_SEQUENCE_ERROR_MSG = "参数校验异常:起始时间不能大于结束时间";

    public static final int LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_TIME_ERROR_CODE = 9573;
    public static final String LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_TIME_ERROR_MSG = "参数校验异常:订单号需要和uid组合查询";

    public static final int LEND_OPERATION_PROCESS_CHECK_PRE_LOAN_ERROR_CODE = 9574;
    public static final String END_OPERATION_PROCESS_CHECK_PRE_LOAN_ERROR_MSG = "该借款为预借款，暂时不支持查询";

    public static final int USER_APPLY_INFO_NOT_EXIST_CODE = 9578;
    public static final String USER_APPLY_INFO_NOT_EXIST_MSG = "用户信息不存在";

    public static final int SELECTED_SETTLE_CERT_ORDERS_IS_EMPTY_CODE = 9579;
    public static final String SELECTED_SETTLE_CERT_ORDERS_IS_EMPTY_MSG = "选择开具证明的订单列表为空，请重新选择后提交";

    public static final int EMAIL_STYLE_ERROR_CODE = 9580;
    public static final String EMAIL_STYLE_ERROR_MSG = "您的邮箱格式有误，请您修改成正确的邮箱地址";

    public static final int SETTLE_CERT_ORDERS_ISSUE_SUBMIT_ERR_CODE = 9581;
    public static final String SETTLE_CERT_ORDERS_ISSUE_SUBMIT_ERR_MSG = "证明开具提交失败，请稍后重试";

    public static final int SETTLE_CERT_ISSUE_TIMES_MAX_TIMES_LIMIT_CODE = 9582;
    public static final String SETTLE_CERT_ISSUE_TIMES_MAX_TIMES_LIMIT_MSG = "当天申请开具次数已达上限";

    public static final int FLEXIBLE_REPAY_WITH_OTHER_ORDER_ERROR_CODE = 9575;

    public static final int REPAY_CHECK_MIN_AMOUNT_ERROR_CODE = 9576;

    public static final int REPAY_CHECK_MAX_AMOUNT_ERROR_CODE = 9577;

    public static final int UNCOOPERATIVE_ASSET_ERROR_CODE = 300002;

    public static final int API_REFLOW_NEED_LIVENESS_CODE = 300001;

    public static final String API_REFLOW_NEED_LIVENESS_MSG = "需要人脸比对确认身份";

    public static final int LEND_MATCH_TIME_OUT_ERROR_CODE = 66000;
    public static final String LEND_MATCH_TIME_OUT_ERROR_MSG = "网络繁忙，请检查您的网络设置并稍后重试。";

    public static final int LEND_QUERY_CARD_ERROR_CODE = 66001;
    public static final String LEND_QUERY_CARD_ERROR_MSG = "网络繁忙，请稍后重试。";

    public static final int LIVENESS_FAILED_CODE = 9901;
    public static final String LIVENESS_FAILED_MSG = "人脸比对失败";

    public static final int LOAN_LIST_NOT_FOUND = 9902;
    public static final String LOAN_LIST_NOT_FOUND_MSG = "还款信息未找到";

    public static final int NEGOTIATE_LIST_NOT_FOUND = 9903;
    public static final String NEGOTIATE_LIST_NOT_FOUND_MSG = "协商还款计划未生成,请稍后再试";

    public static final int CONTRACT_LIST_NOT_FOUND = 9904;
    public static final String CONTRACT_LIST_NOT_FOUND_MSG = "获取协议列表失败,请稍后再试";

    public static final int CONTRACT_CONTENT_NOT_FOUND = 9905;
    public static final String CONTRACT_CONTENT_NOT_FOUND_MSG = "获取协商还款协议内容失败,请稍后再试";

    public static final int NEGOTIATE_REPAY_TRIAL_ERROR_CODE = 9906;
    public static final String NEGOTIATE_REPAY_TRIAL_ERROR_CODE_MSG = "协商还款试算失败，请稍后重试";

    public static final int LEND_ORDER_DETAILS_QUERY_ERR_CODE = 9907;
    public static final String LEND_ORDER_DETAILS_QUERY_ERR_MSG = "查询借款订单详情失败，请稍后再试";

    public static final int QUERY_STAGE_ORDER_DETAILS_ERR_CODE = 9908;
    public static final String QUERY_STAGE_ORDER_DETAILS_ERR_MSG = "查询借款订单详情失败，请稍后再试";

    public static final int SETTING_EVENT_CONF_QUERY_ERR_CODE = 9909;
    public static final String SETTING_EVENT_CONF_QUERY_ERR_MSG = "无可设置提醒的订单信息，请稍后再试";

    public static final int DONT_SUPPORT_SET_DEFAULT_CARD_ERROR_CODE = 9907;
    public static final String DONT_SUPPORT_SET_DEFAULT_CARD_ERROR_MSG = "该银行卡暂不支持设置为默认卡";

    public static final int NOT_SUPPORT_UNBIND_CARD_ERR_CODE = 8915;
    public static final String NOT_SUPPORT_UNBIND_CARD_ERR_MSG = "暂不支持解绑，请至少保留一张支持银行的银行卡";

    public static final int LIGHT_TRIAL_ERROR_CODE = 9101;
    public static final String LIGHT_TRIAL_ERROR_MSG = "轻资产试算异常";

    public static final String LIMIT_LESS_RE_ROUTE_SUCCESS_CODE = "900009";

    public static final String SCHEME_LIMIT_LESS_RE_ROUTE_EXCEPTION_MSG = "试算流程处理额度变更异常";

    public static final String BUILD_LIMIT_LESS_RE_ROUTE_EXCEPTION_MSG = "处理额度不足构建异常";

    public static final String LEND_AMOUNT_ROUTE_ERROR_LESS_AVAILABLE_CODE = "900010";

    public static final String LEND_LESS_AVAILABLE_CODE = "8429";

    public static final int ORDER_INFO_PRE_CHECK_ERR_CODE = 9999;

    public static final String HB_DS_INTERCEPT_DESC = "直销渠道拦截";

    public static final int HB_DS_INTERCEPT_CODE = 1760217;

    public static final String HB_MAIN_INTERCEPT_DESC = "非借款4.0渠道拦截";

    public static final int HB_MAIN_INTERCEPT_CODE = 1760216;


    public static final int LEND_DETAILS_GET_REPAY_LOG_ERR_CODE = 1760219;
    public static final String LEND_DETAILS_GET_REPAY_LOG_ERR_MSG = "查询失败，请稍后重试";


    public static final int SYSTEM_ERROR_CODE = 1760220;
    public static final String SYSTEM_ERROR_MSG = "系统异常，请稍后重试";

    public static final int CARD_DETAILS_QUERY_ERROR_CODE = 1760221;
    public static final String CARD_DETAILS_QUERY_ERROR_MSG = "银行卡详情查询异常，请稍后重试";

    // ==================== 出让订单还款 ====================

    public static final int SOLD_ORDER_SYSTEM_BUSY_CODE = 1760230;
    public static final String SOLD_ORDER_SYSTEM_BUSY_MSG = "系统繁忙，请稍后重试";

    public static final int SOLD_ORDER_SELECT_CARD_CODE = 1760231;
    public static final String SOLD_ORDER_SELECT_CARD_MSG = "请选择银行卡";

    public static final int SOLD_ORDER_EXCEED_MAX_AMOUNT_CODE = 1760232;
    public static final String SOLD_ORDER_EXCEED_MAX_AMOUNT_MSG = "还款金额超过最大可还金额";

    public static final int SOLD_ORDER_SOLD_TO_CODE_EMPTY_CODE = 1760233;
    public static final String SOLD_ORDER_SOLD_TO_CODE_EMPTY_MSG = "系统繁忙，请重试";
}
