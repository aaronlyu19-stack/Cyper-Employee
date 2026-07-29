package cn.caijiajia.repayfront.middleware.bizflow.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
public enum BizFlowKeyCode {

    /**
     * bizFlowKeyCode
     */
    AUDIT_POLICY_UPDATE("repayfront_audit_policy_update", "审核规则变更"),
    REPAY_AUDIT_SUBMIT("repayfront_repay_audit_submit", "还款审核提交"),
    ;

    @Getter
    private String bizKey;

    @Getter
    private String caption;

    BizFlowKeyCode(String bizKey, String caption) {
        this.bizKey = bizKey;
        this.caption = caption;
    }
}
