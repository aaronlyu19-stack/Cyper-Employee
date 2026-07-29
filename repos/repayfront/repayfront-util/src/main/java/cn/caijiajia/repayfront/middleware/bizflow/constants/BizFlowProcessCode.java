package cn.caijiajia.repayfront.middleware.bizflow.constants;

import cn.caijiajia.repayfront.middleware.bizflow.base.IBizFlowProcessCode;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
public enum BizFlowProcessCode implements IBizFlowProcessCode {

    /**
     * bizFlowProcessCode
     */
    AUDIT_POLICY_BPM_SUBMIT("apuBpmSubmit", "审批规则变更提交至BPM"),
    AUDIT_POLICY_BPM_RESULT("apuBpmResult", "审批规则变更BPM结果处理"),

    REPAY_AUDIT_BPM_SUBMIT("rasBpmSubmit", "还款审批提交至BPM"),
    REPAY_AUDIT_BPM_RESULT("rasBpmResult", "还款审批BPM结果处理"),
    ;


    @Getter
    private String processName;

    @Getter
    private String caption;

    BizFlowProcessCode(String processName, String caption) {
        this.processName = processName;
        this.caption = caption;
    }
}
