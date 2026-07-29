package cn.caijiajia.lendengine.common.constant;

import java.text.DecimalFormat;

/**
 * 预借款常量
 *
 * @author gyk
 * @date 2024/4/15 8:00 PM
 */
public class PreLoanConstant {

    public static final String DEFAULT_KEY = "default";

    public static final String LEND_ROUTE_TYPE_KEY = "lendRoutType";

    public static final String MIN_AMOUNT_KEY = "minAmount";

    public static final String MIN_AMOUNT_UNIT_KEY = "minAmountUnit";

    public static final String LEND_BUTTON_NAME_KEY = "submitButtonText";

    public static final String TRY_LEND_BUTTON_NAME = "tryLendButtonName";

    public static final String TRIAL_SCHEME_BUTTON_NAME = "trialSchemeButtonName";

    public static final String TRIAL_SCHEME_BUTTON_NO_SHOW_NAME = "noShowAgreementButtonName";

    public static final String STEP_TRY_LEND = "tryLend";

    public static final String STEP_TRIAL_SCHEME = "scheme";

    public static final String STEP_PRE_LEND = "submit";

    public static final String STEP_SURE_LEND = "sure";

    public static final String STAGE_TEXT = "%s个月";

    public static final DecimalFormat ANNUAL_DF = new DecimalFormat("0.00%");

    public static final DecimalFormat DAY_DF = new DecimalFormat("0.000%");

    public static final String DEFAULT_REPAY_STAGE_TIPS = "<font size=12 color='9A9DA0'>每期固定金额,提前还款须结清剩余费用</font>";

    public static final String LEND_PLAN_AGREEMENT_PROTOCOL_TRIGGER = "protocolTrigger";

    public static final String PRE_LEND_TEXT = "text";

    public static final String PRE_LEND_URL = "url";

    public static final String PRE_LEND_TITLE = "title";

    public static final String PRE_LEND_MENUS = "menus";

    public static final String RECORD_STEP_T0 = "预借款T0步";

    public static final String RECORD_STEP_TRY = "预借款第一步";

    public static final String RECORD_STEP_SCHEME = "预借款第二步";

    public static final String RECORD_STEP_SUBMIT = "预借款第三步";

    public static final String RECORD_STEP_SURE = "预借款第四步";

    public static final String PRE_LOAN_AUDITING_MESSAGE = "风险授信审核中";
    public static final String PRE_LOAN_AUDITING_CODE = "10061";

    public static final String PRE_LOAN_DENIED_MESSAGE = "风险授信拒绝，放款终止";
    public static final String PRE_LOAN_DENIED_CODE = "10062";

    public static final String PRE_LOAN_ACCEPTED_MESSAGE = "风险授信成功，放款中";
    public static final String PRE_LOAN_ACCEPTED_CODE = "10063";

    public static final String PRE_LOAN_LEND_SUCCESS_MESSAGE = "放款成功";
    public static final String PRE_LOAN_LEND_SUCCESS_CODE = "10064";

    public static final String PRE_LOAN_LEND_FAIL_MESSAGE = "放款失败";
    public static final String PRE_LOAN_LEND_FAIL_CODE = "10065";

    public static final String PRE_LOAN_LEND_FAIL_EXPIRE_MESSAGE = "预借款审核过期，放款失败";
    public static final String PRE_LOAN_LEND_FAIL_EXPIRE_CODE = "10066";

    public static final String PRE_LOAN_NOT_ROUTE_FAIL_MESSAGE = "未路由出资方，放款终止";
    public static final String PRE_LOAN_NOT_ROUTE_FAIL_CODE = "10067";

    public static final String PRE_LOAN_ROUTE_FAIL_MESSAGE = "路由资方异常，放款终止";
    public static final String PRE_LOAN_ROUTE_FAIL_CODE = "10068";

    public static final String PRE_LOAN_CONFIRM_FAIL_MESSAGE = "借款确认异常，放款终止";
    public static final String PRE_LOAN_CONFIRM_FAIL_CODE = "10069";

    public static final String PRE_LOAN_CARD_UNREAL_NAME_ERROR_MSG = "风险授信成功,卡片未实名放款终止";
    public static final String PRE_LOAN_CARD_UNREAL_NAME_ERROR_CODE = "10070";

    public static final String PRE_LOAN_SYSTEM_ERROR_MESSAGE = "预借款系统异常，放款流程终止";
    public static final String PRE_LOAN_SYSTEM_ERROR_CODE = "10071";

    public static final String PRE_LOAN_CARD_UNBIND_ERROR_CODE = "10072";
    public static final String PRE_LOAN_CARD_UNBIND_ERROR_MESSAGE = "预借款放款流程卡已经解绑，放款流程终止";

    public static final String PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_CODE = "10073";
    public static final String PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR = "预借款审核时效过长，超出缓存时间";

    public static final String PRE_LOAN_CONFIRM_PROCESS_ERROR = "预借款方案提交后-预借款提交异常";

    public static final String PRE_LOAN_ROUTE_PROCESS_ERROR = "预借款方案提交后-预借款路由异常";

    public static final String RECEIVE_NULL_MSG = "接收消息内容错误:";
    public static final int GOODS_ORDER_ALREADY_CREATED_CODE = 8419;
}
