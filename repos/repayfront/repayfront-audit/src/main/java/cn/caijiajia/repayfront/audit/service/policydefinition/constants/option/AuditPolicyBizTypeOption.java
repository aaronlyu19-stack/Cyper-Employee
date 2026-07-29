package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyBizTypeOption implements IAuditPolicyOption {
    /**
     * auditPolicyCoupon
     */
    BALANCE_TRANSFER("信用卡代还-重", InputType.NONE, ""),
    CASH("现金分期-重", InputType.NONE, ""),
    BUSINESS_LOAN("经营贷-重", InputType.NONE, ""),
    CREDIT_TRANSACTION("白条-重", InputType.NONE, ""),
    ENJOY_PAY("还享花-重", InputType.NONE, ""),
    HUGE_LOAN("大额贷-重", InputType.NONE, ""),
    API_ASSET("API订单-重", InputType.APICHANNEL_STORE, ""),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyBizTypeOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
