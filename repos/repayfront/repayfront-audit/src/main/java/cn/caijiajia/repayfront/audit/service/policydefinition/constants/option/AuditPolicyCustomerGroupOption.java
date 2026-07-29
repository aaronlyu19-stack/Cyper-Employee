package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyCustomerGroupOption implements IAuditPolicyOption {
    /**
     * auditPolicyCustomerGroup
     */
    ALL("全部用户", InputType.NONE, ""),
    MAGIC("魔方客群", InputType.DROP_DOWN, "请选择"),
    UID_PREFIX("UID首位", InputType.TEXT, "请输入UID的首位，用英文逗号分隔"),
    UID("特定UID", InputType.TEXT, "请输入UID，用英文逗号分隔"),
    FEATURE_LABLE("特征平台", InputType.FEATURE_STORE, "请添加特征标签规则"),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyCustomerGroupOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
