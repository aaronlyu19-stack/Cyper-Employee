package cn.caijiajia.hbloandeal.common.constants;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.constants
 * @date:2020/8/2
 **/
public class PendingRepayConstants {

    /* ==========标签===========  */
    /**
     * 今日还款
     */
    public static String EXPIRE_REPAY = "EXPIRE_REPAY";

    /**
     * 今天还款
     */
    public static String EXPIRE_REPAY_TODAY = "EXPIRE_REPAY_TODAY";
    /**
     * 明天还款
     */
    public static String EXPIRE_REPAY_TOMORROW = "EXPIRE_REPAY_TOMORROW";
    /**
     * 后天还款
     */
    public static String EXPIRE_REPAY_AFTER_TOMORROW = "EXPIRE_REPAY_AFTER_TOMORROW";


    /**
     * 已逾期x天
     */
    public static String EXCEED_REPAY = "EXCEED_REPAY";

    /**
     * 还款返现
     */
    public static String REBATE_REPAY = "REBATE_REPAY";


    /**
     * 全部待还还款返现
     */
    public static String TOTAL_REBATE_REPAY = "TOTAL_REBATE_REPAY";


    /**
     * 还款处理中
     */
    public static String THIRD_PAYING_REPAY = "THIRD_PAYING_REPAY";

    /**
     * 还款处理中话术
     */
    public static final String THIRD_PAYING_MSG = "THIRD_PAYING_MSG";

    /**
     * 随借随还-已减免利息
     */
    public static String ANY_REPAY_REDUCE = "ANY_REPAY_REDUCE";

    /**
     * 已还信息
     */
    public static String REPAID_DESC = "REPAID_DESC";

    /**
     * 7日，30日分期信息
     */
    public static String DAYS_STAGE_DESC = "DAYS_STAGE_DESC";

    /**
     * 总待还分期信息
     */
    public static String TOTAL_STAGE_DESC = "TOTAL_STAGE_DESC";

    /**
     * 总待还有逾期标志
     */
    public static String TOTAL_EXCEED_DESC = "TOTAL_EXCEED_DESC";

    /**
     * 账单说明
     */
    public static String BILL_CYCLE_DESC = "BILL_CYCLE_DESC";

    /**
     * 全部待还账单说明
     */
    public static String TOTAL_BILL_CYCLE_DESC = "TOTAL_BILL_CYCLE_DESC";

    /**
     * 全部待还账单说明
     */
    public static String TOTAL_BILL_DESC = "TOTAL_BILL_DESC";


    /**
     * 分期置灰说明
     */
    public static String DAY_GRAY_DESC = "DAY_GRAY_DESC";

    /**
     * 订单置灰说明
     */
    public static String TOTAL_GRAY_DESC = "TOTAL_GRAY_DESC";

    /**
     * 核销置灰说明
     */
    public static String SOLD_GRAY_DESC = "SOLD_GRAY_DESC";

    /* ==========公告===========  */
    /**
     * 逾期提示
     */
    public static String EXCEED_NOTICE = "EXCEED_NOTICE";

    /**
     * TOTAL逾期提示
     */
    public static String TOTAL_EXCEED_NOTICE = "TOTAL_EXCEED_NOTICE";

    /**
     * 逾期提示
     */
    public static String EXCEED_NOTICE_TRACK = "EXCEED_NOTICE_TRACK";

    /**
     * 当期还款失败提示
     */
    public static String FAILED_REPAY_NOTICE = "FAILED_REPAY_NOTICE";

    /**
     * TOTAL当期还款失败提示
     */
    public static String TOTAL_FAILED_REPAY_NOTICE = "TOTAL_FAILED_REPAY_NOTICE";

    /**
     * 失败提示
     */
    public static String FAILED_REPAY_NOTICE_TRACK = "FAILED_REPAY_NOTICE_TRACK";

    /**
     * 失败跳转link
     */
    public static String FAILED_LINK = "FAILED_LINK";

    /**
     * 当期还款处理中
     */
    public static String THIRD_PAYING_NOTICE = "THIRD_PAYING_NOTICE";

    /**
     * 当期还款处理中
     */
    public static String TOTAL_THIRD_PAYING_NOTICE = "TOTAL_THIRD_PAYING_NOTICE";

    /**
     * 逾期提示
     */
    public static String THIRD_PAYING_NOTICE_TRACK = "THIRD_PAYING_NOTICE_TRACK";

    /**
     * 默认话术
     */
    public static String DEFAULT_TEXT = "DEFAULT_TEXT";

    /* ==========提示信息===========  */
    /**
     * 订单结清信息
     */
    public static String CLEAR_MSG = "CLEAR_MSG";

    /**
     * 申请中信息
     */
    public static String APPLY_MSG = "APPLY_MSG";

    /**
     * 申请中信息
     */
    public static String AUDIT_MSG = "AUDIT_MSG";

    /**
     * 核销话术
     */
    public static String SOLD_MSG = "SOLD_MSG";

    /**
     * 默认置灰话术
     */
    public static String DEFAULT_GRAY_MSG = "DEFAULT_GRAY_MSG";

    /* ==========审核状态===========  */

    public static String APPLY = "APPLY";
    public static String ACCEPT = "ACCEPT";
    public static String AUDIT = "AUDIT";

    /* ==========还款结果===========  */

    public static String REPAY_RESULT_SUCCESS_BANNER = "REPAY_RESULT_SUCCESS_BANNER";
    public static String REPAY_RESULT_SUCCESS_INFO = "REPAY_RESULT_SUCCESS_INFO";
    public static String REPAY_RESULT_INFO = "REPAY_RESULT_INFO";
    public static String REPAY_CONFIRM_INFO = "REPAY_CONFIRM_INFO";
    public static String H5_REPAY_CONFIRM_INFO = "H5_REPAY_CONFIRM_INFO";
    public static String REPAY_FAST_CHECK_INFO = "REPAY_FAST_CHECK_INFO";
    public static String REPAY_CMS_SUPPORT = "REPAY_CMS_SUPPORT";
    public static String REPAY_REBATE_AMOUNT_INFO = "REPAY_REBATE_AMOUNT_INFO";
    public static String REPAY_RESULT_LIMIT_BUSINESS_TYPE = "REPAY_RESULT_LIMIT_BUSINESS_TYPE";

    public static String REPAY_RESULT_HOME_BUTTON = "homeButton";
    public static String REPAY_RESULT_LEND_BUTTON = "lendButton";

    public static String REPAY_RESULT_REPAY_BUTTON = "repayButton";


    /* ==========还款缓存===========  */
    public static String REPAY_PENDING_BO = "REPAY_PENDING_BO";
    public static String REPAY_DETAIL_BO = "REPAY_DETAIL_BO";
    public static String REPAY_CANCEL_ORDER_INFO = "REPAY_CANCEL_ORDER_INFO";
    public static String REPAY_MAX_REPAY_AMOUNT = "REPAY_MAX_REPAY_AMOUNT";
    public static String ENJOY_PAY_REPAY_MAX_REPAY_AMOUNT = "ENJOY_PAY_REPAY_MAX_REPAY_AMOUNT";
    public static String REPAY_MONITOR_BO = "HBLOANDEAL_REPAY_MONITOR_BO";
    public static String PENDING_DETAIL_CARD_ALL_LIST_KEY = "PENDING_DETAIL_CARD_ALL_LIST_KEY";

}
