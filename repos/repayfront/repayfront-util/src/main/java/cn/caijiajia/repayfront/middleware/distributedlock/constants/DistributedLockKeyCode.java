package cn.caijiajia.repayfront.middleware.distributedlock.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/4
 */
public enum DistributedLockKeyCode {

    /**
     * distributedLockBizCode
     */
    REPAY_AUDIT_SUBMIT("repayAuditSubmit", "还款审核提交"),
    AUDIT_POLICY_UPDATE("AuditPolicyUpdate", "审核策略变更"),
    WHITE_LIST_UPDATE("whiteListUpdate", "白名单更新"),
    ;

    @Getter
    private String key;

    @Getter
    private String caption;

    DistributedLockKeyCode(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
