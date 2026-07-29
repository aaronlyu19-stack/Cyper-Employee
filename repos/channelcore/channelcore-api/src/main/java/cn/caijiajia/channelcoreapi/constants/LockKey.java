package cn.caijiajia.channelcoreapi.constants;

/**
 * @author 黄士民
 * @date 2025/1/26 17:34
 */
public class LockKey {

    /**
     * 绑卡申请分布式锁
     */
    public static final String BIND_CARD_LOCK_KEY = "bind_card_lock:%s:%s";

    /**
     * 绑卡验证申请分布式锁
     */
    public static final String CONFIRM_BIND_CARD_LOCK_KEY = "confirm_bind_card_lock:%s:%s";

    /**
     * 解绑卡申请分布式锁
     */
    public static final String UN_BIND_CARD_LOCK_KEY = "un_bind_card_lock:%s:%s";

    /**
     * 绑卡同步协议号分布式锁
     */
    public static final String SYNC_CARD_AGREEMENT_NO_LOCK_KEY = "sync_card_agreement_no_lock:%s:%s";

    /**
     * 交易中重新发码分布式锁
     */
    public static final String RE_SEND_CODE_LOCK_KEY = "re_send_code_in_trade_lock:%s:%s";

    /**
     * 借款前置校验分布式锁key
     */
    public static final String LEND_CHECK_LOCK_KEY = "lend_check:%s:%s";

    /**
     * 借款试算分布式锁key
     */
    public static final String LEND_TRIAL_LOCK_KEY = "lend_trial:%s:%s";

    /**
     * 借款提交分布式锁key
     */
    public static final String LEND_SUBMIT_LOCK_KEY = "lend_submit:%s:%s";
    
    /**
     * 放款结果通知分布式锁key
     */
    public static final String LEND_LOANED_NOTIFY_LOCK_KEY = "lend_loaned_notify:%s:%s";

    /**
     * 还款提交分布式锁key
     */
    public static final String REPAY_SUBMIT_LOCK_KEY = "repay_submit:%s:%s";

    /**
     * 进件申请分布式锁key
     */
    public static final String CREDIT_APPLY_LOCK_KEY = "creditApply:%s:%s";

    /**
     * 调额结果通知分布式锁key
     */
    public static final String LIMIT_ADJUST_NOTIFY_LOCK_KEY = "limit_adjust_notify:%s:%s";

    /**
     * 调额申请分布式锁key
     */
    public static final String LIMIT_ADJUST_APPLY_LOCK_KEY = "limit_adjust_apply:%s:%s";

    /**
     * 结清证明申请分布式锁key
     */
    public static final String SETTLE_CERT_APPLY_LOCK_KEY = "settle_cert_apply:%s:%s";


    /**
     * 融担待还查询分布式锁key
     */
    public static final String GUARANTEE_UNPAID_QUERY_LOCK_KEY = "guarantee_unpaid_query:%s:%s";

    /**
     * 融担代扣申请分布式锁key
     */
    public static final String GUARANTEE_DEDUCT_APPLY_LOCK_KEY = "guarantee_deduct_apply:%s:%s";

    /**
     * 融担调额调价分布式锁key
     */
    public static final String GUARANTEE_ACCOUNT_ADJUST_LOCK_KEY = "guaranteeAccountAdjust:%s";

    /**
     * 融担填充缺失的分期计划数据分布式锁key
     */
    public static final String FILL_TERM_SNAPSHOT_LOCK_KEY = "fillTermSnapshot:%s:%s";
}
