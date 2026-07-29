package cn.caijiajia.loancore.loancorebatch.datamigrate.enums;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author 18048474
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
public enum TaskType {
    /**
     * 客户数据初始化
     */
    CUSTOMER_INIT,
    /**
     * 账户数据初始化
     */
    ACCOUNT_INIT,
    CLS_LOAN_MIGRATE,
    CLS_LOAN_REG_MIGRATE,
    CLS_LOAN_TAG_MIGRATE,
    CLS_TERM_MIGRATE,
    CLS_TERM_TAG_MIGRATE,
    /**
     * 客户、账户汇总数据刷新重算
     */
    CUSTOMER_SUMMARY_REFRESH,

    /**
     * 客户综合费率同步
     */
    CLS_LOAN_FEE_RATE_SYNC,

    /**
     * 中禾信客账借据
     */
    ZHX_CUSTOMER_LOAN_SYNC,
    /**
     * 中禾信客账子借据
     */
    ZHX_CUSTOMER_SUB_LOAN_SYNC,
    /**
     * 中禾信客账分期
     */
    ZHX_CUSTOMER_TERM_SYNC,
    /**
     * 中禾信客账子分期
     */
    ZHX_CUSTOMER_SUB_TERM_SYNC,
    /**
     * 中禾信资账借据
     */
    ZHX_FUND_LOAN_SYNC,
    /**
     * 中禾信资账子借据
     */
    ZHX_FUND_SUB_LOAN_SYNC,
    /**
     * 中禾信资账分期
     */
    ZHX_FUND_TERM_SYNC,
    /**
     * 中禾信资账子分期
     */
    ZHX_FUND_SUB_TERM_SYNC,
    /**
     * 中禾信上报订单同步
     */
    ZHX_REPORT_ORDER_SYNC,
    /**
     * 中禾信上报订单同步
     */
    ZHX_REPAY_TIME_FIX,
    /**
     * 客户、账户汇总数据刷新重算【中禾信】仅限于中禾信使用，目前存储层数据结构不一致，无统一查询方法，先临时拆分
     */
    ZHX_CUSTOMER_SUMMARY_REFRESH,

    /**
     * 中禾信担保公司信息同步
     */
    ZHX_GUARANTEE_BANK_INFO_SYNC,

    /**
     * 中禾信修复逾期天数
     */
    ZHX_FIX_OVERDUE_DAYS,

    /**
     * 中禾信客户账分期日志同步
     */
    ZHX_CUSTOMER_TERM_LOG_SYNC,

    /**
     * 中禾信客户账借据日志同步
     */
    ZHX_CUSTOMER_LOAN_LOG_SYNC,
    ZHX_DELETE_BY_UID,
    /**
     * 中禾信修复订单号
     */
    ZHX_FIX_BILL_NO,
    ZHX_FIX_ACCOUNT_NO

}
