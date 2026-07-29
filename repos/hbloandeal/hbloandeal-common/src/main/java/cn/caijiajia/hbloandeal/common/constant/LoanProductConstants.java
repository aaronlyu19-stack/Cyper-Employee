package cn.caijiajia.hbloandeal.common.constant;

/**
 * Created by roderickWang on 2/4/17.
 */
public class LoanProductConstants {

    public static final Integer MAX_LIMIT = 3000000;

    public static final String SECRET_KEY = "loanSecret";

    public static final String APP_PAY_BIZ_CODE = "CT_APP_PAY";
    public static final String WECHATPAY_BIZ_CODE = "WECHAT_PAY";
    public static final String EMPTY_UUID = "00000000-0000-0000-0000-000000000000";

    public static final Integer SYNC_LOG_TIMEOUT = 15000;

    public static final String SUBJECT = "还呗还享花订单";

    public static final String DEFAULT_LEND_FAIL_REASON = "综合评分不足";
    public static final String REPAY_CREDIT_BIZ_CODE = "REPAY_CREDIT";

    //恒丰开户接口
    public static final int EXAMINER_HFB_CREATE = 0;
    public static final int EXAMINER_HFB_CREDIT = 2;

    public static final String AUTO_AUDIT_STRING_YES = "4";

    //验卡不过异常
    public static final Integer VALIDATION_ERROR_CODE = 8306;
    public static final String HENGFENG_H5_PWD_TYPE = "1";
    public static final String HENGFENG_SUCCESS = "00000";
    public static final String TIME_OUT_CREATE_E_ACCOUNT = "CREATE_E_ACCOUNT";
    public static final String NEXT_REPAYMENT_WORD = "<font size= '24px'>暂无</font>";

    public static final String NORMAL_REMIND_INFO = "<font size=12 color='9A9DA0'>还剩 %s 天还款</font>";

    public static final String CASH_NORMAL_REMIND_INFO = "<font size=12 color='9A9DA0'>已减免利息￥ %s </font>";

    public static final String CASH_SPECIAL_REMIND_INFO = "<font size=12 color='9A9DA0'>今日结清可少还</br>息费￥ %s </font>";

    public static final String EXCEED_REMIND_INFO = "<font size=12 color='FF322C'>已逾期 %s 天 </font>";

    public static final String TODAY_REPAY_INFO = "<font size=12 color='9A9DA0'>今日还款</font>";

    public static final String THIRD_PAYING_INFO = "还款处理中";

    public static final String BT_ORDER_INFO = "借款 %s 元";

    public static final String CT_ORDER_INFO = "打白条 %s 元";

    public static final String CASH_ORDER_INFO = "借款 %s 元";

    public static final String HUGE_LOAN_ORDER_INFO = "借款 %s 元";

    public static final String BLANCE_TRANSFER_NAME = "还信用卡";

    public static final String CREDIT_TRANSACTION_NAME = "打白条";

    public static final String HUGE_LOAN_NAME = "大额贷";

    public static final String BUSINESS_LOAN_NAME = "小微贷";

    public static final String CASH = "借现金";

    public static final String LEND_DATE_WORD = "借款日";

    public static final String DCP_TRADE_DATE_WORD = "账单周期 ";

    public static final String BT_ORDER_WORD = "还信用卡¥ %s";

    public static final String CT_ORDER_WORD = "打白条¥ %s";

    public static final String CASH_ORDER_WORD = "借现金￥ %s";

    public static final String HUGE_LOAN_ORDER_WORD = "大额贷￥ %s";

    public static final String COUPON_DIASBLE_MSG = "本次放款合作方不支持使用该优惠券";

    public static final String POP_MSG = "切换储蓄卡进行还款，会将该卡设置为自动还款卡";

    public static final String SWITCH_MSG = "在还款提交后会将该卡设置为自动还款卡";

    public static final String SOLD_REMIND_INFO = "<font size=12 color='9A9DA0'>已核销</font>";

    public static final String ORDER_NO_TITLE = "订单编号: ";

    public static final String LEND_INSTITUTE_TITLE = "放款机构: ";

    public static final String SOLD_INSTITUTE_TITLE = "受让机构: ";

    public static final String EXCEED_AMOUNT_TITLE = "逾期金额";

    public static final String LEND_AMOUNT_TITLE = "借款金额";

    public static final String LEND_DATE_TITLE = "借款时间";

    public static final String PAYOFF_REMIND = "已结清";

    public static final String REPAYING_REMIND = "还款中";

    public static final String LEND_FAIL_REMIND = "借款失败";

    public static final String LENDING_REMIND = "放款中";

    public static final String EXCEED_REMIND = "已逾期";

    public static final String ORDER_COUPON_TITLE = "<font size=12 color='9A9DA0'>此笔借款已享用 </font>";

    public static final String FEE_RATE_COUPON_NAME = "利息%s折券";

    public static final String INTEREST_COUPON_NAME = "%s元";

    public static final String SELF = "SELF";

    public static final String FIRST_LEND_SCHEME = "firstLendScheme";

    public static final String SECOND_LEND_SCHEME = "secLendScheme";

    //复借流程简化路由key
    public static final String SIMPLIFY_LOAN_ROUTE_KEY = "SIMPLIFY_LOAN_ROUTE";

    /**
     * 借款接口调用超时安全话术
     */
    public static final String LEND_TIMEOUT_SECURITY_WORD = "系统忙不过来了，请稍后再试哦";

    /**
     * 还款无忧-用户未绑定储蓄卡提示话术
     */
    public static final String REPAY_WITHOUT_WORRY_HAS_NOT_BIND_DEBIT_CARD = "您还未绑定还款储蓄卡，暂无法为您提供还款无忧服务";


    public static final String THIRTY_DAYS_LEND_LOAN = "30日内待还";

    public static final String SEVEN_DAYS_LEND_LOAN = "7日内待还";

}
