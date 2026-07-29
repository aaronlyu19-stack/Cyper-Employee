package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyOrderStageOption implements IAuditPolicyOption {
    /**
     * auditPolicyOrderStage
     */
    STAGE_1("1期", InputType.NONE, ""),
    STAGE_3("3期", InputType.NONE, ""),
    STAGE_6("6期", InputType.NONE, ""),
    STAGE_9("9期", InputType.NONE, ""),
    STAGE_12("12期", InputType.NONE, ""),
    STAGE_18("18期", InputType.NONE, ""),
    STAGE_24("24期", InputType.NONE, ""),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyOrderStageOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
