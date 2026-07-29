package cn.caijiajia.repayfront.middleware.bpm.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public enum BpmBizCode {

    /**
     * bpmBizCode
     */
    AUDIT_POLICY_UPDATE("repayfront_audit_policy_update", "提前结清策略审核"),
    REPAY_AUDIT_SUBMIT("repayfront_repay_audit_submit", "用户提前结清申请"),
    ;

    @Getter
    private String processKey;
    @Getter
    private String caption;

    BpmBizCode(String processKey, String caption) {
        this.processKey = processKey;
        this.caption = caption;
    }
}
