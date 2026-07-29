package cn.caijiajia.repayfront.audit.service.policydefinition.constants.option;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicyCouponOption implements IAuditPolicyOption {
    /**
     * auditPolicyCoupon
     */
    INTEREST_DISCOUNT_COUPON("利息减免券（新券）", InputType.NONE, ""),
    INTEREST_FREE_NEW("免息券", InputType.NONE, ""),
    FIXED_RATE_COUPON("固定利率券（新券）", InputType.NONE, ""),
    INTEREST("利息抵扣券（老券）", InputType.NONE, ""),
    INTEREST_DISCOUNT("利息优惠券",InputType.NONE,""),
    INTEREST_RATE_DISCOUNT("利率折扣券",InputType.NONE,""),
    YHQ_INTEREST("息费优惠券",InputType.NONE,""),
    YHQ_FEERATE("利率优惠券",InputType.NONE,""),
    NONE("无需关注优惠券", InputType.NONE, ""),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String hint;

    AuditPolicyCouponOption(String caption, InputType inputType, String hint) {
        this.caption = caption;
        this.inputType = inputType;
        this.hint = hint;
    }
}
