package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyLendDateOption implements IAuditPolicyOption {
    /**
     * auditPolicyLendDateOption
     */
    START("开始日期", InputType.DATE, ""),
    END("截止日期", InputType.DATE, ""),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyLendDateOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
