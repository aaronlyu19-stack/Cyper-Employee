package cn.caijiajia.repayfront.audit.service.policydefinition.constants;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum AuditPolicySectionCode {
    /**
     * auditPolicyDefinitionOption
     */
    BIZ_TYPE("业务类型", InputType.CHECK_BOX, null),

    CUSTOMER_GROUP("选择客群", InputType.CHECK_BOX, null),

    ORDER_STAGE("订单期数", InputType.CHECK_BOX, null),

    LEND_COUPON("借款优惠券使用情况", InputType.CHECK_BOX, null),

    ASSET_BANK("放款资方", InputType.CHECK_BOX, null),

    EARLY_SETTLE_DATE("提前结清日期", InputType.CHECK_BOX, null),

    LEND_DATE("借款日期范围", InputType.CHECK_BOX, AuditPolicySectionRemark.LEND_DATE),

    LEFT_PRINCIPAL("订单在贷本金", InputType.CHECK_BOX, null),

    LEFT_FEE("订单未还利息", InputType.CHECK_BOX, null),
    ;

    @Getter
    private String caption;

    @Getter
    private InputType inputType;

    @Getter
    private String remark;

    AuditPolicySectionCode(String caption, InputType inputType, String remark) {
        this.caption = caption;
        this.inputType = inputType;
        this.remark = remark;
    }
}
