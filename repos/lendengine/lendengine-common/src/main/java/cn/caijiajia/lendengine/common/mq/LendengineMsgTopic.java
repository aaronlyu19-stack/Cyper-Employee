package cn.caijiajia.lendengine.common.mq;

/**
 * Created by roderickWang on 3/3/17.
 */
public class LendengineMsgTopic {
    //取消loan的订单
    public static final String CANCEL_ORDER = "loanproduct.exchange.cancelOrder";
    public static final String CANCEL_LOAN_AUDIT = "loanproduct.exchange.cancelLoanAudit";
    //TODO 改loanproduct开头
    public static final String EXCHANGE_RECOVER_COUPON = "loan.exchange.recoverCoupon";
    public static final String EXCHANGE_LOAN_LEND_SUCCESS = "loan.exchange.lendSuccess";
    public static final String EXCHANGE_LOAN_USER_LEND_SUCCESS = "loan.exchange.lendSuccessInfo";
    public static final String EXCHANGE_LOAN_AUDITING = "loan.exchange.loanAuditing";
    //审核放款失败
    public static final String EXCHANGE_LOAN_FAILED = "loan.exchange.loanFailed";
    //银行返回失败
    public static final String EXCHANGE_LOAN_FAILED_BY_BANK = "loan.exchange.loanFailedByBank";

    //一键贷导流借款短信
    public static final String EXCHANGE_ONE_KEY_DL_LEND = "loanproduct.exchange.oneKeyDlLend";

    public static final String EXCHANGE_LOANPRODUCT_LEND_SUCCESS_MSG = "loanproduct.exchange.lendSuccessMsg";

    //lendengine
    public static final String EXCHANGE_LENDENGINE_SAVE_TRANS_LOG_MSG = "loan.exchange.transLogMsg";

    /**借款结果通知*/
    public static final String EXCHANGE_LEND_RESULT = "lendengine.exchange.lendResult";

    /**借款审核结果通知*/
    public static final String EXCHANGE_LEND_AUDIT_RESULT = "lendengine.exchange.audit.resultMsg";

    /**异常借款处理通知*/
    public static final String EXCHANGE_BLOCKED_LEND_NOTIFY = "lendengine.exchange.blockedLendNotify";

    public static final String EXCHANGE_BLOCKED_DATAANALYSIS_LENDINTERVAL ="lendengine.exchange.dataAnalysis.lendInterval";

    /** event最大失败次数*/
    public static final String EXCHANGE_EVENT_MAX_FAILED_TIMES ="event.handleFailed.warn";

    public static final String EXCHANGE_HOLD_AMOUNT ="lendengine.exchange.holdAmount";

    public static final String EXCHANGE_EVENT_IDS ="lendengine.exchange.eventIds";



    public static final String EXCHANGE_MONITOR_LENDSCHEMA ="lendengine.exchange.monitor.lendScheme";
    public static final String EXCHANGE_MONITOR_LENDCONFIRM ="lendengine.exchange.monitor.lendConfirm";

    public static final String EXCHANGE_MONITOR_CREATEORDER ="lendengine.exchange.monitor.createOrder";
    public static final String EXCHANGE_MONITOR_LOANAUDIT ="lendengine.exchange.monitor.loanAudit";
    public static final String EXCHANGE_MONITOR_AUDITRESULT ="lendengine.exchange.monitor.auditResult";

    public static final String EXCHANGE_MONITOR_NOTIFYLEND ="lendengine.exchange.monitor.notifyLend";
    public static final String EXCHANGE_MONITOR_SYNCSTATUS ="lendengine.exchange.monitor.syncStatus";

    public static final String EXCHANGE_MONITOR_ORDERRESULT ="lendengine.exchange.monitor.orderResult";

    public static final String EXCHANGE_MONITOR_ROUTERESULT ="lendengine.exchange.monitor.routeResult";

    /**
     * 各个渠道请款消息
     */
    public static final String EXCHANGE_LEND_CONFIRM_STATISTICS ="lendengine.exchange.lendConfirm.statistics";
    /**
     * 重建订单补发协议
     */
    public static final String EXCHANGE_REBUILD_ORDER_CONTRACT = "lendengine.exchange.rebuildOrderContract";

    public static final String EXCHANGE_DATAANALYSIS_LOAN_SUCCESS = "dataanalysis.exchange.loanSuccess";

    public static final String EXCHANGE_SWITCH_OVER_ROUTE_BANK ="lendengine.exchange.switchoverRouteBank";

    // 预借款放款流程消息 - 给前置系统
    public static final String EXCHANGE_PRE_LOAN_PROCESS ="lendengine.exchange.preLoanProcess";

    /**
     * 预借款放款流程
     * msgType=='PRE_LOAN_COMMIT' 预约成功
     * msgType=='PRE_LOAN_AUDIT_FAILED'	预约成功_审核未通过
     * msgType=='PRE_LOAN_FAILED'	预约成功_提交借款失败
     */
    public static final String EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG = "loanproduct.exchange.preLoanMsg";

    // 神策消息
    public static final String EXCHANGE_LOANPRODUCT_LEND_EXCEPTION = "loanproduct.exchange.lendException";

    // 借款订单hold exchange
    public static final String EXCHANGE_LEND_ORDER_HOLD = "lendengine.exchange.lendOrderHold";

    // 借款订单延时拉起 exchange
    public static final String EXCHANGE_BIZ_FLOW_DELAY_PULL = "lendengine.exchange.bizFlowDelayPull";


}
