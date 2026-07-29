package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyAssetBankOption implements IAuditPolicyOption {
    /**
     * auditPolicyCoupon
     */
    ALL("全部", InputType.NONE, ""),
    ASSET_ID("指定资方产品", InputType.DROP_DOWN, ""),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyAssetBankOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
