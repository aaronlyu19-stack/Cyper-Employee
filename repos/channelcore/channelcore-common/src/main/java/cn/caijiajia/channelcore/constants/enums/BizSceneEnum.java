package cn.caijiajia.channelcore.constants.enums;

/**
 * 功能描述：
 *
 * @author 夏宇
 * @date 2024/8/25 16:58
 */
public enum BizSceneEnum {
    /**
     * 申请
     */
    APPLY,

    /**
     * 贷中授信
     */
    LOAN_APPLY,
    /**
     * 申请同步结果
     */
    APPLY_AUDIT_RESULT_SYNC,

    /**
     * 借款申请同步结果
     */
    LEND_AUDIT_RESULT_SYNC,

    /**
     * 借款申请同步结果
     */
    LEND_FAIL_RESULT_CONTRACT_SYNC,

    /**
     * 借款申请同步协议
     */
    LEND_CONTRACT_SYNC,

    /**
     * 借款
     */
    LEND,
    /**
     * 调额
     */
    ADJUSTMENT_EVENT,

    /**
     * 补件
     */
    SUPPLEMENT,

    /**
     * 还款
     */
    REPAY,
    ;
}
