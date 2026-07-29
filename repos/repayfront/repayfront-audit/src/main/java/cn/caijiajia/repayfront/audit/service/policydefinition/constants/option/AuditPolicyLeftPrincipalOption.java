package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/4/23
 */
public enum AuditPolicyLeftPrincipalOption implements IAuditPolicyOption {
    /**
     * auditPolicyLeftPrincipalOption
     */
    MIN("大于等于（元）", InputType.INPUT_MONEY, ""),
    MAX("小于等于（元）", InputType.INPUT_MONEY, ""),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyLeftPrincipalOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
